package ddraig.net.entropica.registry;

import ddraig.net.entropica.block.*;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.BuddingAmethystBlock;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.Collection;
import java.util.List;

public class ModBlocks {
    
    public static class BlocksWrapper {
        private final DeferredRegister<Block> parent = DeferredRegister.create("entropica", Registries.BLOCK);

        public void register() {
            parent.register();
        }

        public void register(Object ignoredBus) {
            parent.register();
        }

        public <T extends Block> RegistrySupplier<T> register(String name, java.util.function.Function<ResourceLocation, T> factory) {
            return parent.register(name, () -> factory.apply(ResourceLocation.fromNamespaceAndPath("entropica", name)));
        }

        public Collection<RegistrySupplier<Block>> getEntries() {
            List<RegistrySupplier<Block>> list = new java.util.ArrayList<>();
            parent.forEach(list::add);
            return list;
        }
    }

    public static final BlocksWrapper BLOCKS = new BlocksWrapper();

    public static final RegistrySupplier<Block> DILUTED_ESSENCE_FLUID_BLOCK = registerDilutedEssenceBlock();
    public static final RegistrySupplier<Block> LIQUID_STARLIGHT_BLOCK = registerLiquidStarlightBlock();

    // Ores
    public static final RegistrySupplier<Block> ENTROPIC_ORE = BLOCKS.register("entropic_ore", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.STONE).destroyTime(3.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> VORPALITE_ORE = BLOCKS.register("vorpalite_ore", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.STONE).destroyTime(3.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> SORROWSTONE_ORE = BLOCKS.register("sorrowstone_ore", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.STONE).destroyTime(3.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> UMBRALITE_ORE = BLOCKS.register("umbralite_ore", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.STONE).destroyTime(3.0f).requiresCorrectToolForDrops()));

    // Crystals: Aeterium
    public static final RegistrySupplier<Block> SMALL_AETERIUM_BUD = BLOCKS.register("small_aeterium_bud", name -> new AmethystClusterBlock(6, 3, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).forceSolidOn().noOcclusion().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 1).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> MEDIUM_AETERIUM_BUD = BLOCKS.register("medium_aeterium_bud", name -> new AmethystClusterBlock(8, 2, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).forceSolidOn().noOcclusion().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 2).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> LARGE_AETERIUM_BUD = BLOCKS.register("large_aeterium_bud", name -> new AmethystClusterBlock(10, 1, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).forceSolidOn().noOcclusion().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 4).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> AETERIUM_CLUSTER = BLOCKS.register("aeterium_cluster", name -> new AmethystClusterBlock(12, 1, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).forceSolidOn().noOcclusion().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 5).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> BUDDING_AETERIUM = BLOCKS.register("budding_aeterium", name -> new BuddingCrystalBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).randomTicks().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST).requiresCorrectToolForDrops(), () -> SMALL_AETERIUM_BUD.get(), () -> MEDIUM_AETERIUM_BUD.get(), () -> LARGE_AETERIUM_BUD.get(), () -> AETERIUM_CLUSTER.get()));
    public static final RegistrySupplier<Block> AETERIUM_CRYSTAL_BLOCK = BLOCKS.register("aeterium_crystal_block", name -> new AmethystBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST).requiresCorrectToolForDrops()));

    // Crystals: Ignisite
    public static final RegistrySupplier<Block> SMALL_IGNISITE_BUD = BLOCKS.register("small_ignisite_bud", name -> new AmethystClusterBlock(6, 3, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).forceSolidOn().noOcclusion().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 1).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> MEDIUM_IGNISITE_BUD = BLOCKS.register("medium_ignisite_bud", name -> new AmethystClusterBlock(8, 2, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).forceSolidOn().noOcclusion().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 2).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> LARGE_IGNISITE_BUD = BLOCKS.register("large_ignisite_bud", name -> new AmethystClusterBlock(10, 1, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).forceSolidOn().noOcclusion().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 4).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> IGNISITE_CLUSTER = BLOCKS.register("ignisite_cluster", name -> new AmethystClusterBlock(12, 1, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).forceSolidOn().noOcclusion().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 5).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> BUDDING_IGNISITE = BLOCKS.register("budding_ignisite", name -> new BuddingCrystalBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).randomTicks().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST).requiresCorrectToolForDrops(), () -> SMALL_IGNISITE_BUD.get(), () -> MEDIUM_IGNISITE_BUD.get(), () -> LARGE_IGNISITE_BUD.get(), () -> IGNISITE_CLUSTER.get()));
    public static final RegistrySupplier<Block> IGNISITE_CRYSTAL_BLOCK = BLOCKS.register("ignisite_crystal_block", name -> new AmethystBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST).requiresCorrectToolForDrops()));

    // Crystals: Mortisite
    public static final RegistrySupplier<Block> SMALL_MORTISITE_BUD = BLOCKS.register("small_mortisite_bud", name -> new AmethystClusterBlock(6, 3, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).forceSolidOn().noOcclusion().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 1).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> MEDIUM_MORTISITE_BUD = BLOCKS.register("medium_mortisite_bud", name -> new AmethystClusterBlock(8, 2, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).forceSolidOn().noOcclusion().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 2).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> LARGE_MORTISITE_BUD = BLOCKS.register("large_mortisite_bud", name -> new AmethystClusterBlock(10, 1, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).forceSolidOn().noOcclusion().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 4).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> MORTISITE_CLUSTER = BLOCKS.register("mortisite_cluster", name -> new AmethystClusterBlock(12, 1, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).forceSolidOn().noOcclusion().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 5).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> BUDDING_MORTISITE = BLOCKS.register("budding_mortisite", name -> new BuddingCrystalBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).randomTicks().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST).requiresCorrectToolForDrops(), () -> SMALL_MORTISITE_BUD.get(), () -> MEDIUM_MORTISITE_BUD.get(), () -> LARGE_MORTISITE_BUD.get(), () -> MORTISITE_CLUSTER.get()));
    public static final RegistrySupplier<Block> MORTISITE_CRYSTAL_BLOCK = BLOCKS.register("mortisite_crystal_block", name -> new AmethystBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST).requiresCorrectToolForDrops()));

    // Core Machines
    public static final RegistrySupplier<MateriaFurnaceBlock> MATERIA_FURNACE = BLOCKS.register("materia_furnace", name -> new MateriaFurnaceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.5f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> ENTROPIC_AUTO_SMELTER = BLOCKS.register("entropic_auto_smelter", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(4.0f).requiresCorrectToolForDrops()));

    // Materia Furnace Multiblock Components & Arcane Blocks
    public static final RegistrySupplier<EntropicCoreBlock> ENTROPIC_CORE = BLOCKS.register("entropic_core", name -> new EntropicCoreBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(3.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> ARCANE_BRICK = BLOCKS.register("arcane_brick", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.STONE).destroyTime(2.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> ARCANITE_PLATING = BLOCKS.register("arcanite_plating", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> ARCANE_CLAY_BLOCK = BLOCKS.register("arcane_clay_block", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.CLAY).destroyTime(0.6f)));
    public static final RegistrySupplier<Block> ARCANE_FORGE_BASE = BLOCKS.register("arcane_forge_base", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.STONE).destroyTime(1.5f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<MateriaPlumeBlock> MATERIA_PLUME = BLOCKS.register("materia_plume", name -> new MateriaPlumeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).destroyTime(3.0f).requiresCorrectToolForDrops().noOcclusion()));

    public static final RegistrySupplier<MateriaExhaustBlock> MATERIA_EXHAUST = BLOCKS.register("materia_exhaust", name -> new MateriaExhaustBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<CatalystReceptacleBlock> CATALYST_RECEPTACLE = BLOCKS.register("catalyst_receptacle", name -> new CatalystReceptacleBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops().noOcclusion()));

    // Component Blocks
    public static final RegistrySupplier<EssenceReceptacleBlock> ESSENCE_RECEPTACLE = BLOCKS.register("essence_receptacle", name -> new EssenceReceptacleBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<FurnaceHatchBlock> FURNACE_HATCH = BLOCKS.register("furnace_hatch", name -> new FurnaceHatchBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops()));

    // Materia Vitae Network
    public static final RegistrySupplier<OrbisCellBlock> ORBIS_CELL = BLOCKS.register("orbis_cell", name -> new OrbisCellBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(2.0f).requiresCorrectToolForDrops()));

    // Vapor Pneumatic Network (Gas)
    public static final RegistrySupplier<VaporPneumaticValveBlock> VAPOR_PNEUMATIC_VALVE = BLOCKS.register("vapor_pneumatic_valve", name -> new VaporPneumaticValveBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(1.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticOneWayValveBlock> VAPOR_PNEUMATIC_ONE_WAY_VALVE = BLOCKS.register("vapor_pneumatic_one_way_valve", name -> new VaporPneumaticOneWayValveBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(1.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticDiverterBlock> VAPOR_PNEUMATIC_DIVERTER = BLOCKS.register("vapor_pneumatic_diverter", name -> new VaporPneumaticDiverterBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(2.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<MateriaPumpBlock> MATERIA_PUMP = BLOCKS.register("materia_pump", name -> new MateriaPumpBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops().noOcclusion()));

    // ==========================================
    // VAPOR PNEUMATIC PIPES (T2/T3 — Mfum/Msub)
    // ==========================================
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_COPPER    = BLOCKS.register("vapor_pneumatic_pipe_copper",    name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(1.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_IRON       = BLOCKS.register("vapor_pneumatic_pipe_iron",       name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(1.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_GOLD       = BLOCKS.register("vapor_pneumatic_pipe_gold",       name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).destroyTime(1.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_ARCANITE   = BLOCKS.register("vapor_pneumatic_pipe_arcanite",   name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_DIAMOND    = BLOCKS.register("vapor_pneumatic_pipe_diamond",    name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).destroyTime(2.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_VISCANITE  = BLOCKS.register("vapor_pneumatic_pipe_viscanite",  name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_GRAY).destroyTime(2.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_RESONITE   = BLOCKS.register("vapor_pneumatic_pipe_resonite",   name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).destroyTime(2.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_CHARGED_ARCANITE  = BLOCKS.register("vapor_pneumatic_pipe_charged_arcanite",  name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_CHARGED_VISCANITE = BLOCKS.register("vapor_pneumatic_pipe_charged_viscanite", name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_GRAY).destroyTime(3.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_CHARGED_RESONITE  = BLOCKS.register("vapor_pneumatic_pipe_charged_resonite",  name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).destroyTime(3.0f).requiresCorrectToolForDrops().noOcclusion()));

    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_CAPUTITE         = BLOCKS.register("vapor_pneumatic_pipe_caputite",         name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(3.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_CHARGED_CAPUTITE = BLOCKS.register("vapor_pneumatic_pipe_charged_caputite", name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(3.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_SANGUINITE        = BLOCKS.register("vapor_pneumatic_pipe_sanguinite",        name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).destroyTime(3.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_CHARGED_SANGUINITE = BLOCKS.register("vapor_pneumatic_pipe_charged_sanguinite", name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).destroyTime(4.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_MERCURITE        = BLOCKS.register("vapor_pneumatic_pipe_mercurite",        name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(4.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_CHARGED_MERCURITE = BLOCKS.register("vapor_pneumatic_pipe_charged_mercurite", name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(4.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_EUCLIDITE        = BLOCKS.register("vapor_pneumatic_pipe_euclidite",        name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).destroyTime(4.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_CHARGED_EUCLIDITE = BLOCKS.register("vapor_pneumatic_pipe_charged_euclidite", name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).destroyTime(5.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_ATHANORITE       = BLOCKS.register("vapor_pneumatic_pipe_athanorite",       name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).destroyTime(5.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VaporPneumaticPipeBlock> VAPOR_PNEUMATIC_PIPE_CHARGED_ATHANORITE = BLOCKS.register("vapor_pneumatic_pipe_charged_athanorite", name -> new VaporPneumaticPipeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).destroyTime(5.5f).requiresCorrectToolForDrops().noOcclusion()));

    // ==========================================
    // HYDRAULIC PIPELINE (T4 — Mliq)
    // ==========================================
    public static final RegistrySupplier<HydraulicPipelineBlock> HYDRAULIC_PIPELINE_IRON      = BLOCKS.register("hydraulic_pipeline_iron",      name -> new HydraulicPipelineBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(2.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<HydraulicPipelineBlock> HYDRAULIC_PIPELINE_ARCANITE  = BLOCKS.register("hydraulic_pipeline_arcanite",  name -> new HydraulicPipelineBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<HydraulicPipelineBlock> HYDRAULIC_PIPELINE_VISCANITE = BLOCKS.register("hydraulic_pipeline_viscanite", name -> new HydraulicPipelineBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_GRAY).destroyTime(3.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<HydraulicPipelineBlock> HYDRAULIC_PIPELINE_RESONITE  = BLOCKS.register("hydraulic_pipeline_resonite",  name -> new HydraulicPipelineBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).destroyTime(3.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<HydraulicPipelineBlock> HYDRAULIC_PIPELINE_CHARGED_ARCANITE  = BLOCKS.register("hydraulic_pipeline_charged_arcanite",  name -> new HydraulicPipelineBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(3.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<HydraulicPipelineBlock> HYDRAULIC_PIPELINE_CHARGED_VISCANITE = BLOCKS.register("hydraulic_pipeline_charged_viscanite", name -> new HydraulicPipelineBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_GRAY).destroyTime(3.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<HydraulicPipelineBlock> HYDRAULIC_PIPELINE_CHARGED_RESONITE  = BLOCKS.register("hydraulic_pipeline_charged_resonite",  name -> new HydraulicPipelineBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).destroyTime(3.5f).requiresCorrectToolForDrops().noOcclusion()));

    // ==========================================
    // VOLTAIC CONDUIT (T5 — Mvol)
    // ==========================================
    public static final RegistrySupplier<VoltaicConduitBlock> VOLTAIC_CONDUIT_ARCANITE          = BLOCKS.register("voltaic_conduit_arcanite",          name -> new VoltaicConduitBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VoltaicConduitBlock> VOLTAIC_CONDUIT_VISCANITE         = BLOCKS.register("voltaic_conduit_viscanite",         name -> new VoltaicConduitBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_GRAY).destroyTime(3.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VoltaicConduitBlock> VOLTAIC_CONDUIT_RESONITE          = BLOCKS.register("voltaic_conduit_resonite",          name -> new VoltaicConduitBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).destroyTime(3.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VoltaicConduitBlock> VOLTAIC_CONDUIT_CHARGED_ARCANITE  = BLOCKS.register("voltaic_conduit_charged_arcanite",  name -> new VoltaicConduitBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(3.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VoltaicConduitBlock> VOLTAIC_CONDUIT_CHARGED_VISCANITE = BLOCKS.register("voltaic_conduit_charged_viscanite", name -> new VoltaicConduitBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_GRAY).destroyTime(3.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<VoltaicConduitBlock> VOLTAIC_CONDUIT_CHARGED_RESONITE  = BLOCKS.register("voltaic_conduit_charged_resonite",  name -> new VoltaicConduitBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).destroyTime(3.5f).requiresCorrectToolForDrops().noOcclusion()));

    // ==========================================
    // T6 VISCOUS AGITATOR (Mcoa) — Caputite variants
    // ==========================================
    public static final RegistrySupplier<ViscousAgitatorBlock> VISCOUS_AGITATOR_CAPUTITE         = BLOCKS.register("viscous_agitator_caputite",         name -> new ViscousAgitatorBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).destroyTime(3.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<ViscousAgitatorBlock> VISCOUS_AGITATOR_CHARGED_CAPUTITE = BLOCKS.register("viscous_agitator_charged_caputite", name -> new ViscousAgitatorBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).destroyTime(3.5f).requiresCorrectToolForDrops().noOcclusion()));

    // ==========================================
    // T7 SANGUINE CONDUIT (Mich) — Sanguinite variants
    // ==========================================
    public static final RegistrySupplier<SanguineConduitBlock> SANGUINE_CONDUIT_SANGUINITE         = BLOCKS.register("sanguine_conduit_sanguinite",         name -> new SanguineConduitBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).destroyTime(3.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<SanguineConduitBlock> SANGUINE_CONDUIT_CHARGED_SANGUINITE = BLOCKS.register("sanguine_conduit_charged_sanguinite", name -> new SanguineConduitBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).destroyTime(4.0f).requiresCorrectToolForDrops().noOcclusion()));

    // ==========================================
    // T8 EQUILIBRIUM CONDUIT (Mtra) — Mercurite variants
    // ==========================================
    public static final RegistrySupplier<EquilibriumConduitBlock> EQUILIBRIUM_CONDUIT_MERCURITE         = BLOCKS.register("equilibrium_conduit_mercurite",         name -> new EquilibriumConduitBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_GRAY).destroyTime(4.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<EquilibriumConduitBlock> EQUILIBRIUM_CONDUIT_CHARGED_MERCURITE = BLOCKS.register("equilibrium_conduit_charged_mercurite", name -> new EquilibriumConduitBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_GRAY).destroyTime(4.5f).requiresCorrectToolForDrops().noOcclusion()));

    // ==========================================
    // T9 PRISTINE CONDUIT (Mper) — Euclidite variants
    // ==========================================
    public static final RegistrySupplier<PristineConduitBlock> PRISTINE_CONDUIT_EUCLIDITE         = BLOCKS.register("pristine_conduit_euclidite",         name -> new PristineConduitBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).destroyTime(4.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<PristineConduitBlock> PRISTINE_CONDUIT_CHARGED_EUCLIDITE = BLOCKS.register("pristine_conduit_charged_euclidite", name -> new PristineConduitBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).destroyTime(5.0f).requiresCorrectToolForDrops().noOcclusion()));

    // ==========================================
    // T10 ATHANOR CONDUIT (Mlim) — Athanorite variants
    // ==========================================
    public static final RegistrySupplier<AthanorConduitBlock> ATHANOR_CONDUIT_ATHANORITE         = BLOCKS.register("athanor_conduit_athanorite",         name -> new AthanorConduitBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).destroyTime(5.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<AthanorConduitBlock> ATHANOR_CONDUIT_CHARGED_ATHANORITE = BLOCKS.register("athanor_conduit_charged_athanorite", name -> new AthanorConduitBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).destroyTime(6.0f).requiresCorrectToolForDrops().noOcclusion()));

    public static final RegistrySupplier<DecompressionCouplerBlock> DECOMPRESSION_COUPLING = BLOCKS.register("decompression_coupling", name -> new DecompressionCouplerBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(2.0f).requiresCorrectToolForDrops().noOcclusion()));

    // ==========================================
    // ADVANCED ORBIS CELLS (Materia Vitae Network — higher Materia stages)
    // ==========================================
    public static final RegistrySupplier<SublimatedOrbisCellBlock> SUBLIMATED_ORBIS_CELL = BLOCKS.register("sublimated_orbis_cell", name -> new SublimatedOrbisCellBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.5f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<PneumaticCalixBlock>      PNEUMATIC_CALIX       = BLOCKS.register("pneumatic_calix",       name -> new PneumaticCalixBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).destroyTime(3.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<VoltaicCalixBlock>        VOLTAIC_CALIX         = BLOCKS.register("voltaic_calix",         name -> new VoltaicCalixBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).destroyTime(3.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<MatrixCalixBlock>         MATRIX_CALIX          = BLOCKS.register("matrix_calix",          name -> new MatrixCalixBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).destroyTime(3.5f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<ThecaCellBlock>           THECA_CELL            = BLOCKS.register("theca_cell",            name -> new ThecaCellBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).destroyTime(4.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<VasCellBlock>             VAS_CELL              = BLOCKS.register("vas_cell",              name -> new VasCellBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_GRAY).destroyTime(4.5f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<MonadCoreBlock>           MONAD_CORE            = BLOCKS.register("monad_core",            name -> new MonadCoreBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).destroyTime(5.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<AthanorCoreBlock>         ATHANOR_CORE          = BLOCKS.register("athanor_core",          name -> new AthanorCoreBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).destroyTime(6.0f).requiresCorrectToolForDrops()));

    // Developer & Creative Blocks
    public static final RegistrySupplier<CreativeMateriaGeneratorBlock> CREATIVE_MATERIA_GENERATOR = BLOCKS.register("creative_materia_generator", name -> new CreativeMateriaGeneratorBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(1.5f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<CreativeParticleGeneratorBlock> CREATIVE_PARTICLE_GENERATOR = BLOCKS.register("creative_particle_generator", name -> new CreativeParticleGeneratorBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(1.5f).requiresCorrectToolForDrops()));

    // ---  Materia Fume Pressure Vessel ---
    public static final RegistrySupplier<MateriaVesselControllerBlock> MATERIA_VESSEL_CONTROLLER = BLOCKS.register("materia_vessel_controller", name -> new MateriaVesselControllerBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<MateriaVesselPortBlock> MATERIA_VESSEL_PORT = BLOCKS.register("materia_vessel_port", name -> new MateriaVesselPortBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops()));
    static {
        AestheticGlassRegistry.init();
    }
    public static final RegistrySupplier<Block> ESSENCE_ENRICHED_GLASS = AestheticGlassRegistry.ESSENCE_ENRICHED_GLASS;
    public static final RegistrySupplier<Block> MATERIA_FUMUS_STRENGTHENED_GLASS = AestheticGlassRegistry.MATERIA_FUMUS_STRENGTHENED_GLASS;
    public static final RegistrySupplier<Block> MATERIA_LIQUIDA_ENRICHED_GLASS = AestheticGlassRegistry.MATERIA_LIQUIDA_ENRICHED_GLASS;
    public static final RegistrySupplier<Block> FRAGMENT_LATTICE_GLASS = AestheticGlassRegistry.FRAGMENT_LATTICE_GLASS;

    // --- Materia Fume Pressure Chamber ---
    public static final RegistrySupplier<Block> MATERIA_PRESSURE_CHAMBER_CONTROLLER = BLOCKS.register("materia_pressure_chamber_controller", name -> new MateriaPressureChamberControllerBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.5f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> ENRICHMENT_TABLE = BLOCKS.register("enrichment_table", name -> new EnrichmentTableBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(2.0f).requiresCorrectToolForDrops()));

    //Materia Vitae Contraptions
    public static final RegistrySupplier<Block> VIS_VITAE_ANCHOR = BLOCKS.register("vis_vitae_anchor", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(3.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> VIS_VITAE_CONDENSER = BLOCKS.register("vis_vitae_condenser", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> VIS_VITAE_VACUUM = BLOCKS.register("vis_vitae_vacuum", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(2.5f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> VITAE_BARREL = BLOCKS.register("vitae_barrel", name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.5f).sound(SoundType.WOOD)));

    // Materia Network
    public static final RegistrySupplier<MateriaFilterBlock> MATERIA_FILTER = BLOCKS.register("materia_filter", name -> new MateriaFilterBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).destroyTime(1.5f).requiresCorrectToolForDrops().noOcclusion()));

    // Crafting & Magic Stations
    public static final RegistrySupplier<AethericSynthesizerBlock> AETHERIC_SYNTHESIZER = BLOCKS.register("aetheric_synthesizer", name -> new AethericSynthesizerBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<AethericAutomatorBlock> AETHERIC_AUTOMATOR = BLOCKS.register("aetheric_automator", name -> new AethericAutomatorBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<SynthesizerUserInterfaceBlock> SYNTHESIZER_USER_INTERFACE = BLOCKS.register("synthesizer_user_interface", name -> new SynthesizerUserInterfaceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.5f).requiresCorrectToolForDrops().noOcclusion()));

    public static final RegistrySupplier<Block> ARCANE_LOOM = BLOCKS.register("arcane_loom", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.5f)));
    public static final RegistrySupplier<Block> ESSENCE_FORGE = BLOCKS.register("essence_forge", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.5f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> ARCANE_ANVIL = BLOCKS.register("arcane_anvil", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(5.0f).requiresCorrectToolForDrops()));

    // --- Dynamic Weapon Forging Blocks ---
    public static final RegistrySupplier<EidolicFocalPedestalBlock> EIDOLIC_FOCAL_PEDESTAL = BLOCKS.register("eidolic_focal_pedestal", name -> new EidolicFocalPedestalBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<AttunementPedestalBlock> ATTUNEMENT_PEDESTAL = BLOCKS.register("attunement_pedestal", name -> new AttunementPedestalBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<Block> MORPHIC_LOOM = BLOCKS.register("morphic_loom", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.5f)));

    // ==========================================
    // GRAVITY MANIPULATION BLOCKS
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.GravitationalAnchorBlock> GRAVITATIONAL_ANCHOR = BLOCKS.register("gravitational_anchor", name -> new ddraig.net.entropica.block.GravitationalAnchorBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<ddraig.net.entropica.block.GravLiftProjectorBlock> GRAV_LIFT_PROJECTOR = BLOCKS.register("grav_lift_projector", name -> new ddraig.net.entropica.block.GravLiftProjectorBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<ddraig.net.entropica.block.TidalPulseResonatorBlock> TIDAL_PULSE_RESONATOR = BLOCKS.register("tidal_pulse_resonator", name -> new ddraig.net.entropica.block.TidalPulseResonatorBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.5f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<ddraig.net.entropica.block.GravityCenterBlock> GRAVITY_CENTER = BLOCKS.register("gravity_center", name -> new ddraig.net.entropica.block.GravityCenterBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(4.0f).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistrySupplier<ddraig.net.entropica.block.CreativeGravityCenterBlock> CREATIVE_GRAVITY_CENTER = BLOCKS.register("creative_gravity_center", name -> new ddraig.net.entropica.block.CreativeGravityCenterBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(-1.0f).explosionResistance(3600000.0f).noOcclusion()));
    public static final RegistrySupplier<ddraig.net.entropica.block.GravitonBouncepadBlock> GRAVITON_BOUNCEPAD = BLOCKS.register("graviton_bouncepad", name -> new ddraig.net.entropica.block.GravitonBouncepadBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops().noOcclusion()));

    // Readout Blocks
    public static final RegistrySupplier<MateriaReadoutBlock> VIS_READOUT = BLOCKS.register("materia_readout", name -> new MateriaReadoutBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<EssenceReadoutBlock> ESSENCE_READOUT = BLOCKS.register("raw_materia_readout", name -> new EssenceReadoutBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops()));

    // --- Extraction Multiblock & Machines ---
    public static final RegistrySupplier<MateriaSimpleMachineBlock> MATERIA_SIMPLE_MACHINE_BLOCK = BLOCKS.register("materia_simple_machine_block", name -> new MateriaSimpleMachineBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<MateriaComplexMachineBlock> MATERIA_COMPLEX_MACHINE_BLOCK = BLOCKS.register("materia_complex_machine_block", name -> new MateriaComplexMachineBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(4.0f).requiresCorrectToolForDrops()));

    // --- Flora & Wood ---
    public static final RegistrySupplier<Block> RUBBER_LOG = BLOCKS.register("rubber_log", name -> new ddraig.net.entropica.block.RubberLogBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD).randomTicks()));
    public static final RegistrySupplier<Block> RUBBER_WOOD = BLOCKS.register("rubber_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_RUBBER_LOG = BLOCKS.register("stripped_rubber_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_RUBBER_WOOD = BLOCKS.register("stripped_rubber_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> RUBBER_PLANKS = BLOCKS.register("rubber_planks", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final net.minecraft.world.level.block.grower.TreeGrower RUBBER_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_rubber",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("entropica", "great_rubber_tree"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("entropica", "rubber_tree"))),
                    java.util.Optional.empty());
    public static final RegistrySupplier<Block> RUBBER_LEAVES = BLOCKS.register("rubber_leaves", name -> new ddraig.net.entropica.block.trees.EchoFruitingLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> RUBBER_SAPLING = BLOCKS.register("rubber_sapling", name -> new net.minecraft.world.level.block.SaplingBlock(RUBBER_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> SHIMMERPETAL = BLOCKS.register("shimmerpetal", name -> new ddraig.net.entropica.block.ShimmerpetalBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 10).noOcclusion()));

    
    // --- Astral-Veil Willow Set ---
    public static final net.minecraft.world.level.block.grower.TreeGrower ASTRAL_VEIL_WILLOW_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_astral_veil_willow",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("entropica", "great_astral_veil_willow_tree"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("entropica", "astral_veil_willow_tree"))),
                    java.util.Optional.empty());
    public static final RegistrySupplier<Block> ASTRAL_VEIL_WILLOW_LOG = BLOCKS.register("astral_veil_willow_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(2.0f).sound(SoundType.WOOD).lightLevel(state -> 3)));
    public static final RegistrySupplier<Block> STRIPPED_ASTRAL_VEIL_WILLOW_LOG = BLOCKS.register("stripped_astral_veil_willow_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(2.0f).sound(SoundType.WOOD).lightLevel(state -> 4)));
    public static final RegistrySupplier<Block> ASTRAL_VEIL_WILLOW_PLANKS = BLOCKS.register("astral_veil_willow_planks", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_VEIL_WILLOW_LEAVES = BLOCKS.register("astral_veil_willow_leaves", name -> new ddraig.net.entropica.block.trees.EchoFruitingLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> ASTRAL_VEIL_WILLOW_SAPLING = BLOCKS.register("astral_veil_willow_sapling", name -> new net.minecraft.world.level.block.SaplingBlock(ASTRAL_VEIL_WILLOW_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> ASTRAL_VEIL_WILLOW_VINES = BLOCKS.register("astral_veil_willow_vines", name -> new ddraig.net.entropica.block.AstralVeilWillowVinesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).noCollision().instabreak().sound(SoundType.VINE).noOcclusion()));

    // --- Void-Blight Mangrove Set ---
    public static final net.minecraft.world.level.block.grower.TreeGrower VOID_BLIGHT_MANGROVE_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_void_blight_mangrove",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("entropica", "great_void_blight_mangrove_tree"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("entropica", "void_blight_mangrove_tree"))),
                    java.util.Optional.empty());
    public static final RegistrySupplier<Block> VOID_BLIGHT_MANGROVE_LOG = BLOCKS.register("void_blight_mangrove_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_VOID_BLIGHT_MANGROVE_LOG = BLOCKS.register("stripped_void_blight_mangrove_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> VOID_BLIGHT_MANGROVE_PLANKS = BLOCKS.register("void_blight_mangrove_planks", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> VOID_BLIGHT_MANGROVE_LEAVES = BLOCKS.register("void_blight_mangrove_leaves", name -> new ddraig.net.entropica.block.trees.EchoFruitingLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> VOID_BLIGHT_MANGROVE_ROOT = BLOCKS.register("void_blight_mangrove_root", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).destroyTime(0.7f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> VOID_BLIGHT_MANGROVE_SAPLING = BLOCKS.register("void_blight_mangrove_sapling", name -> new net.minecraft.world.level.block.SaplingBlock(VOID_BLIGHT_MANGROVE_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));

    // --- Silver Pine Wood Set & Rimebloom ---
    public static final RegistrySupplier<Block> SILVER_PINE_LOG = BLOCKS.register("silver_pine_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SILVER_PINE_WOOD = BLOCKS.register("silver_pine_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_SILVER_PINE_LOG = BLOCKS.register("stripped_silver_pine_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_SILVER_PINE_WOOD = BLOCKS.register("stripped_silver_pine_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SILVER_PINE_PLANKS = BLOCKS.register("silver_pine_planks", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final net.minecraft.world.level.block.grower.TreeGrower SILVER_PINE_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_silver_pine",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("entropica", "cathedral_silver_pine"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("entropica", "tall_boreal_silver_pine"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> SILVER_PINE_LEAVES = BLOCKS.register("silver_pine_leaves", name -> new ddraig.net.entropica.block.biome19.SilverPineLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> SILVER_PINE_SAPLING = BLOCKS.register("silver_pine_sapling", name -> new net.minecraft.world.level.block.SaplingBlock(SILVER_PINE_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));

    // --- Amber-Wood Set ---
    public static final RegistrySupplier<Block> AMBER_LOG = BLOCKS.register("amber_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_WOOD = BLOCKS.register("amber_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_AMBER_LOG = BLOCKS.register("stripped_amber_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_AMBER_WOOD = BLOCKS.register("stripped_amber_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_PLANKS = BLOCKS.register("amber_planks", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final net.minecraft.world.level.block.grower.TreeGrower AMBER_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_amber",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("entropica", "great_amber_tree"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("entropica", "amber_tree"))),
                    java.util.Optional.empty());
    public static final RegistrySupplier<Block> AMBER_LEAVES = BLOCKS.register("amber_leaves", name -> new ddraig.net.entropica.block.trees.EchoFruitingLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> AMBER_SAPLING = BLOCKS.register("amber_sapling", name -> new net.minecraft.world.level.block.SaplingBlock(AMBER_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));

        public static final RegistrySupplier<Block> AEGIS_ROSE = BLOCKS.register("aegis_rose", name -> new ddraig.net.entropica.block.EntropicaFlowerBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 6).noOcclusion()));
    
    public static final RegistrySupplier<Block> SOUL_FLAME_ORCHID = BLOCKS.register("soul_flame_orchid", name -> new ddraig.net.entropica.block.SoulFlameOrchidBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 9).noOcclusion()));
    public static final RegistrySupplier<Block> AURORAL_BUTTERCUP = BLOCKS.register("auroral_buttercup", name -> new ddraig.net.entropica.block.AuroralButtercupBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 7).noOcclusion()));
    public static final RegistrySupplier<Block> STARDUST_BELL = BLOCKS.register("stardust_bell", name -> new ddraig.net.entropica.block.StardustBellBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 10).noOcclusion()));
    public static final RegistrySupplier<Block> FULGURITE_SWAMP_BLOOM = BLOCKS.register("fulgurite_swamp_bloom", name -> new ddraig.net.entropica.block.FulguriteSwampBloomBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 8).noOcclusion()));
    public static final RegistrySupplier<Block> GALE_BLOOM_DANDELION = BLOCKS.register("gale_bloom_dandelion", name -> new ddraig.net.entropica.block.GaleBloomDandelionBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_GRAY).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 4).noOcclusion()));
    public static final RegistrySupplier<Block> CRYO_STATIC_SHRUB = BLOCKS.register("cryo_static_shrub", name -> new ddraig.net.entropica.block.CryoStaticShrubBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 5).noOcclusion()));
    public static final RegistrySupplier<Block> VITREOUS_CACTUS = BLOCKS.register("vitreous_cactus", name -> new ddraig.net.entropica.block.VitreousCactusBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_GREEN).noCollision().instabreak().sound(SoundType.WOOL).randomTicks().lightLevel(state -> 6).noOcclusion()));
    public static final RegistrySupplier<Block> BARROW_MOSS = BLOCKS.register("barrow_moss", name -> new ddraig.net.entropica.block.BarrowMossBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.EMERALD).sound(SoundType.MOSS).lightLevel(state -> 7)));
    public static final RegistrySupplier<Block> BARROW_MOSS_CARPET = BLOCKS.register("barrow_moss_carpet", name -> new ddraig.net.entropica.block.BarrowMossCarpetBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.EMERALD).noCollision().instabreak().sound(SoundType.MOSS_CARPET).lightLevel(state -> 7).noOcclusion()));
    public static final RegistrySupplier<Block> ABYSSAL_WEEPROOT = BLOCKS.register("abyssal_weeproot", name -> new ddraig.net.entropica.block.AbyssalWeeprootBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).noCollision().randomTicks().instabreak().sound(SoundType.WEEPING_VINES).lightLevel(state -> 5).noOcclusion()));
    public static final RegistrySupplier<Block> ABYSSAL_WEEPROOT_PLANT = BLOCKS.register("abyssal_weeproot_plant", name -> new ddraig.net.entropica.block.AbyssalWeeprootPlantBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).noCollision().instabreak().sound(SoundType.WEEPING_VINES).lightLevel(state -> 5).noOcclusion()));
    public static final RegistrySupplier<Block> BLOOD_ROOT_SUCCULENT = BLOCKS.register("blood_root_succulent", name -> new ddraig.net.entropica.block.BloodRootSucculentBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 6).noOcclusion()));
    public static final RegistrySupplier<Block> VITAE_ORCHID = BLOCKS.register("vitae_orchid", name -> new ddraig.net.entropica.block.VitaeOrchidBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 8).noOcclusion()));
    public static final RegistrySupplier<Block> SPORE_BURST_PUFFBALL = BLOCKS.register("spore_burst_puffball", name -> new ddraig.net.entropica.block.SporeBurstPuffballBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_GREEN).noCollision().instabreak().sound(SoundType.SLIME_BLOCK).noOcclusion()));
    public static final RegistrySupplier<Block> FULGURITE_REED = BLOCKS.register("fulgurite_reed", name -> new ddraig.net.entropica.block.FulguriteReedBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).lightLevel(state -> 6).noOcclusion()));
    public static final RegistrySupplier<Block> GALE_THISTLE = BLOCKS.register("gale_thistle", name -> new ddraig.net.entropica.block.GaleThistleBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_GRAY).noCollision().instabreak().sound(SoundType.GRASS).noOcclusion()));
    public static final RegistrySupplier<Block> MIST_VEIL_MARSHMALLOW = BLOCKS.register("mist_veil_marshmallow", name -> new ddraig.net.entropica.block.MistVeilMarshmallowBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).noCollision().instabreak().sound(SoundType.WOOL).noOcclusion()));
    public static final RegistrySupplier<Block> AEGIS_SPIRE_ORCHID = BLOCKS.register("aegis_spire_orchid", name -> new ddraig.net.entropica.block.EntropicaFlowerBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).lightLevel(state -> 7).noOcclusion()));
    public static final RegistrySupplier<Block> TALL_AEGIS_SPIRE_ORCHID = BLOCKS.register("tall_aegis_spire_orchid", name -> new ddraig.net.entropica.block.AegisSpireOrchidBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).lightLevel(state -> 8).noOcclusion()));
    public static final RegistrySupplier<Block> PYRE_SPROUT = BLOCKS.register("pyre_sprout", name -> new ddraig.net.entropica.block.PyreSproutBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 10).noOcclusion()));
    public static final RegistrySupplier<Block> AURA_DRIFT_SEDGE = BLOCKS.register("aura_drift_sedge", name -> new ddraig.net.entropica.block.AuraDriftSedgeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PINK).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 8).noOcclusion()));
    public static final RegistrySupplier<Block> SPECTRAL_LANTERN_FLOWER = BLOCKS.register("spectral_lantern_flower", name -> new ddraig.net.entropica.block.SpectralLanternFlowerBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 12).noOcclusion()));
    public static final RegistrySupplier<Block> CINDER_SPORE_MUSHROOM = BLOCKS.register("cinder_spore_mushroom", name -> new ddraig.net.entropica.block.CinderSporeMushroomBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.EMERALD).noCollision().instabreak().sound(SoundType.FUNGUS).lightLevel(state -> 6).noOcclusion()));
    public static final RegistrySupplier<Block> NECROTIC_ROSE_OF_JERICHO = BLOCKS.register("necrotic_rose_of_jericho", name -> new ddraig.net.entropica.block.NecroticRoseOfJerichoBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).noCollision().instabreak().sound(SoundType.GRASS).noOcclusion()));
    public static final RegistrySupplier<Block> VOID_STALKER_ORCHID = BLOCKS.register("void_stalker_orchid", name -> new ddraig.net.entropica.block.VoidStalkerOrchidBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 6).noOcclusion()));
    public static final RegistrySupplier<Block> STARDUST_ALOE = BLOCKS.register("stardust_aloe", name -> new ddraig.net.entropica.block.StardustAloeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 6).noOcclusion()));
    public static final RegistrySupplier<Block> SANGUINE_LILY = BLOCKS.register("sanguine_lily", name -> new ddraig.net.entropica.block.SanguineLilyBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).sound(SoundType.LILY_PAD).lightLevel(state -> 5).noOcclusion()));
    public static final RegistrySupplier<Block> TALL_SOUL_FLAME_ORCHID = BLOCKS.register("tall_soul_flame_orchid", name -> new ddraig.net.entropica.block.EntropicaTallFlowerBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 10).noOcclusion()));
    public static final RegistrySupplier<Block> TALL_VITAE_ORCHID = BLOCKS.register("tall_vitae_orchid", name -> new ddraig.net.entropica.block.EntropicaTallFlowerBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 10).noOcclusion()));
    public static final RegistrySupplier<Block> TALL_VOID_STALKER_ORCHID = BLOCKS.register("tall_void_stalker_orchid", name -> new ddraig.net.entropica.block.EntropicaTallFlowerBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 8).noOcclusion()));
    public static final RegistrySupplier<Block> TALL_AEGIS_ROSE = BLOCKS.register("tall_aegis_rose", name -> new ddraig.net.entropica.block.EntropicaTallFlowerBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PINK).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 8).noOcclusion()));
    public static final RegistrySupplier<Block> AURORAL_LILY_PAD = BLOCKS.register("auroral_lily_pad", name -> new ddraig.net.entropica.block.AuroralLilyPadBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_GREEN).sound(SoundType.LILY_PAD).instabreak().lightLevel(state -> 11).randomTicks().noOcclusion()));
    public static final RegistrySupplier<Block> TALL_NECROTIC_ROSE_OF_JERICHO = BLOCKS.register("tall_necrotic_rose_of_jericho", name -> new ddraig.net.entropica.block.EntropicaTallFlowerBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).noCollision().instabreak().sound(SoundType.GRASS).noOcclusion()));
    public static final RegistrySupplier<Block> CINDER_GRIP_LICHEN = BLOCKS.register("cinder_grip_lichen", name -> new ddraig.net.entropica.block.CinderGripLichenBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).noCollision().instabreak().sound(SoundType.GLOW_LICHEN).lightLevel(net.minecraft.world.level.block.GlowLichenBlock.emission(7)).noOcclusion()));
    public static final RegistrySupplier<Block> SOOT_SHROUD_FUNGI = BLOCKS.register("soot_shroud_fungi", name -> new ddraig.net.entropica.block.SootShroudFungiBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).noCollision().instabreak().sound(SoundType.FUNGUS).lightLevel(state -> 8).noOcclusion()));
        public static final RegistrySupplier<Block> STATIC_SPEAR_GRASS = BLOCKS.register("static_spear_grass", name -> new ddraig.net.entropica.block.StaticSpearGrassBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).sound(SoundType.GRASS).noCollision().instabreak().lightLevel(s -> 3).noOcclusion()));
    public static final RegistrySupplier<Block> AMBER_NECTAR_BLOSSOM = BLOCKS.register("amber_nectar_blossom", name -> new ddraig.net.entropica.block.AmberNectarBlossomBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).sound(SoundType.GRASS).noCollision().instabreak().lightLevel(s -> 5).noOcclusion()));
    public static final RegistrySupplier<Block> RIMEBLOOM = BLOCKS.register("rimebloom", name -> new ddraig.net.entropica.block.RimebloomBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).sound(SoundType.GRASS).noCollision().instabreak().lightLevel(s -> 3).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_AURA_DRIFT_SEDGE = BLOCKS.register("potted_aura_drift_sedge", name -> new FlowerPotBlock(ModBlocks.AURA_DRIFT_SEDGE.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_SPECTRAL_LANTERN_FLOWER = BLOCKS.register("potted_spectral_lantern_flower", name -> new FlowerPotBlock(ModBlocks.SPECTRAL_LANTERN_FLOWER.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_CINDER_SPORE_MUSHROOM = BLOCKS.register("potted_cinder_spore_mushroom", name -> new FlowerPotBlock(ModBlocks.CINDER_SPORE_MUSHROOM.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_NECROTIC_ROSE_OF_JERICHO = BLOCKS.register("potted_necrotic_rose_of_jericho", name -> new FlowerPotBlock(ModBlocks.NECROTIC_ROSE_OF_JERICHO.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_VOID_STALKER_ORCHID = BLOCKS.register("potted_void_stalker_orchid", name -> new FlowerPotBlock(ModBlocks.VOID_STALKER_ORCHID.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_STARDUST_ALOE = BLOCKS.register("potted_stardust_aloe", name -> new FlowerPotBlock(ModBlocks.STARDUST_ALOE.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_BLOOD_ROOT_SUCCULENT = BLOCKS.register("potted_blood_root_succulent", name -> new FlowerPotBlock(ModBlocks.BLOOD_ROOT_SUCCULENT.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_AEGIS_SPIRE_ORCHID = BLOCKS.register("potted_aegis_spire_orchid", name -> new FlowerPotBlock(ModBlocks.AEGIS_SPIRE_ORCHID.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_SPORE_BURST_PUFFBALL = BLOCKS.register("potted_spore_burst_puffball", name -> new FlowerPotBlock(ModBlocks.SPORE_BURST_PUFFBALL.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_VITAE_ORCHID = BLOCKS.register("potted_vitae_orchid", name -> new FlowerPotBlock(ModBlocks.VITAE_ORCHID.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_SANGUINE_LILY = BLOCKS.register("potted_sanguine_lily", name -> new FlowerPotBlock(ModBlocks.SANGUINE_LILY.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_ABYSSAL_WEEPROOT = BLOCKS.register("potted_abyssal_weeproot", name -> new FlowerPotBlock(ModBlocks.ABYSSAL_WEEPROOT.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_FULGURITE_SWAMP_BLOOM = BLOCKS.register("potted_fulgurite_swamp_bloom", name -> new FlowerPotBlock(ModBlocks.FULGURITE_SWAMP_BLOOM.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_CRYO_STATIC_SHRUB = BLOCKS.register("potted_cryo_static_shrub", name -> new FlowerPotBlock(ModBlocks.CRYO_STATIC_SHRUB.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_VITREOUS_CACTUS = BLOCKS.register("potted_vitreous_cactus", name -> new FlowerPotBlock(ModBlocks.VITREOUS_CACTUS.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_SOOT_SHROUD_FUNGI = BLOCKS.register("potted_soot_shroud_fungi", name -> new FlowerPotBlock(ModBlocks.SOOT_SHROUD_FUNGI.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_STATIC_SPEAR_GRASS = BLOCKS.register("potted_static_spear_grass", name -> new FlowerPotBlock(ModBlocks.STATIC_SPEAR_GRASS.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_AMBER_NECTAR_BLOSSOM = BLOCKS.register("potted_amber_nectar_blossom", name -> new FlowerPotBlock(ModBlocks.AMBER_NECTAR_BLOSSOM.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_RIMEBLOOM = BLOCKS.register("potted_rimebloom", name -> new FlowerPotBlock(ModBlocks.RIMEBLOOM.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));

    
    public static final RegistrySupplier<Block> SPORE_CANNON_PUFFBALL = BLOCKS.register("spore_cannon_puffball", name -> new ddraig.net.entropica.block.SporeCannonPuffballBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).sound(SoundType.GRASS).noCollision().instabreak().lightLevel(s -> 6).noOcclusion()));
    public static final RegistrySupplier<Block> PYRE_THORN_LAUNCHER = BLOCKS.register("pyre_thorn_launcher", name -> new ddraig.net.entropica.block.PyreThornLauncherBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).sound(SoundType.GRASS).noCollision().instabreak().lightLevel(s -> 8).noOcclusion()));
    public static final RegistrySupplier<Block> SPORE_BEARING_PITCHER_PLUMP = BLOCKS.register("spore_bearing_pitcher_plump", name -> new ddraig.net.entropica.block.SporeBearingPitcherPlumpBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_GREEN).sound(SoundType.GRASS).noCollision().instabreak().lightLevel(s -> 5).noOcclusion()));
    public static final RegistrySupplier<Block> BLOOD_TENDRIL_BRAMBLE = BLOCKS.register("blood_tendril_bramble", name -> new ddraig.net.entropica.block.BloodTendrilBrambleBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).sound(SoundType.GRASS).noCollision().instabreak().noOcclusion()));
    public static final RegistrySupplier<Block> SOOT_VEIL_BLIGHT_CAP = BLOCKS.register("soot_veil_blight_cap", name -> new ddraig.net.entropica.block.SootVeilBlightCapBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).sound(SoundType.FUNGUS).noCollision().instabreak().lightLevel(s -> 6).noOcclusion()));
    public static final RegistrySupplier<Block> MAGMA_GRIP_TENDRILS = BLOCKS.register("magma_grip_tendrils", name -> new ddraig.net.entropica.block.MagmaGripTendrilsBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).sound(SoundType.GLOW_LICHEN).noCollision().instabreak().lightLevel(net.minecraft.world.level.block.GlowLichenBlock.emission(9)).noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_SPORE_CANNON_PUFFBALL = BLOCKS.register("potted_spore_cannon_puffball", name -> new FlowerPotBlock(ModBlocks.SPORE_CANNON_PUFFBALL.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_PYRE_THORN_LAUNCHER = BLOCKS.register("potted_pyre_thorn_launcher", name -> new FlowerPotBlock(ModBlocks.PYRE_THORN_LAUNCHER.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_SPORE_BEARING_PITCHER_PLUMP = BLOCKS.register("potted_spore_bearing_pitcher_plump", name -> new FlowerPotBlock(ModBlocks.SPORE_BEARING_PITCHER_PLUMP.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_BLOOD_TENDRIL_BRAMBLE = BLOCKS.register("potted_blood_tendril_bramble", name -> new FlowerPotBlock(ModBlocks.BLOOD_TENDRIL_BRAMBLE.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));
    public static final RegistrySupplier<Block> POTTED_SOOT_VEIL_BLIGHT_CAP = BLOCKS.register("potted_soot_veil_blight_cap", name -> new FlowerPotBlock(ModBlocks.SOOT_VEIL_BLIGHT_CAP.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).setId(ResourceKey.create(Registries.BLOCK, name))));

    public static final RegistrySupplier<Block> BARROW_FUNGAL_SHELF_CAP = BLOCKS.register("barrow_fungal_shelf_cap", name -> new ddraig.net.entropica.block.BarrowFungalShelfCapBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_GREEN).sound(SoundType.FUNGUS).instabreak().lightLevel(s -> 5).noOcclusion()));
    public static final RegistrySupplier<Block> SPORE_FUNGAL_SHELF_CAP = BLOCKS.register("spore_fungal_shelf_cap", name -> new ddraig.net.entropica.block.SporeFungalShelfCapBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_GREEN).sound(SoundType.FUNGUS).instabreak().lightLevel(s -> 6).noOcclusion()));
    public static final RegistrySupplier<Block> BLIGHT_FUNGAL_SHELF_CAP = BLOCKS.register("blight_fungal_shelf_cap", name -> new ddraig.net.entropica.block.BlightFungalShelfCapBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_GREEN).sound(SoundType.FUNGUS).instabreak().lightLevel(s -> 4).noOcclusion()));
    public static final RegistrySupplier<Block> FROST_FUNGAL_SHELF_CAP = BLOCKS.register("frost_fungal_shelf_cap", name -> new ddraig.net.entropica.block.FrostFungalShelfCapBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).sound(SoundType.FUNGUS).instabreak().lightLevel(s -> 4).noOcclusion()));
    public static final RegistrySupplier<Block> CINDER_FUNGAL_SHELF_CAP = BLOCKS.register("cinder_fungal_shelf_cap", name -> new ddraig.net.entropica.block.CinderFungalShelfCapBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).sound(SoundType.FUNGUS).instabreak().lightLevel(s -> 8).noOcclusion()));
    public static final RegistrySupplier<Block> ASTRAL_FUNGAL_SHELF_CAP = BLOCKS.register("astral_fungal_shelf_cap", name -> new ddraig.net.entropica.block.AstralFungalShelfCapBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).sound(SoundType.FUNGUS).instabreak().lightLevel(s -> 7).noOcclusion()));
    public static final RegistrySupplier<Block> DAWN_FUNGAL_SHELF_CAP = BLOCKS.register("dawn_fungal_shelf_cap", name -> new ddraig.net.entropica.block.DawnFungalShelfCapBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).sound(SoundType.FUNGUS).instabreak().lightLevel(s -> 12).noOcclusion()));
    public static final RegistrySupplier<Block> SANGUINE_FUNGAL_SHELF_CAP = BLOCKS.register("sanguine_fungal_shelf_cap", name -> new ddraig.net.entropica.block.SanguineFungalShelfCapBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).sound(SoundType.FUNGUS).instabreak().lightLevel(s -> 6).noOcclusion()));
    public static final RegistrySupplier<Block> STATIC_FUNGAL_SHELF_CAP = BLOCKS.register("static_fungal_shelf_cap", name -> new ddraig.net.entropica.block.StaticFungalShelfCapBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).sound(SoundType.FUNGUS).instabreak().lightLevel(s -> 6).noOcclusion()));
    public static final RegistrySupplier<Block> PYROCYST_ALGAE = BLOCKS.register("pyrocyst_algae", name -> new ddraig.net.entropica.block.PyrocystAlgaeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).sound(SoundType.MOSS_CARPET).instabreak().randomTicks().lightLevel(state -> 11).noOcclusion()));
















    public static final RegistrySupplier<VaporPneumaticInputPortBlock> VAPOR_PNEUMATIC_INPUT_PORT = BLOCKS.register("vapor_pneumatic_input_port", name -> new VaporPneumaticInputPortBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<HydraulicInputPortBlock> HYDRAULIC_INPUT_PORT = BLOCKS.register("hydraulic_input_port", name -> new HydraulicInputPortBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<ExtractorOutputPortBlock> EXTRACTOR_OUTPUT_PORT = BLOCKS.register("extractor_output_port", name -> new ExtractorOutputPortBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops()));

    public static final RegistrySupplier<EssenceNodeIdentifierBlock> ESSENCE_NODE_IDENTIFIER_BLOCK = BLOCKS.register("essence_node_identifier_block", name -> new EssenceNodeIdentifierBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(4.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<MateriaExtractionApparatusBlock> MATERIA_EXTRACTION_APPARATUS = BLOCKS.register("materia_extraction_apparatus", name -> new MateriaExtractionApparatusBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(4.0f).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<MateriaExtractorBaseBlock> MATERIA_EXTRACTOR_BASE = BLOCKS.register("materia_extractor_base", name -> new MateriaExtractorBaseBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(4.0f).requiresCorrectToolForDrops()));

    public static final RegistrySupplier<MateriaMotorBlock> MATERIA_MOTOR = BLOCKS.register("materia_motor", name -> new MateriaMotorBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.5f).requiresCorrectToolForDrops()));

    // --- Void Rifts Logistics ---
    public static final RegistrySupplier<VoidRiftBlock> VOID_RIFT = BLOCKS.register("void_rift", name -> new VoidRiftBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name))));

    // --- Crucible & Ritual Bowls ---
    public static final RegistrySupplier<CrucibleBlock> CRUCIBLE = BLOCKS.register("crucible", name -> new CrucibleBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).noOcclusion()));

    public static final RegistrySupplier<RitualBowlBlock> MARBLE_RITUAL_BOWL = BLOCKS.register("marble_ritual_bowl", name -> new RitualBowlBlock(RitualBowlBlock.BowlVariant.MARBLE, BlockBehaviour.Properties.ofFullCopy(Blocks.QUARTZ_BLOCK).setId(ResourceKey.create(Registries.BLOCK, name)).noOcclusion()));
    public static final RegistrySupplier<RitualBowlBlock> BASALT_RITUAL_BOWL = BLOCKS.register("basalt_ritual_bowl", name -> new RitualBowlBlock(RitualBowlBlock.BowlVariant.BASALT, BlockBehaviour.Properties.ofFullCopy(Blocks.BASALT).setId(ResourceKey.create(Registries.BLOCK, name)).noOcclusion()));
    public static final RegistrySupplier<RitualBowlBlock> GRANITE_RITUAL_BOWL = BLOCKS.register("granite_ritual_bowl", name -> new RitualBowlBlock(RitualBowlBlock.BowlVariant.GRANITE, BlockBehaviour.Properties.ofFullCopy(Blocks.GRANITE).setId(ResourceKey.create(Registries.BLOCK, name)).noOcclusion()));

    // --- Runic Scribing & Research ---
    public static final RegistrySupplier<ddraig.net.entropica.block.ScribedChalkBlock> SCRIBED_CHALK =
            BLOCKS.register("scribed_chalk", name -> new ddraig.net.entropica.block.ScribedChalkBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).noCollision().noOcclusion().instabreak().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).lightLevel(state -> state.getValue(ddraig.net.entropica.block.ScribedChalkBlock.LIGHT))));
            
    public static final RegistrySupplier<net.minecraft.world.level.block.Block> VISCANITE_SYNTHESIZER =
            BLOCKS.register("viscanite_synthesizer", name -> new net.minecraft.world.level.block.Block(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops()));
            
    public static final RegistrySupplier<ddraig.net.entropica.block.ScribingControllerBlock> SCRIBING_CONTROLLER =
            BLOCKS.register("scribing_controller", name -> new ddraig.net.entropica.block.ScribingControllerBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(4.0f).requiresCorrectToolForDrops().noOcclusion()));
            
    public static final RegistrySupplier<ddraig.net.entropica.block.ViscanitePistonPressBlock> VISCANITE_PISTON_PRESS =
            BLOCKS.register("viscanite_piston_press", name -> new ddraig.net.entropica.block.ViscanitePistonPressBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(4.0f).requiresCorrectToolForDrops().noOcclusion()));
            
    public static final RegistrySupplier<ddraig.net.entropica.block.DraftingTableBlock> DRAFTING_TABLE =
            BLOCKS.register("drafting_table", name -> new ddraig.net.entropica.block.DraftingTableBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.5f).noOcclusion()));
            
    public static final RegistrySupplier<ddraig.net.entropica.block.ResearchBenchBlock> RESEARCH_BENCH =
            BLOCKS.register("research_bench", name -> new ddraig.net.entropica.block.ResearchBenchBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.5f).requiresCorrectToolForDrops().noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.EssenceRepulsionWardBlock> ESSENCE_REPULSION_WARD =
            BLOCKS.register("essence_repulsion_ward", name -> new ddraig.net.entropica.block.EssenceRepulsionWardBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(net.minecraft.world.level.material.MapColor.METAL).destroyTime(3.5f).requiresCorrectToolForDrops().noOcclusion()));

    // --- MATERIA BLESSING ---
    public static final RegistrySupplier<MateriaBlessingBlock> MATERIA_BLESSING =
            BLOCKS.register("materia_blessing", name -> new MateriaBlessingBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(3.0f).explosionResistance(6.0f).noOcclusion().sound(SoundType.AMETHYST).lightLevel(state -> 8)));

    public static final RegistrySupplier<ddraig.net.entropica.block.GreaterMateriaBlessingBlock> GREATER_MATERIA_BLESSING =
            BLOCKS.register("greater_materia_blessing", name -> new ddraig.net.entropica.block.GreaterMateriaBlessingBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(5.0f).explosionResistance(10.0f).noOcclusion().sound(SoundType.AMETHYST).lightLevel(state -> 12)));

    public static final List<RegistrySupplier<?>> SIMPLE_BLOCKS = List.of(
            ENTROPIC_ORE, VORPALITE_ORE, SORROWSTONE_ORE, UMBRALITE_ORE,
            AETERIUM_CRYSTAL_BLOCK, BUDDING_AETERIUM, SMALL_AETERIUM_BUD, MEDIUM_AETERIUM_BUD, LARGE_AETERIUM_BUD, AETERIUM_CLUSTER,
            IGNISITE_CRYSTAL_BLOCK, BUDDING_IGNISITE, SMALL_IGNISITE_BUD, MEDIUM_IGNISITE_BUD, LARGE_IGNISITE_BUD, IGNISITE_CLUSTER,
            MORTISITE_CRYSTAL_BLOCK, BUDDING_MORTISITE, SMALL_MORTISITE_BUD, MEDIUM_MORTISITE_BUD, LARGE_MORTISITE_BUD, MORTISITE_CLUSTER,
            ARCANE_BRICK, ARCANITE_PLATING, ARCANE_CLAY_BLOCK, MATERIA_PLUME,
            VIS_VITAE_ANCHOR, VIS_VITAE_CONDENSER, VIS_VITAE_VACUUM, VITAE_BARREL,
            MATERIA_FILTER, ARCANE_LOOM, ESSENCE_FORGE,
            ARCANE_ANVIL, MORPHIC_LOOM, MATERIA_EXHAUST, MATERIA_SIMPLE_MACHINE_BLOCK, MATERIA_COMPLEX_MACHINE_BLOCK,
            VAPOR_PNEUMATIC_INPUT_PORT, HYDRAULIC_INPUT_PORT, EXTRACTOR_OUTPUT_PORT,
            ESSENCE_NODE_IDENTIFIER_BLOCK, MATERIA_EXTRACTION_APPARATUS, MATERIA_EXTRACTOR_BASE, MATERIA_MOTOR,
            CREATIVE_PARTICLE_GENERATOR,
            VISCANITE_SYNTHESIZER, SCRIBING_CONTROLLER, VISCANITE_PISTON_PRESS, DRAFTING_TABLE, RESEARCH_BENCH,
            ESSENCE_REPULSION_WARD
    );

    @ExpectPlatform
    public static RegistrySupplier<Block> registerDilutedEssenceBlock() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static RegistrySupplier<Block> registerLiquidStarlightBlock() {
        throw new AssertionError();
    }

    // --- 5 Wood Suite Expansion Blocks ---
    public static final RegistrySupplier<Block> ASTRAL_VEIL_WILLOW_WOOD = BLOCKS.register("astral_veil_willow_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_ASTRAL_VEIL_WILLOW_WOOD = BLOCKS.register("stripped_astral_veil_willow_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_VEIL_WILLOW_STAIRS = BLOCKS.register("astral_veil_willow_stairs", name -> new StairBlock(ModBlocks.ASTRAL_VEIL_WILLOW_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_VEIL_WILLOW_SLAB = BLOCKS.register("astral_veil_willow_slab", name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_VEIL_WILLOW_VERTICAL_SLAB = BLOCKS.register("astral_veil_willow_vertical_slab", name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_VEIL_WILLOW_FENCE = BLOCKS.register("astral_veil_willow_fence", name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_VEIL_WILLOW_FENCE_GATE = BLOCKS.register("astral_veil_willow_fence_gate", name -> new FenceGateBlock(WoodType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_VEIL_WILLOW_BUTTON = BLOCKS.register("astral_veil_willow_button", name -> new ButtonBlock(BlockSetType.OAK, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_VEIL_WILLOW_PRESSURE_PLATE = BLOCKS.register("astral_veil_willow_pressure_plate", name -> new PressurePlateBlock(BlockSetType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> VOID_BLIGHT_MANGROVE_WOOD = BLOCKS.register("void_blight_mangrove_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_VOID_BLIGHT_MANGROVE_WOOD = BLOCKS.register("stripped_void_blight_mangrove_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> VOID_BLIGHT_MANGROVE_STAIRS = BLOCKS.register("void_blight_mangrove_stairs", name -> new StairBlock(ModBlocks.VOID_BLIGHT_MANGROVE_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> VOID_BLIGHT_MANGROVE_SLAB = BLOCKS.register("void_blight_mangrove_slab", name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> VOID_BLIGHT_MANGROVE_VERTICAL_SLAB = BLOCKS.register("void_blight_mangrove_vertical_slab", name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> VOID_BLIGHT_MANGROVE_FENCE = BLOCKS.register("void_blight_mangrove_fence", name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> VOID_BLIGHT_MANGROVE_FENCE_GATE = BLOCKS.register("void_blight_mangrove_fence_gate", name -> new FenceGateBlock(WoodType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> VOID_BLIGHT_MANGROVE_BUTTON = BLOCKS.register("void_blight_mangrove_button", name -> new ButtonBlock(BlockSetType.OAK, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> VOID_BLIGHT_MANGROVE_PRESSURE_PLATE = BLOCKS.register("void_blight_mangrove_pressure_plate", name -> new PressurePlateBlock(BlockSetType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> RUBBER_STAIRS = BLOCKS.register("rubber_stairs", name -> new StairBlock(ModBlocks.RUBBER_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> RUBBER_SLAB = BLOCKS.register("rubber_slab", name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> RUBBER_VERTICAL_SLAB = BLOCKS.register("rubber_vertical_slab", name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> RUBBER_FENCE = BLOCKS.register("rubber_fence", name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> RUBBER_FENCE_GATE = BLOCKS.register("rubber_fence_gate", name -> new FenceGateBlock(WoodType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> RUBBER_BUTTON = BLOCKS.register("rubber_button", name -> new ButtonBlock(BlockSetType.OAK, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> RUBBER_PRESSURE_PLATE = BLOCKS.register("rubber_pressure_plate", name -> new PressurePlateBlock(BlockSetType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SILVER_PINE_STAIRS = BLOCKS.register("silver_pine_stairs", name -> new StairBlock(ModBlocks.SILVER_PINE_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SILVER_PINE_SLAB = BLOCKS.register("silver_pine_slab", name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SILVER_PINE_VERTICAL_SLAB = BLOCKS.register("silver_pine_vertical_slab", name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SILVER_PINE_FENCE = BLOCKS.register("silver_pine_fence", name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SILVER_PINE_FENCE_GATE = BLOCKS.register("silver_pine_fence_gate", name -> new FenceGateBlock(WoodType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SILVER_PINE_BUTTON = BLOCKS.register("silver_pine_button", name -> new ButtonBlock(BlockSetType.OAK, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SILVER_PINE_PRESSURE_PLATE = BLOCKS.register("silver_pine_pressure_plate", name -> new PressurePlateBlock(BlockSetType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_STAIRS = BLOCKS.register("amber_stairs", name -> new StairBlock(ModBlocks.AMBER_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_SLAB = BLOCKS.register("amber_slab", name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_VERTICAL_SLAB = BLOCKS.register("amber_vertical_slab", name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_FENCE = BLOCKS.register("amber_fence", name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_FENCE_GATE = BLOCKS.register("amber_fence_gate", name -> new FenceGateBlock(WoodType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_BUTTON = BLOCKS.register("amber_button", name -> new ButtonBlock(BlockSetType.OAK, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_PRESSURE_PLATE = BLOCKS.register("amber_pressure_plate", name -> new PressurePlateBlock(BlockSetType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));

    // --- 4 Tree Families Expansion (56 Blocks) ---
    public static final RegistrySupplier<Block> PYRE_ASH_CEDAR_LOG = BLOCKS.register("pyre_ash_cedar_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_PYRE_ASH_CEDAR_LOG = BLOCKS.register("stripped_pyre_ash_cedar_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> PYRE_ASH_CEDAR_WOOD = BLOCKS.register("pyre_ash_cedar_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_PYRE_ASH_CEDAR_WOOD = BLOCKS.register("stripped_pyre_ash_cedar_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> PYRE_ASH_CEDAR_PLANKS = BLOCKS.register("pyre_ash_cedar_planks", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final net.minecraft.world.level.block.grower.TreeGrower PYRE_ASH_CEDAR_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_pyre_ash_cedar",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("entropica", "great_pyre_ash_cedar_tree"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("entropica", "pyre_ash_cedar_tree"))),
                    java.util.Optional.empty());
    public static final RegistrySupplier<Block> PYRE_ASH_CEDAR_LEAVES = BLOCKS.register("pyre_ash_cedar_leaves", name -> new ddraig.net.entropica.block.trees.EchoFruitingLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> PYRE_ASH_CEDAR_SAPLING = BLOCKS.register("pyre_ash_cedar_sapling", name -> new ddraig.net.entropica.block.trees.SoulfireAshSaplingBlock(PYRE_ASH_CEDAR_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> PYRE_ASH_CEDAR_STAIRS = BLOCKS.register("pyre_ash_cedar_stairs", name -> new StairBlock(ModBlocks.PYRE_ASH_CEDAR_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> PYRE_ASH_CEDAR_SLAB = BLOCKS.register("pyre_ash_cedar_slab", name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> PYRE_ASH_CEDAR_VERTICAL_SLAB = BLOCKS.register("pyre_ash_cedar_vertical_slab", name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> PYRE_ASH_CEDAR_FENCE = BLOCKS.register("pyre_ash_cedar_fence", name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> PYRE_ASH_CEDAR_FENCE_GATE = BLOCKS.register("pyre_ash_cedar_fence_gate", name -> new FenceGateBlock(WoodType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> PYRE_ASH_CEDAR_BUTTON = BLOCKS.register("pyre_ash_cedar_button", name -> new ButtonBlock(BlockSetType.OAK, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> PYRE_ASH_CEDAR_PRESSURE_PLATE = BLOCKS.register("pyre_ash_cedar_pressure_plate", name -> new PressurePlateBlock(BlockSetType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ABYSSAL_SPORE_CYPRESS_LOG = BLOCKS.register("abyssal_spore_cypress_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_ABYSSAL_SPORE_CYPRESS_LOG = BLOCKS.register("stripped_abyssal_spore_cypress_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ABYSSAL_SPORE_CYPRESS_WOOD = BLOCKS.register("abyssal_spore_cypress_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_ABYSSAL_SPORE_CYPRESS_WOOD = BLOCKS.register("stripped_abyssal_spore_cypress_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ABYSSAL_SPORE_CYPRESS_PLANKS = BLOCKS.register("abyssal_spore_cypress_planks", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final net.minecraft.world.level.block.grower.TreeGrower ABYSSAL_SPORE_CYPRESS_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_abyssal_spore_cypress",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("entropica", "great_abyssal_spore_cypress_tree"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("entropica", "abyssal_spore_cypress_tree"))),
                    java.util.Optional.empty());
    public static final RegistrySupplier<Block> ABYSSAL_SPORE_CYPRESS_LEAVES = BLOCKS.register("abyssal_spore_cypress_leaves", name -> new ddraig.net.entropica.block.trees.EchoFruitingLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> ABYSSAL_SPORE_CYPRESS_SAPLING = BLOCKS.register("abyssal_spore_cypress_sapling", name -> new net.minecraft.world.level.block.SaplingBlock(ABYSSAL_SPORE_CYPRESS_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> ABYSSAL_SPORE_CYPRESS_STAIRS = BLOCKS.register("abyssal_spore_cypress_stairs", name -> new StairBlock(ModBlocks.ABYSSAL_SPORE_CYPRESS_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ABYSSAL_SPORE_CYPRESS_SLAB = BLOCKS.register("abyssal_spore_cypress_slab", name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ABYSSAL_SPORE_CYPRESS_VERTICAL_SLAB = BLOCKS.register("abyssal_spore_cypress_vertical_slab", name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ABYSSAL_SPORE_CYPRESS_FENCE = BLOCKS.register("abyssal_spore_cypress_fence", name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ABYSSAL_SPORE_CYPRESS_FENCE_GATE = BLOCKS.register("abyssal_spore_cypress_fence_gate", name -> new FenceGateBlock(WoodType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ABYSSAL_SPORE_CYPRESS_BUTTON = BLOCKS.register("abyssal_spore_cypress_button", name -> new ButtonBlock(BlockSetType.OAK, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ABYSSAL_SPORE_CYPRESS_PRESSURE_PLATE = BLOCKS.register("abyssal_spore_cypress_pressure_plate", name -> new PressurePlateBlock(BlockSetType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STARLIGHT_AETHER_BIRCH_LOG = BLOCKS.register("starlight_aether_birch_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_STARLIGHT_AETHER_BIRCH_LOG = BLOCKS.register("stripped_starlight_aether_birch_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STARLIGHT_AETHER_BIRCH_WOOD = BLOCKS.register("starlight_aether_birch_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_STARLIGHT_AETHER_BIRCH_WOOD = BLOCKS.register("stripped_starlight_aether_birch_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STARLIGHT_AETHER_BIRCH_PLANKS = BLOCKS.register("starlight_aether_birch_planks", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final net.minecraft.world.level.block.grower.TreeGrower STARLIGHT_AETHER_BIRCH_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_starlight_aether_birch",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("entropica", "great_starlight_aether_birch_tree"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("entropica", "starlight_aether_birch_tree"))),
                    java.util.Optional.empty());
    public static final RegistrySupplier<Block> STARLIGHT_AETHER_BIRCH_LEAVES = BLOCKS.register("starlight_aether_birch_leaves", name -> new ddraig.net.entropica.block.trees.EchoFruitingLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> STARLIGHT_AETHER_BIRCH_SAPLING = BLOCKS.register("starlight_aether_birch_sapling", name -> new net.minecraft.world.level.block.SaplingBlock(STARLIGHT_AETHER_BIRCH_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> STARLIGHT_AETHER_BIRCH_STAIRS = BLOCKS.register("starlight_aether_birch_stairs", name -> new StairBlock(ModBlocks.STARLIGHT_AETHER_BIRCH_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STARLIGHT_AETHER_BIRCH_SLAB = BLOCKS.register("starlight_aether_birch_slab", name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STARLIGHT_AETHER_BIRCH_VERTICAL_SLAB = BLOCKS.register("starlight_aether_birch_vertical_slab", name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STARLIGHT_AETHER_BIRCH_FENCE = BLOCKS.register("starlight_aether_birch_fence", name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STARLIGHT_AETHER_BIRCH_FENCE_GATE = BLOCKS.register("starlight_aether_birch_fence_gate", name -> new FenceGateBlock(WoodType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STARLIGHT_AETHER_BIRCH_BUTTON = BLOCKS.register("starlight_aether_birch_button", name -> new ButtonBlock(BlockSetType.OAK, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STARLIGHT_AETHER_BIRCH_PRESSURE_PLATE = BLOCKS.register("starlight_aether_birch_pressure_plate", name -> new PressurePlateBlock(BlockSetType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLOOD_ROOT_IRON_OAK_LOG = BLOCKS.register("blood_root_iron_oak_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_BLOOD_ROOT_IRON_OAK_LOG = BLOCKS.register("stripped_blood_root_iron_oak_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLOOD_ROOT_IRON_OAK_WOOD = BLOCKS.register("blood_root_iron_oak_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_BLOOD_ROOT_IRON_OAK_WOOD = BLOCKS.register("stripped_blood_root_iron_oak_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLOOD_ROOT_IRON_OAK_PLANKS = BLOCKS.register("blood_root_iron_oak_planks", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final net.minecraft.world.level.block.grower.TreeGrower BLOOD_ROOT_IRON_OAK_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_blood_root_iron_oak",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("entropica", "great_blood_root_iron_oak_tree"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("entropica", "blood_root_iron_oak_tree"))),
                    java.util.Optional.empty());
    public static final RegistrySupplier<Block> BLOOD_ROOT_IRON_OAK_LEAVES = BLOCKS.register("blood_root_iron_oak_leaves", name -> new ddraig.net.entropica.block.trees.EchoFruitingLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> BLOOD_ROOT_IRON_OAK_SAPLING = BLOCKS.register("blood_root_iron_oak_sapling", name -> new net.minecraft.world.level.block.SaplingBlock(BLOOD_ROOT_IRON_OAK_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> BLOOD_ROOT_IRON_OAK_STAIRS = BLOCKS.register("blood_root_iron_oak_stairs", name -> new StairBlock(ModBlocks.BLOOD_ROOT_IRON_OAK_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLOOD_ROOT_IRON_OAK_SLAB = BLOCKS.register("blood_root_iron_oak_slab", name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLOOD_ROOT_IRON_OAK_VERTICAL_SLAB = BLOCKS.register("blood_root_iron_oak_vertical_slab", name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLOOD_ROOT_IRON_OAK_FENCE = BLOCKS.register("blood_root_iron_oak_fence", name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLOOD_ROOT_IRON_OAK_FENCE_GATE = BLOCKS.register("blood_root_iron_oak_fence_gate", name -> new FenceGateBlock(WoodType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLOOD_ROOT_IRON_OAK_BUTTON = BLOCKS.register("blood_root_iron_oak_button", name -> new ButtonBlock(BlockSetType.OAK, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLOOD_ROOT_IRON_OAK_PRESSURE_PLATE = BLOCKS.register("blood_root_iron_oak_pressure_plate", name -> new PressurePlateBlock(BlockSetType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    // --- Materia-Echo Tree Suite (15 Blocks) ---
    public static final RegistrySupplier<Block> MATERIA_ECHO_LOG = BLOCKS.register("materia_echo_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_MATERIA_ECHO_LOG = BLOCKS.register("stripped_materia_echo_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> MATERIA_ECHO_WOOD = BLOCKS.register("materia_echo_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_MATERIA_ECHO_WOOD = BLOCKS.register("stripped_materia_echo_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> MATERIA_ECHO_PLANKS = BLOCKS.register("materia_echo_planks", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> MATERIA_ECHO_LEAVES = BLOCKS.register("materia_echo_leaves", name -> new ddraig.net.entropica.block.MateriaEchoLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).destroyTime(0.2f).sound(SoundType.GRASS).randomTicks().noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));

    public static final net.minecraft.world.level.block.grower.TreeGrower MATERIA_ECHO_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_materia_echo",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("entropica", "great_materia_echo_tree"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("entropica", "materia_echo_tree"))),
                    java.util.Optional.empty());
    public static final RegistrySupplier<Block> MATERIA_ECHO_SAPLING = BLOCKS.register("materia_echo_sapling", name -> new net.minecraft.world.level.block.SaplingBlock(MATERIA_ECHO_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> MATERIA_ECHO_STAIRS = BLOCKS.register("materia_echo_stairs", name -> new StairBlock(ModBlocks.MATERIA_ECHO_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> MATERIA_ECHO_SLAB = BLOCKS.register("materia_echo_slab", name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> MATERIA_ECHO_VERTICAL_SLAB = BLOCKS.register("materia_echo_vertical_slab", name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> MATERIA_ECHO_FENCE = BLOCKS.register("materia_echo_fence", name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> MATERIA_ECHO_FENCE_GATE = BLOCKS.register("materia_echo_fence_gate", name -> new FenceGateBlock(WoodType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> MATERIA_ECHO_BUTTON = BLOCKS.register("materia_echo_button", name -> new ButtonBlock(BlockSetType.OAK, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> MATERIA_ECHO_PRESSURE_PLATE = BLOCKS.register("materia_echo_pressure_plate", name -> new PressurePlateBlock(BlockSetType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).noCollision().destroyTime(0.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> MATERIA_ECHO_FRUIT = BLOCKS.register("materia_echo_fruit", name -> new ddraig.net.entropica.block.MateriaEchoFruitBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).destroyTime(0.2f).sound(SoundType.SWEET_BERRY_BUSH).randomTicks().noOcclusion()));


    public static final RegistrySupplier<Block> PYRE_ASH_CEDAR_CHEST = BLOCKS.register("pyre_ash_cedar_chest", loc ->
            new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of()
                            .setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "pyre_ash_cedar_chest")))
                            .mapColor(MapColor.WOOD)
                            .destroyTime(2.5f)
                            .sound(SoundType.WOOD),
                    "pyre_ash_cedar"));

    public static final RegistrySupplier<Block> ABYSSAL_SPORE_CYPRESS_CHEST = BLOCKS.register("abyssal_spore_cypress_chest", loc ->
            new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of()
                            .setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "abyssal_spore_cypress_chest")))
                            .mapColor(MapColor.WOOD)
                            .destroyTime(2.5f)
                            .sound(SoundType.WOOD),
                    "abyssal_spore_cypress"));

    public static final RegistrySupplier<Block> STARLIGHT_AETHER_BIRCH_CHEST = BLOCKS.register("starlight_aether_birch_chest", loc ->
            new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of()
                            .setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "starlight_aether_birch_chest")))
                            .mapColor(MapColor.WOOD)
                            .destroyTime(2.5f)
                            .sound(SoundType.WOOD),
                    "starlight_aether_birch"));

    public static final RegistrySupplier<Block> BLOOD_ROOT_IRON_OAK_CHEST = BLOCKS.register("blood_root_iron_oak_chest", loc ->
            new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of()
                            .setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "blood_root_iron_oak_chest")))
                            .mapColor(MapColor.WOOD)
                            .destroyTime(2.5f)
                            .sound(SoundType.WOOD),
                    "blood_root_iron_oak"));

    public static final RegistrySupplier<Block> ASTRAL_VEIL_WILLOW_CHEST = BLOCKS.register("astral_veil_willow_chest", loc ->
            new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of()
                            .setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "astral_veil_willow_chest")))
                            .mapColor(MapColor.WOOD)
                            .destroyTime(2.5f)
                            .sound(SoundType.WOOD),
                    "astral_veil_willow"));

    public static final RegistrySupplier<Block> VOID_BLIGHT_MANGROVE_CHEST = BLOCKS.register("void_blight_mangrove_chest", loc ->
            new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of()
                            .setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "void_blight_mangrove_chest")))
                            .mapColor(MapColor.WOOD)
                            .destroyTime(2.5f)
                            .sound(SoundType.WOOD),
                    "void_blight_mangrove"));

    public static final RegistrySupplier<Block> AMBER_CHEST = BLOCKS.register("amber_chest", loc ->
            new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of()
                            .setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "amber_chest")))
                            .mapColor(MapColor.WOOD)
                            .destroyTime(2.5f)
                            .sound(SoundType.WOOD),
                    "amber"));

    public static final RegistrySupplier<Block> RUBBER_CHEST = BLOCKS.register("rubber_chest", loc ->
            new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of()
                            .setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "rubber_chest")))
                            .mapColor(MapColor.WOOD)
                            .destroyTime(2.5f)
                            .sound(SoundType.WOOD),
                    "rubber"));

    public static final RegistrySupplier<Block> SILVER_PINE_CHEST = BLOCKS.register("silver_pine_chest", loc ->
            new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of()
                            .setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "silver_pine_chest")))
                            .mapColor(MapColor.WOOD)
                            .destroyTime(2.5f)
                            .sound(SoundType.WOOD),
                    "silver_pine"));

    public static final RegistrySupplier<Block> MATERIA_ECHO_CHEST = BLOCKS.register("materia_echo_chest", loc ->
            new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of()
                            .setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "materia_echo_chest")))
                            .mapColor(MapColor.WOOD)
                            .destroyTime(2.5f)
                            .sound(SoundType.WOOD),
                    "materia_echo"));

    // --- WOODEN BARRELS ---
    public static final RegistrySupplier<Block> PYRE_ASH_CEDAR_BARREL = BLOCKS.register("pyre_ash_cedar_barrel", name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ABYSSAL_SPORE_CYPRESS_BARREL = BLOCKS.register("abyssal_spore_cypress_barrel", name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STARLIGHT_AETHER_BIRCH_BARREL = BLOCKS.register("starlight_aether_birch_barrel", name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLOOD_ROOT_IRON_OAK_BARREL = BLOCKS.register("blood_root_iron_oak_barrel", name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_VEIL_WILLOW_BARREL = BLOCKS.register("astral_veil_willow_barrel", name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> VOID_BLIGHT_MANGROVE_BARREL = BLOCKS.register("void_blight_mangrove_barrel", name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_BARREL = BLOCKS.register("amber_barrel", name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> RUBBER_BARREL = BLOCKS.register("rubber_barrel", name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SILVER_PINE_BARREL = BLOCKS.register("silver_pine_barrel", name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> MATERIA_ECHO_BARREL = BLOCKS.register("materia_echo_barrel", name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.5f).sound(SoundType.WOOD)));


    // ==========================================
    // ASTRAL MATERIA & CELESTIAL SUITE
    // ==========================================
    // Architectural & Decorative
    public static final RegistrySupplier<Block> ASTRAL_MARBLE = BLOCKS.register("astral_marble", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SNOW).destroyTime(2.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistrySupplier<Block> ASTRAL_MARBLE_BRICKS = BLOCKS.register("astral_marble_bricks", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SNOW).destroyTime(2.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistrySupplier<SlabBlock> ASTRAL_MARBLE_SLAB = BLOCKS.register("astral_marble_slab", name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SNOW).destroyTime(2.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistrySupplier<StairBlock> ASTRAL_MARBLE_STAIRS = BLOCKS.register("astral_marble_stairs", name -> new StairBlock(ASTRAL_MARBLE.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SNOW).destroyTime(2.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistrySupplier<WallBlock> ASTRAL_MARBLE_WALL = BLOCKS.register("astral_marble_wall", name -> new WallBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SNOW).destroyTime(2.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistrySupplier<Block> SOOTY_MARBLE = BLOCKS.register("sooty_marble", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).destroyTime(2.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistrySupplier<Block> RUNED_ASTRAL_MARBLE = BLOCKS.register("runed_astral_marble", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SNOW).destroyTime(2.0f).lightLevel(state -> 5).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistrySupplier<Block> ENGRAVED_ASTRAL_SLATE = BLOCKS.register("engraved_astral_slate", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_GRAY).destroyTime(2.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistrySupplier<Block> CHISELED_ASTRAL_MARBLE = BLOCKS.register("chiseled_astral_marble", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SNOW).destroyTime(2.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistrySupplier<RotatedPillarBlock> STARLIGHT_PILLAR = BLOCKS.register("starlight_pillar", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SNOW).destroyTime(2.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistrySupplier<AstralMirrorBlock> ASTRAL_MIRROR_BLOCK = BLOCKS.register("astral_mirror_block", name -> new AstralMirrorBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).destroyTime(2.0f).requiresCorrectToolForDrops().sound(SoundType.GLASS)));

    // Extraterrestrial Host Stone & Crystals
    public static final RegistrySupplier<Block> ASTRAL_IMPACTITE = BLOCKS.register("astral_impactite", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).destroyTime(2.5f).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistrySupplier<Block> SMALL_ASTRAL_CRYSTAL_BUD = BLOCKS.register("small_astral_crystal_bud", name -> new ddraig.net.entropica.block.AstralCrystalClusterBlock(1, 6, 3, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).forceSolidOn().noOcclusion().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 1).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> MEDIUM_ASTRAL_CRYSTAL_BUD = BLOCKS.register("medium_astral_crystal_bud", name -> new ddraig.net.entropica.block.AstralCrystalClusterBlock(2, 8, 2, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).forceSolidOn().noOcclusion().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 2).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> LARGE_ASTRAL_CRYSTAL_BUD = BLOCKS.register("large_astral_crystal_bud", name -> new ddraig.net.entropica.block.AstralCrystalClusterBlock(3, 10, 1, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).forceSolidOn().noOcclusion().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 4).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> ASTRAL_CRYSTAL_CLUSTER = BLOCKS.register("astral_crystal_cluster", name -> new ddraig.net.entropica.block.AstralCrystalClusterBlock(4, 12, 1, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).forceSolidOn().noOcclusion().destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 5).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> BUDDING_ASTRAL_IMPACTITE = BLOCKS.register("budding_astral_impactite", name -> new BuddingCrystalBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).randomTicks().destroyTime(2.0f).explosionResistance(2.0f).sound(SoundType.AMETHYST).requiresCorrectToolForDrops(), () -> SMALL_ASTRAL_CRYSTAL_BUD.get(), () -> MEDIUM_ASTRAL_CRYSTAL_BUD.get(), () -> LARGE_ASTRAL_CRYSTAL_BUD.get(), () -> ASTRAL_CRYSTAL_CLUSTER.get()));
    public static final RegistrySupplier<Block> ASTRAL_CRYSTAL_BLOCK = BLOCKS.register("astral_crystal_block", name -> new AmethystBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(1.5f).explosionResistance(1.5f).sound(SoundType.AMETHYST).requiresCorrectToolForDrops()));

    // Workstations, Altars & Devices
    public static final RegistrySupplier<Block> ASTRAL_ALTAR_CORE = BLOCKS.register("astral_altar_core", name -> new ddraig.net.entropica.block.AstralAltarCoreBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SNOW).destroyTime(3.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistrySupplier<Block> RESONANCE_PYLON = BLOCKS.register("resonance_pylon", name -> new ddraig.net.entropica.block.ResonancePylonBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SNOW).destroyTime(2.5f).requiresCorrectToolForDrops().sound(SoundType.STONE).noOcclusion()));
    public static final RegistrySupplier<Block> ASTRAL_PEDESTAL = BLOCKS.register("astral_pedestal", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SNOW).destroyTime(2.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistrySupplier<Block> FOCAL_LENS_MOUNT = BLOCKS.register("focal_lens_mount", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(2.0f).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final RegistrySupplier<Block> ASTRAL_INFUSION_PEDESTAL = BLOCKS.register("astral_infusion_pedestal", name -> new ddraig.net.entropica.block.AstralInfusionPedestalBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SNOW).destroyTime(2.5f).requiresCorrectToolForDrops().sound(SoundType.STONE).noOcclusion()));
    public static final RegistrySupplier<Block> ASTRAL_COLLECTOR = BLOCKS.register("astral_collector", name -> new ddraig.net.entropica.block.AstralCollectorBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final RegistrySupplier<Block> CELESTIAL_BEACON_CONTROLLER = BLOCKS.register("celestial_beacon_controller", name -> new ddraig.net.entropica.block.CelestialBeaconControllerBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(4.0f).requiresCorrectToolForDrops().sound(SoundType.STONE).noOcclusion()));
    public static final RegistrySupplier<Block> DORMANT_CRYSTAL_RELIC = BLOCKS.register("dormant_crystal_relic", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_GRAY).destroyTime(3.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistrySupplier<Block> STATIONARY_BRASS_TELESCOPE = BLOCKS.register("stationary_brass_telescope", name -> new ddraig.net.entropica.block.StationaryBrassTelescopeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final RegistrySupplier<Block> CELESTIAL_ARMILLARY_CONTROLLER = BLOCKS.register("celestial_armillary_controller", name -> new ddraig.net.entropica.block.CelestialArmillaryControllerBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.5f).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final RegistrySupplier<Block> STONE_HOPPER_BASIN = BLOCKS.register("stone_hopper_basin", name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops().sound(SoundType.METAL)));

    // Optical Conduits & Logistics
    public static final RegistrySupplier<Block> REFRACTIVE_ASTRAL_LENS = BLOCKS.register("refractive_astral_lens", name -> new ddraig.net.entropica.block.RefractiveAstralLensBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(1.5f).requiresCorrectToolForDrops().sound(SoundType.GLASS).noOcclusion()));
    public static final RegistrySupplier<Block> SECONDARY_ASTRAL_LENS = BLOCKS.register("secondary_astral_lens", name -> new ddraig.net.entropica.block.SecondaryAstralLensBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(1.5f).requiresCorrectToolForDrops().sound(SoundType.GLASS).noOcclusion()));
    public static final RegistrySupplier<Block> BEAM_SPLITTER_PRISM = BLOCKS.register("beam_splitter_prism", name -> new ddraig.net.entropica.block.BeamSplitterPrismBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(1.5f).requiresCorrectToolForDrops().sound(SoundType.AMETHYST).noOcclusion()));
    public static final RegistrySupplier<Block> PURE_OPTIC_FIBER = BLOCKS.register("pure_optic_fiber", name -> new ddraig.net.entropica.block.PureOpticFiberBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).destroyTime(1.0f).requiresCorrectToolForDrops().sound(SoundType.GLASS).noOcclusion()));
    public static final RegistrySupplier<Block> OPTICAL_TRANSMITTER_PORT = BLOCKS.register("optical_transmitter_port", name -> new ddraig.net.entropica.block.OpticalTransmitterPortBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(2.0f).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final RegistrySupplier<Block> OPTICAL_RECEIVER_PORT = BLOCKS.register("optical_receiver_port", name -> new ddraig.net.entropica.block.OpticalReceiverPortBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(2.0f).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final RegistrySupplier<Block> OPTICAL_BOOSTER_AMPLIFIER = BLOCKS.register("optical_booster_amplifier", name -> new ddraig.net.entropica.block.OpticalBoosterAmplifierBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(2.5f).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final RegistrySupplier<Block> MATERIA_FLUX_DISTRIBUTOR = BLOCKS.register("materia_flux_distributor", name -> new ddraig.net.entropica.block.MateriaFluxDistributorBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(3.0f).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final RegistrySupplier<Block> OPTIC_RECEIVER = BLOCKS.register("optic_receiver", name -> new ddraig.net.entropica.block.OpticReceiverBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(1.5f).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final RegistrySupplier<Block> OPTIC_TRANSMITTER = BLOCKS.register("optic_transmitter", name -> new ddraig.net.entropica.block.OpticTransmitterBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(1.5f).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final RegistrySupplier<Block> CAGED_OPTIC_BULB = BLOCKS.register("caged_optic_bulb", name -> new ddraig.net.entropica.block.CagedOpticBulbBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(1.0f).sound(SoundType.LANTERN).lightLevel(state -> state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT) ? 15 : 0).noOcclusion()));
    public static final RegistrySupplier<Block> IRON_LAMP_POST = BLOCKS.register("iron_lamp_post", name -> new ddraig.net.entropica.block.LampPostBlock(ddraig.net.entropica.block.LampPostBlock.MaterialVariant.IRON, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(2.0f).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final RegistrySupplier<Block> BRASS_LAMP_POST = BLOCKS.register("brass_lamp_post", name -> new ddraig.net.entropica.block.LampPostBlock(ddraig.net.entropica.block.LampPostBlock.MaterialVariant.BRASS, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).destroyTime(2.0f).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final RegistrySupplier<Block> STEEL_LAMP_POST = BLOCKS.register("steel_lamp_post", name -> new ddraig.net.entropica.block.LampPostBlock(ddraig.net.entropica.block.LampPostBlock.MaterialVariant.STEEL, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(2.5f).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final RegistrySupplier<Block> GLASS_LAMP_POST = BLOCKS.register("glass_lamp_post", name -> new ddraig.net.entropica.block.LampPostBlock(ddraig.net.entropica.block.LampPostBlock.MaterialVariant.GLASS, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(1.0f).requiresCorrectToolForDrops().sound(SoundType.GLASS).noOcclusion()));

    public static final RegistrySupplier<Block> RESONANCE_STARLIGHT_FOUNTAIN = BLOCKS.register("resonance_starlight_fountain", name -> new ddraig.net.entropica.block.ResonanceStarlightFountainBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).destroyTime(2.5f).requiresCorrectToolForDrops().sound(SoundType.STONE).lightLevel(state -> state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT) ? 14 : 0).noOcclusion()));
    public static final RegistrySupplier<Block> LUMINOUS_TRELLIS_ARBOR = BLOCKS.register("luminous_trellis_arbor", name -> new ddraig.net.entropica.block.LuminousTrellisArborBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.METAL).destroyTime(2.0f).requiresCorrectToolForDrops().sound(SoundType.METAL).lightLevel(state -> state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT) ? 14 : 0).noOcclusion()));
    public static final RegistrySupplier<Block> ATTUNED_DISPLAY_VITRINE = BLOCKS.register("attuned_display_vitrine", name -> new ddraig.net.entropica.block.AttunedDisplayVitrineBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).destroyTime(1.5f).requiresCorrectToolForDrops().sound(SoundType.GLASS).lightLevel(state -> state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT) ? 14 : 0).noOcclusion()));
    public static final RegistrySupplier<Block> CELESTIAL_GRANDFATHER_CLOCK = BLOCKS.register("celestial_grandfather_clock", name -> new ddraig.net.entropica.block.CelestialGrandfatherClockBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.5f).sound(SoundType.WOOD).lightLevel(state -> state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT) ? 14 : 0).noOcclusion()));
    public static final RegistrySupplier<Block> ILLUMINATED_BALUSTRADE = BLOCKS.register("illuminated_balustrade", name -> new ddraig.net.entropica.block.IlluminatedBalustradeBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.STONE).destroyTime(1.5f).requiresCorrectToolForDrops().sound(SoundType.STONE).lightLevel(state -> state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT) ? 14 : 0).noOcclusion()));
    public static final RegistrySupplier<Block> STARLIGHT_CARPET = BLOCKS.register("starlight_carpet", name -> new ddraig.net.entropica.block.StarlightCarpetBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).destroyTime(0.1f).sound(SoundType.WOOL).friction(0.985f).speedFactor(1.35f).lightLevel(state -> 8).noOcclusion()));
    public static final RegistrySupplier<Block> GLOWPEG = BLOCKS.register("glowpeg", name -> new ddraig.net.entropica.block.GlowpegBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).destroyTime(0.3f).sound(SoundType.GLASS).lightLevel(state -> 15).noOcclusion()));
    public static final RegistrySupplier<Block> SOUL_GLOWPEG = BLOCKS.register("soul_glowpeg", name -> new ddraig.net.entropica.block.GlowpegBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).destroyTime(0.3f).sound(SoundType.GLASS).lightLevel(state -> 10).noOcclusion(), true));

    // ==========================================
    // SPELLCRAFTING WORKSTATIONS & AUTOCAST PEDESTALS
    // ==========================================
    public static final RegistrySupplier<Block> ARCANE_SCRIBING_TABLE = BLOCKS.register("arcane_scribing_table",
            name -> new ddraig.net.entropica.block.ArcaneScribingTableBlock(
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name))
                            .mapColor(MapColor.WOOD).destroyTime(2.5f).sound(SoundType.WOOD).lightLevel(s -> 4).noOcclusion()));

    public static final RegistrySupplier<Block> RUNIC_ANVIL = BLOCKS.register("runic_anvil",
            name -> new ddraig.net.entropica.block.RunicAnvilBlock(
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name))
                            .mapColor(MapColor.METAL).destroyTime(4.0f).explosionResistance(1200.0f)
                            .requiresCorrectToolForDrops().sound(SoundType.ANVIL).lightLevel(s -> 3).noOcclusion()));

    public static final RegistrySupplier<Block> AUTOCAST_PEDESTAL_STONE = BLOCKS.register("autocast_pedestal_stone",
            name -> new ddraig.net.entropica.block.AutocastPedestalBlock(
                    ddraig.net.entropica.block.AutocastPedestalBlock.PedestalVariant.STONE,
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name))
                            .mapColor(MapColor.STONE).destroyTime(2.5f).requiresCorrectToolForDrops()
                            .sound(SoundType.STONE).lightLevel(s -> 5).noOcclusion()));

    public static final RegistrySupplier<Block> AUTOCAST_PEDESTAL_MARBLE = BLOCKS.register("autocast_pedestal_marble",
            name -> new ddraig.net.entropica.block.AutocastPedestalBlock(
                    ddraig.net.entropica.block.AutocastPedestalBlock.PedestalVariant.MARBLE,
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name))
                            .mapColor(MapColor.SNOW).destroyTime(2.5f).requiresCorrectToolForDrops()
                            .sound(SoundType.STONE).lightLevel(s -> 5).noOcclusion()));

    public static final RegistrySupplier<Block> AUTOCAST_PEDESTAL_QUARTZ = BLOCKS.register("autocast_pedestal_quartz",
            name -> new ddraig.net.entropica.block.AutocastPedestalBlock(
                    ddraig.net.entropica.block.AutocastPedestalBlock.PedestalVariant.QUARTZ,
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name))
                            .mapColor(MapColor.QUARTZ).destroyTime(2.5f).requiresCorrectToolForDrops()
                            .sound(SoundType.STONE).lightLevel(s -> 5).noOcclusion()));

    // ==========================================
    // BIOME 1: 2.1 BLUE-GLACIER SHELF & RUNIC SPIRE
    // ==========================================
    public static final RegistrySupplier<Block> AEGIS_CRYSTAL_BLOCK = BLOCKS.register("aegis_crystal_block",
            name -> new ddraig.net.entropica.block.biome1.AegisCrystalBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DIAMOND)
                    .randomTicks()
                    .destroyTime(3.0f)
                    .explosionResistance(12.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)
                    .lightLevel(s -> 6)));

    public static final RegistrySupplier<Block> AEGIS_CRYSTAL_BUD = BLOCKS.register("aegis_crystal_bud",
            name -> new ddraig.net.entropica.block.biome1.AegisCrystalBudBlock(7.0F, 3.0F, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DIAMOND)
                    .forceSolidOn()
                    .noOcclusion()
                    .randomTicks()
                    .destroyTime(1.5f)
                    .explosionResistance(4.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST_CLUSTER)
                    .lightLevel(s -> 3)));

    public static final RegistrySupplier<Block> AEGIS_CRYSTAL_CLUSTER = BLOCKS.register("aegis_crystal_cluster",
            name -> new AmethystClusterBlock(12.0F, 1.5F, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DIAMOND)
                    .forceSolidOn()
                    .noOcclusion()
                    .destroyTime(1.5f)
                    .explosionResistance(6.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST_CLUSTER)
                    .lightLevel(s -> 5)));

    public static final RegistrySupplier<Block> RUNIC_BLUE_ICE = BLOCKS.register("runic_blue_ice",
            name -> new net.minecraft.world.level.block.TransparentBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.ICE)
                    .friction(0.989f)
                    .destroyTime(2.8f)
                    .sound(SoundType.GLASS)
                    .lightLevel(s -> 5)
                    .noOcclusion()));

    public static final RegistrySupplier<RotatedPillarBlock> RUNED_BASALT_PILLAR = BLOCKS.register("runed_basalt_pillar",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_BLACK)
                    .destroyTime(2.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.BASALT)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome1.GlacialHeartRootBlock> GLACIAL_HEART_ROOT = BLOCKS.register("glacial_heart_root",
            name -> new ddraig.net.entropica.block.biome1.GlacialHeartRootBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .randomTicks()
                    .noCollision()
                    .instabreak()
                    .sound(SoundType.HANGING_ROOTS)
                    .noOcclusion()
                    .lightLevel(s -> 0)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome1.ShieldingBrambleBlock> SHIELDING_BRAMBLE = BLOCKS.register("shielding_bramble",
            name -> new ddraig.net.entropica.block.biome1.ShieldingBrambleBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.METAL)
                    .destroyTime(2.0f)
                    .explosionResistance(24.0f)
                    .noCollision()
                    .noOcclusion()
                    .sound(SoundType.VINE)
                    .lightLevel(s -> 1)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome1.ThornedWireBlock> THORNED_WIRE = BLOCKS.register("thorned_wire",
            name -> new ddraig.net.entropica.block.biome1.ThornedWireBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.METAL)
                    .destroyTime(1.5f)
                    .explosionResistance(18.0f)
                    .noCollision()
                    .noOcclusion()
                    .sound(SoundType.CHAIN)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome1.GlacialBarricadeBlock> GLACIAL_BARRICADE = BLOCKS.register("glacial_barricade",
            name -> new ddraig.net.entropica.block.biome1.GlacialBarricadeBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.ICE)
                    .destroyTime(2.5f)
                    .explosionResistance(15.0f)
                    .sound(SoundType.GLASS)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome1.ConductiveAegisPlatingBlock> CONDUCTIVE_AEGIS_PLATING = BLOCKS.register("conductive_aegis_plating",
            name -> new ddraig.net.entropica.block.biome1.ConductiveAegisPlatingBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .destroyTime(3.0f)
                    .explosionResistance(12.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.COPPER)
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome1.ConductiveAegisPlatingBlock.POWERED) ? 9 : 0)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome1.GlacialIceMakerBlock> GLACIAL_ICE_MAKER = BLOCKS.register("glacial_ice_maker",
            name -> new ddraig.net.entropica.block.biome1.GlacialIceMakerBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.ICE)
                    .randomTicks()
                    .destroyTime(3.0f)
                    .explosionResistance(10.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)
                    .lightLevel(s -> 3)));

    public static final RegistrySupplier<Block> AUTOCAST_PEDESTAL_ASTRAL_SLATE = BLOCKS.register("autocast_pedestal_astral_slate",
            name -> new ddraig.net.entropica.block.AutocastPedestalBlock(
                    ddraig.net.entropica.block.AutocastPedestalBlock.PedestalVariant.ASTRAL_SLATE,
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name))
                            .mapColor(MapColor.COLOR_GRAY).destroyTime(2.5f).requiresCorrectToolForDrops()
                            .sound(SoundType.STONE).lightLevel(s -> 5).noOcclusion()));

    // ==========================================
    // BIOME 2: 2.2 AURORAL SKERRIES & AURORAL WELLSPRING
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome2.GlimmerIceBlock> GLIMMER_ICE = BLOCKS.register("glimmer_ice",
            name -> new ddraig.net.entropica.block.biome2.GlimmerIceBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.ICE)
                    .friction(0.98f)
                    .destroyTime(0.5f)
                    .sound(SoundType.GLASS)
                    .lightLevel(s -> 10)
                    .noOcclusion()));

    public static final RegistrySupplier<net.minecraft.world.level.block.ColoredFallingBlock> COARSE_GRAVEL = BLOCKS.register("coarse_gravel",
            name -> new net.minecraft.world.level.block.ColoredFallingBlock(
                    new net.minecraft.util.ColorRGBA(0x23262B),
                    BlockBehaviour.Properties.of()
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .mapColor(MapColor.COLOR_BLACK)
                            .destroyTime(0.6f)
                            .sound(SoundType.GRAVEL)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome2.AuroralFeatherMossBlock> AURORAL_FEATHER_MOSS = BLOCKS.register("auroral_feather_moss",
            name -> new ddraig.net.entropica.block.biome2.AuroralFeatherMossBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.EMERALD)
                    .destroyTime(0.1f)
                    .sound(SoundType.MOSS_CARPET)
                    .lightLevel(s -> 9)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome2.MistVeilFernBlock> MIST_VEIL_FERN = BLOCKS.register("mist_veil_fern",
            name -> new ddraig.net.entropica.block.biome2.MistVeilFernBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.PLANT)
                    .noCollision()
                    .instabreak()
                    .noOcclusion()
                    .sound(SoundType.GRASS)
                    .lightLevel(s -> 4)));

    public static final RegistrySupplier<Block> POTTED_MIST_VEIL_FERN = BLOCKS.register("potted_mist_veil_fern",
            name -> new FlowerPotBlock(ModBlocks.MIST_VEIL_FERN.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 4)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome2.AuroralLanternBlock> AURORAL_LANTERN = BLOCKS.register("auroral_lantern",
            name -> new ddraig.net.entropica.block.biome2.AuroralLanternBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.METAL)
                    .lightLevel(s -> 15)
                    .destroyTime(2.5f)
                    .sound(SoundType.LANTERN)
                    .randomTicks()
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome2.ThermalHeatLampBlock> THERMAL_HEAT_LAMP = BLOCKS.register("thermal_heat_lamp",
            name -> new ddraig.net.entropica.block.biome2.ThermalHeatLampBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_ORANGE)
                    .lightLevel(s -> 14)
                    .destroyTime(2.5f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.COPPER)
                    .randomTicks()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome2.GlowGelPathingBlock> GLOW_GEL_PATHING = BLOCKS.register("glow_gel_pathing",
            name -> new ddraig.net.entropica.block.biome2.GlowGelPathingBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome2.GlowGelPathingBlock.LIT) ? 13 : 6)
                    .destroyTime(0.8f)
                    .sound(SoundType.SLIME_BLOCK)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome2.StaticRedstoneCouplerBlock> STATIC_REDSTONE_COUPLER = BLOCKS.register("static_redstone_coupler",
            name -> new ddraig.net.entropica.block.biome2.StaticRedstoneCouplerBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_ORANGE)
                    .destroyTime(1.5f)
                    .sound(SoundType.COPPER)
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome2.StaticRedstoneCouplerBlock.POWERED) ? 10 : 2)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome2.AuroralLensBlock> AURORAL_LENS_BLOCK = BLOCKS.register("auroral_lens_block",
            name -> new ddraig.net.entropica.block.biome2.AuroralLensBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DIAMOND)
                    .lightLevel(s -> 12)
                    .destroyTime(3.0f)
                    .explosionResistance(12.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome2.AuroralMoteLightBlock> AURORAL_MOTE_LIGHT = BLOCKS.register("auroral_mote_light",
            name -> new ddraig.net.entropica.block.biome2.AuroralMoteLightBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .lightLevel(s -> 14)
                    .noCollision()
                    .replaceable()
                    .noOcclusion()
                    .instabreak()
                    .sound(SoundType.AMETHYST)));

    // ==========================================
    // BIOME 3: 2.3 FROST-BITE FLOES
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome3.RottenIceBlock> ROTTEN_ICE = BLOCKS.register("rotten_ice",
            name -> new ddraig.net.entropica.block.biome3.RottenIceBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .friction(0.98f)
                    .destroyTime(0.35f)
                    .sound(SoundType.GLASS)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome3.BlightedPackedIceBlock> BLIGHTED_PACKED_ICE = BLOCKS.register("blighted_packed_ice",
            name -> new ddraig.net.entropica.block.biome3.BlightedPackedIceBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .friction(0.98f)
                    .destroyTime(0.6f)
                    .sound(SoundType.GLASS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome3.NecroticSlimePatchBlock> NECROTIC_SLIME_PATCH = BLOCKS.register("necrotic_slime_patch",
            name -> new ddraig.net.entropica.block.biome3.NecroticSlimePatchBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .noCollision()
                    .noOcclusion()
                    .destroyTime(0.2f)
                    .sound(SoundType.SLIME_BLOCK)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome3.NecroticSlimeBlock> NECROTIC_SLIME_BLOCK = BLOCKS.register("necrotic_slime_block",
            name -> new ddraig.net.entropica.block.biome3.NecroticSlimeBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .friction(0.8f)
                    .destroyTime(0.5f)
                    .sound(SoundType.SLIME_BLOCK)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome3.FrozenSpruceBranchBlock> FROZEN_SPRUCE_BRANCH = BLOCKS.register("frozen_spruce_branch",
            name -> new ddraig.net.entropica.block.biome3.FrozenSpruceBranchBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.WOOD)
                    .destroyTime(1.2f)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> CURED_FROST_HIDE_BLOCK = BLOCKS.register("cured_frost_hide_block",
            name -> new Block(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .destroyTime(1.2f)
                    .sound(SoundType.WOOL)));

    // ==========================================
    // BIOME 4: 2.4 CRYSTALLINE PACK-ICE & AEGIS SHIELDING MONOLITH
    // ==========================================
    public static final RegistrySupplier<Block> AEGIS_QUARTZ_BLOCK = BLOCKS.register("aegis_quartz_block",
            name -> new Block(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.QUARTZ)
                    .destroyTime(1.5f)
                    .explosionResistance(8.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)
                    .lightLevel(s -> 6)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome4.AegisQuartzClusterBlock> AEGIS_QUARTZ_CLUSTER = BLOCKS.register("aegis_quartz_cluster",
            name -> new ddraig.net.entropica.block.biome4.AegisQuartzClusterBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.QUARTZ)
                    .forceSolidOn()
                    .noOcclusion()
                    .destroyTime(1.5f)
                    .explosionResistance(6.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)
                    .lightLevel(s -> 7)));

    public static final RegistrySupplier<net.minecraft.world.level.block.DropExperienceBlock> BISMUTH_ORE = BLOCKS.register("bismuth_ore",
            name -> new net.minecraft.world.level.block.DropExperienceBlock(
                    net.minecraft.util.valueproviders.UniformInt.of(2, 5),
                    BlockBehaviour.Properties.of()
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .mapColor(MapColor.STONE)
                            .destroyTime(3.0f)
                            .explosionResistance(6.0f)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)));

    public static final RegistrySupplier<Block> BISMUTH_BLOCK = BLOCKS.register("bismuth_block",
            name -> new Block(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_MAGENTA)
                    .destroyTime(4.0f)
                    .explosionResistance(12.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));

    public static final RegistrySupplier<Block> AEGIS_PLATED_STONE = BLOCKS.register("aegis_plated_stone",
            name -> new Block(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_BLACK)
                    .destroyTime(100.0f)
                    .explosionResistance(2400.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.NETHERITE_BLOCK)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome4.BismuthKeyPedestalBlock> BISMUTH_KEY_PEDESTAL = BLOCKS.register("bismuth_key_pedestal",
            name -> new ddraig.net.entropica.block.biome4.BismuthKeyPedestalBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.STONE)
                    .noOcclusion()
                    .destroyTime(3.5f)
                    .explosionResistance(600.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome4.BismuthKeyPedestalBlock.UNLOCKED) ? 11 : 3)));

    // ==========================================
    // BIOME 5: 2.5 SILENT FJORD
    // ==========================================
    public static final RegistrySupplier<RotatedPillarBlock> BASALT_COLUMN = BLOCKS.register("basalt_column",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_BLACK)
                    .destroyTime(1.25f)
                    .explosionResistance(4.2f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.BASALT)));

    public static final RegistrySupplier<Block> CHISELED_ECLIPSE_BASALT = BLOCKS.register("chiseled_eclipse_basalt",
            name -> new Block(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_BLACK)
                    .destroyTime(1.5f)
                    .explosionResistance(6.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.BASALT)
                    .lightLevel(s -> 3)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome5.BlueFrozenMossBlock> BLUE_FROZEN_MOSS = BLOCKS.register("blue_frozen_moss",
            name -> new ddraig.net.entropica.block.biome5.BlueFrozenMossBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.ICE)
                    .destroyTime(0.2f)
                    .sound(SoundType.MOSS)
                    .lightLevel(s -> 2)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome5.BlueFrozenMossCarpetBlock> BLUE_FROZEN_MOSS_CARPET = BLOCKS.register("blue_frozen_moss_carpet",
            name -> new ddraig.net.entropica.block.biome5.BlueFrozenMossCarpetBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.ICE)
                    .destroyTime(0.1f)
                    .noOcclusion()
                    .sound(SoundType.MOSS_CARPET)
                    .lightLevel(s -> 2)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome5.ShadowedEclipseMossBlock> SHADOWED_ECLIPSE_MOSS = BLOCKS.register("shadowed_eclipse_moss",
            name -> new ddraig.net.entropica.block.biome5.ShadowedEclipseMossBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .randomTicks()
                    .destroyTime(0.15f)
                    .noOcclusion()
                    .sound(SoundType.MOSS_CARPET)));

    // ==========================================
    // BIOME 6: 2.6 STEAMING SKERRIES & VAPOROUS GROTTO
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome6.SteamingIceBlock> STEAMING_ICE = BLOCKS.register("steaming_ice",
            name -> new ddraig.net.entropica.block.biome6.SteamingIceBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.ICE)
                    .friction(0.985f)
                    .destroyTime(0.5f)
                    .sound(SoundType.GLASS)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome6.SteamingSpringStoneBlock> STEAMING_SPRING_STONE = BLOCKS.register("steaming_spring_stone",
            name -> new ddraig.net.entropica.block.biome6.SteamingSpringStoneBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_BLACK)
                    .destroyTime(1.5f)
                    .explosionResistance(6.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.BASALT)
                    .lightLevel(s -> 2)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome6.VaporWeaverLichenBlock> VAPOR_WEAVER_LICHEN = BLOCKS.register("vapor_weaver_lichen",
            name -> new ddraig.net.entropica.block.biome6.VaporWeaverLichenBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollision()
                    .noOcclusion()
                    .randomTicks()
                    .destroyTime(0.2f)
                    .sound(SoundType.GLOW_LICHEN)
                    .lightLevel(s -> 2)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome6.SteamVentBlock> STEAM_VENT = BLOCKS.register("steam_vent",
            name -> new ddraig.net.entropica.block.biome6.SteamVentBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_BLACK)
                    .randomTicks()
                    .destroyTime(2.0f)
                    .explosionResistance(8.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.BASALT)
                    .lightLevel(s -> 3)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome6.VaporLiftMatBlock> VAPOR_LIFT_MAT = BLOCKS.register("vapor_lift_mat",
            name -> new ddraig.net.entropica.block.biome6.VaporLiftMatBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .destroyTime(0.8f)
                    .sound(SoundType.WOOL)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome6.VaporCondenserBlock> VAPOR_CONDENSER = BLOCKS.register("vapor_condenser",
            name -> new ddraig.net.entropica.block.biome6.VaporCondenserBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_ORANGE)
                    .randomTicks()
                    .noOcclusion()
                    .destroyTime(2.5f)
                    .explosionResistance(8.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.COPPER)
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome6.VaporCondenserBlock.POWERED) ? 7 : 2)));

    // ==========================================
    // BIOME 7: 2.7 STATIC ICE-PLAINS
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome7.FulguriteIceBlock> FULGURITE_ICE = BLOCKS.register("fulgurite_ice",
            name -> new ddraig.net.entropica.block.biome7.FulguriteIceBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.ICE)
                    .friction(0.98f)
                    .destroyTime(0.6f)
                    .sound(SoundType.GLASS)
                    .lightLevel(s -> 4)
                    .noOcclusion()));

    public static final RegistrySupplier<RotatedPillarBlock> FULGURITE_PINE_LOG = BLOCKS.register("fulgurite_pine_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .destroyTime(2.0f)
                    .sound(SoundType.WOOD)
                    .lightLevel(s -> 2)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome7.FulguritePineLeavesBlock> FULGURITE_PINE_LEAVES = BLOCKS.register("fulgurite_pine_leaves",
            name -> new ddraig.net.entropica.block.biome7.FulguritePineLeavesBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .destroyTime(0.2f)
                    .sound(SoundType.GRASS)
                    .lightLevel(s -> 1)
                    .noOcclusion()
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome7.StaticConductiveMatBlock> STATIC_CONDUCTIVE_MAT = BLOCKS.register("static_conductive_mat",
            name -> new ddraig.net.entropica.block.biome7.StaticConductiveMatBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_ORANGE)
                    .destroyTime(0.8f)
                    .sound(SoundType.COPPER)
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome7.StaticConductiveMatBlock.POWERED) ? 6 : 2)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome7.BiomassCapacitorBlock> BIOMASS_CAPACITOR = BLOCKS.register("biomass_capacitor",
            name -> new ddraig.net.entropica.block.biome7.BiomassCapacitorBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DEEPSLATE)
                    .noOcclusion()
                    .destroyTime(2.5f)
                    .explosionResistance(8.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.COPPER)
                    .lightLevel(s -> (s.getValue(ddraig.net.entropica.block.biome7.BiomassCapacitorBlock.CHARGED)
                            || s.getValue(ddraig.net.entropica.block.biome7.BiomassCapacitorBlock.DISCHARGING)) ? 12 : 3)));

    // ==========================================
    // BIOME 8: 2.8 BARROW-MOUND TUNDRA
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome8.NecroticSoilBlock> NECROTIC_SOIL = BLOCKS.register("necrotic_soil",
            name -> new ddraig.net.entropica.block.biome8.NecroticSoilBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(0.65F)
                    .sound(SoundType.ROOTED_DIRT)
                    .randomTicks()));

    public static final RegistrySupplier<Block> BARROW_STONE_BRICKS = BLOCKS.register("barrow_stone_bricks",
            name -> new Block(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.DEEPSLATE_BRICKS)));

    public static final RegistrySupplier<Block> CRACKED_BARROW_BRICKS = BLOCKS.register("cracked_barrow_bricks",
            name -> new Block(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .strength(1.8F, 5.0F)
                    .sound(SoundType.DEEPSLATE_BRICKS)));

    public static final RegistrySupplier<Block> MOSSY_BARROW_BRICKS = BLOCKS.register("mossy_barrow_bricks",
            name -> new Block(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.DEEPSLATE_BRICKS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome8.GraveMossBlock> GRAVE_MOSS = BLOCKS.register("grave_moss",
            name -> new ddraig.net.entropica.block.biome8.GraveMossBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(0.1F)
                    .sound(SoundType.MOSS_CARPET)
                    .lightLevel(s -> 1)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome8.CryptGraveRootBlock> CRYPT_GRAVE_ROOT = BLOCKS.register("crypt_grave_root",
            name -> new ddraig.net.entropica.block.biome8.CryptGraveRootBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(0.8F)
                    .sound(SoundType.ROOTS)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome8.RimeCapMushroomBlock> RIME_CAP_MUSHROOM = BLOCKS.register("rime_cap_mushroom",
            name -> new ddraig.net.entropica.block.biome8.RimeCapMushroomBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .noCollision()
                    .instabreak()
                    .noOcclusion()
                    .sound(SoundType.FUNGUS)
                    .lightLevel(s -> 6)));

    public static final RegistrySupplier<Block> POTTED_RIME_CAP_MUSHROOM = BLOCKS.register("potted_rime_cap_mushroom",
            name -> new FlowerPotBlock(ModBlocks.RIME_CAP_MUSHROOM.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 6)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome8.RunedBrazierBlock> RUNED_BRAZIER = BLOCKS.register("runed_brazier",
            name -> new ddraig.net.entropica.block.biome8.RunedBrazierBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(2.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.LANTERN)
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome8.RunedBrazierBlock.LIT) ? 14 : 0)
                    .noOcclusion()
                    .randomTicks()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome8.CryptSiphonLanternBlock> CRYPT_SIPHON_LANTERN = BLOCKS.register("crypt_siphon_lantern",
            name -> new ddraig.net.entropica.block.biome8.CryptSiphonLanternBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(3.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.LANTERN)
                    .lightLevel(s -> 13)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome8.BarrowSentinelTotemBlock> BARROW_SENTINEL_TOTEM = BLOCKS.register("barrow_sentinel_totem",
            name -> new ddraig.net.entropica.block.biome8.BarrowSentinelTotemBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(2.5F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE_BRICKS)
                    .lightLevel(s -> 6)
                    .noOcclusion()
                    .randomTicks()));

    // ==========================================
    // BIOME 9: 2.9 NULL-FRINGE BAY
    // ==========================================
    public static final RegistrySupplier<net.minecraft.world.level.block.ColoredFallingBlock> VOID_SAND = BLOCKS.register("void_sand",
            name -> new net.minecraft.world.level.block.ColoredFallingBlock(
                    new net.minecraft.util.ColorRGBA(0x2E1065),
                    BlockBehaviour.Properties.of()
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .mapColor(MapColor.COLOR_PURPLE)
                            .strength(0.5F)
                            .sound(SoundType.SAND)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome9.VoidSandTurfBlock> VOID_SAND_TURF = BLOCKS.register("void_sand_turf",
            name -> new ddraig.net.entropica.block.biome9.VoidSandTurfBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(0.65F)
                    .sound(SoundType.SAND)));

    public static final RegistrySupplier<Block> VOID_STONE = BLOCKS.register("void_stone",
            name -> new Block(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .strength(2.5F, 8.0F)
                    .sound(SoundType.DEEPSLATE)));

    public static final RegistrySupplier<Block> OBSIDIAN_BRICKS = BLOCKS.register("obsidian_bricks",
            name -> new Block(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_BLACK)
                    .requiresCorrectToolForDrops()
                    .strength(25.0F, 600.0F)
                    .sound(SoundType.DEEPSLATE_BRICKS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome9.VoidCrystalBlock> VOID_CRYSTAL_BLOCK = BLOCKS.register("void_crystal_block",
            name -> new ddraig.net.entropica.block.biome9.VoidCrystalBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(1.8F, 6.0F)
                    .sound(SoundType.AMETHYST)
                    .lightLevel(s -> 9)
                    .randomTicks()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome9.VoidCrystalClusterBlock> VOID_CRYSTAL_BUD = BLOCKS.register("void_crystal_bud",
            name -> new ddraig.net.entropica.block.biome9.VoidCrystalClusterBlock(4.0F, 3.0F, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .forceSolidOn()
                    .noOcclusion()
                    .strength(1.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)
                    .lightLevel(s -> 6)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome9.VoidCrystalClusterBlock> VOID_CRYSTAL_CLUSTER = BLOCKS.register("void_crystal_cluster",
            name -> new ddraig.net.entropica.block.biome9.VoidCrystalClusterBlock(7.0F, 3.0F, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .forceSolidOn()
                    .noOcclusion()
                    .strength(1.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)
                    .lightLevel(s -> 12)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome9.NullFringeTussockBlock> NULL_FRINGE_TUSSOCK = BLOCKS.register("null_fringe_tussock",
            name -> new ddraig.net.entropica.block.biome9.NullFringeTussockBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .noCollision()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .lightLevel(s -> 2)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_NULL_FRINGE_TUSSOCK = BLOCKS.register("potted_null_fringe_tussock",
            name -> new FlowerPotBlock(ModBlocks.NULL_FRINGE_TUSSOCK.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 2)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome9.SpatialPhaseAnchorBlock> SPATIAL_PHASE_ANCHOR = BLOCKS.register("spatial_phase_anchor",
            name -> new ddraig.net.entropica.block.biome9.SpatialPhaseAnchorBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.5F, 50.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.LODESTONE)
                    .lightLevel(s -> 11)
                    .noOcclusion()));

    // ==========================================
    // BIOME 10: 2.10 SUN-GLAZED SANCTUARY
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome10.RadiantSnowBlock> RADIANT_SNOW_BLOCK = BLOCKS.register("radiant_snow_block",
            name -> new ddraig.net.entropica.block.biome10.RadiantSnowBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.SNOW)
                    .strength(0.3F)
                    .sound(SoundType.SNOW)
                    .lightLevel(s -> 4)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome10.RadiantGlazeIceBlock> RADIANT_GLAZE_ICE = BLOCKS.register("radiant_glaze_ice",
            name -> new ddraig.net.entropica.block.biome10.RadiantGlazeIceBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.ICE)
                    .friction(0.96F)
                    .strength(0.6F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .lightLevel(s -> 6)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome10.GlazedAmberLeavesBlock> GLAZED_AMBER_LEAVES = BLOCKS.register("glazed_amber_leaves",
            name -> new ddraig.net.entropica.block.biome10.GlazedAmberLeavesBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .strength(0.2F)
                    .randomTicks()
                    .sound(SoundType.GRASS)
                    .noOcclusion()
                    .lightLevel(s -> 3)
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome10.GoldenLichenBlock> GOLDEN_LICHEN = BLOCKS.register("golden_lichen",
            name -> new ddraig.net.entropica.block.biome10.GoldenLichenBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .noCollision()
                    .instabreak()
                    .sound(SoundType.GLOW_LICHEN)
                    .lightLevel(net.minecraft.world.level.block.GlowLichenBlock.emission(7))
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome10.VitaeSpringStoneBlock> VITAE_SPRING_STONE = BLOCKS.register("vitae_spring_stone",
            name -> new ddraig.net.entropica.block.biome10.VitaeSpringStoneBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.QUARTZ)
                    .requiresCorrectToolForDrops()
                    .strength(1.6F, 6.0F)
                    .sound(SoundType.CALCITE)
                    .lightLevel(s -> 5)
                    .randomTicks()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome10.QilinLightRefractorBlock> QILIN_LIGHT_REFRACTOR = BLOCKS.register("qilin_light_refractor",
            name -> new ddraig.net.entropica.block.biome10.QilinLightRefractorBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.EMERALD)
                    .requiresCorrectToolForDrops()
                    .strength(2.5F, 8.0F)
                    .sound(SoundType.AMETHYST)
                    .noOcclusion()
                    .lightLevel(s -> 14)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome10.SunGlazedLanternBlock> SUN_GLAZED_LANTERN = BLOCKS.register("sun_glazed_lantern",
            name -> new ddraig.net.entropica.block.biome10.SunGlazedLanternBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.LANTERN)
                    .noOcclusion()
                    .lightLevel(s -> 15)));

    // ==========================================
    // BIOME 11: 2.11 STORM-SWEPT ICEBERGS
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome11.FulguriteBlock> FULGURITE_BLOCK = BLOCKS.register("fulgurite_block",
            name -> new ddraig.net.entropica.block.biome11.FulguriteBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GRAY)
                    .requiresCorrectToolForDrops()
                    .strength(2.2F, 12.0F)
                    .sound(SoundType.BASALT)
                    .lightLevel(s -> 3)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome11.ZephyrIceBlock> ZEPHYR_ICE = BLOCKS.register("zephyr_ice",
            name -> new ddraig.net.entropica.block.biome11.ZephyrIceBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.ICE)
                    .friction(0.985F)
                    .strength(0.5F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .lightLevel(s -> 3)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome11.ZephyrGlassGrassBlock> ZEPHYR_GLASS_GRASS = BLOCKS.register("zephyr_glass_grass",
            name -> new ddraig.net.entropica.block.biome11.ZephyrGlassGrassBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DIAMOND)
                    .noCollision()
                    .instabreak()
                    .sound(SoundType.GLASS)
                    .lightLevel(s -> 2)
                    .noOcclusion()
                    .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistrySupplier<Block> POTTED_ZEPHYR_GLASS_GRASS = BLOCKS.register("potted_zephyr_glass_grass",
            name -> new FlowerPotBlock(ModBlocks.ZEPHYR_GLASS_GRASS.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 2)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome11.ZephyrUpdraftGrateBlock> ZEPHYR_UPDRAFT_GRATE = BLOCKS.register("zephyr_updraft_grate",
            name -> new ddraig.net.entropica.block.biome11.ZephyrUpdraftGrateBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_ORANGE)
                    .noOcclusion()
                    .strength(2.5F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.COPPER_GRATE)
                    .randomTicks()
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome11.ZephyrUpdraftGrateBlock.POWERED) ? 11 : 6)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome11.SimurghWindTurbineBlock> SIMURGH_WIND_TURBINE = BLOCKS.register("simurgh_wind_turbine",
            name -> new ddraig.net.entropica.block.biome11.SimurghWindTurbineBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .noOcclusion()
                    .strength(2.2F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.COPPER)
                    .randomTicks()
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome11.SimurghWindTurbineBlock.POWER) >= 12 ? 7 : 4)));

    // ==========================================
    // BIOME 12: 2.12 SPORE-GLAZED PACK
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome12.FrozenSporeMossBlock> FROZEN_SPORE_MOSS = BLOCKS.register("frozen_spore_moss",
            name -> new ddraig.net.entropica.block.biome12.FrozenSporeMossBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(0.3F)
                    .sound(SoundType.MOSS)
                    .lightLevel(s -> 2)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome12.FrozenSporeMossCarpetBlock> FROZEN_SPORE_MOSS_CARPET = BLOCKS.register("frozen_spore_moss_carpet",
            name -> new ddraig.net.entropica.block.biome12.FrozenSporeMossCarpetBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(0.1F)
                    .sound(SoundType.MOSS)
                    .lightLevel(s -> 1)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome12.SporeGlazedIceBlock> SPORE_GLAZED_ICE = BLOCKS.register("spore_glazed_ice",
            name -> new ddraig.net.entropica.block.biome12.SporeGlazedIceBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.ICE)
                    .friction(0.98F)
                    .strength(0.5F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .lightLevel(s -> 3)));

    public static final RegistrySupplier<RotatedPillarBlock> SPORE_WOOD_LOG = BLOCKS.register("spore_wood_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_YELLOW)
                    .destroyTime(2.0F)
                    .sound(SoundType.WOOD)));

    public static final RegistrySupplier<RotatedPillarBlock> SPORE_WOOD = BLOCKS.register("spore_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.WOOD)
                    .destroyTime(2.0F)
                    .sound(SoundType.WOOD)));

    public static final RegistrySupplier<Block> SPORE_WOOD_PLANKS = BLOCKS.register("spore_wood_planks",
            name -> new Block(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.WOOD)));

    public static final RegistrySupplier<StairBlock> SPORE_WOOD_STAIRS = BLOCKS.register("spore_wood_stairs",
            name -> new StairBlock(ModBlocks.SPORE_WOOD_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.WOOD)));

    public static final RegistrySupplier<SlabBlock> SPORE_WOOD_SLAB = BLOCKS.register("spore_wood_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.WOOD)));

    public static final RegistrySupplier<FenceBlock> SPORE_WOOD_FENCE = BLOCKS.register("spore_wood_fence",
            name -> new FenceBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.WOOD)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome12.FrozenSporeLeavesBlock> FROZEN_SPORE_LEAVES = BLOCKS.register("frozen_spore_leaves",
            name -> new ddraig.net.entropica.block.biome12.FrozenSporeLeavesBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(0.2F)
                    .sound(SoundType.GRASS)
                    .noOcclusion()
                    .isSuffocating((s, l, p) -> false)
                    .isViewBlocking((s, l, p) -> false)
                    .lightLevel(s -> 2)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome12.GlazeCapMushroomBlock> GLAZE_CAP_MUSHROOM_BLOCK = BLOCKS.register("glaze_cap_mushroom_block",
            name -> new ddraig.net.entropica.block.biome12.GlazeCapMushroomBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .strength(0.4F)
                    .sound(SoundType.WOOD)
                    .lightLevel(s -> 4)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome12.SporeBellowsBlock> SPORE_BELLOWS = BLOCKS.register("spore_bellows",
            name -> new ddraig.net.entropica.block.biome12.SporeBellowsBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.WOOD)
                    .noOcclusion()
                    .strength(2.0F, 5.0F)
                    .sound(SoundType.WOOD)
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome12.SporeBellowsBlock.TRIGGERED) ? 6 : 2)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome12.CryoSporeCenserBlock> CRYO_SPORE_CENSER = BLOCKS.register("cryo_spore_censer",
            name -> new ddraig.net.entropica.block.biome12.CryoSporeCenserBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_ORANGE)
                    .noOcclusion()
                    .strength(2.2F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.LANTERN)
                    .randomTicks()
                    .lightLevel(s -> 13)));

    // ==========================================
    // BIOME 13: 2.13 MIRAGE GLACIER
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome13.GlassSandBlock> GLASS_SAND = BLOCKS.register("glass_sand",
            name -> new ddraig.net.entropica.block.biome13.GlassSandBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .strength(0.5F)
                    .sound(SoundType.SAND)));

    public static final RegistrySupplier<Block> GLASS_SANDSTONE = BLOCKS.register("glass_sandstone",
            name -> new Block(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .requiresCorrectToolForDrops()
                    .strength(1.2F, 4.0F)
                    .sound(SoundType.STONE)));

    public static final RegistrySupplier<StairBlock> GLASS_SANDSTONE_STAIRS = BLOCKS.register("glass_sandstone_stairs",
            name -> new StairBlock(ModBlocks.GLASS_SANDSTONE.get().defaultBlockState(), BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .requiresCorrectToolForDrops()
                    .strength(1.2F, 4.0F)
                    .sound(SoundType.STONE)));

    public static final RegistrySupplier<SlabBlock> GLASS_SANDSTONE_SLAB = BLOCKS.register("glass_sandstone_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .requiresCorrectToolForDrops()
                    .strength(1.2F, 4.0F)
                    .sound(SoundType.STONE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome13.MirageIceBlock> MIRAGE_ICE = BLOCKS.register("mirage_ice",
            name -> new ddraig.net.entropica.block.biome13.MirageIceBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.ICE)
                    .friction(0.985F)
                    .strength(0.5F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome13.MirageIceBlock.PHASED) ? 3 : 6)
                    .isSuffocating((s, l, p) -> !s.getValue(ddraig.net.entropica.block.biome13.MirageIceBlock.PHASED))
                    .isViewBlocking((s, l, p) -> !s.getValue(ddraig.net.entropica.block.biome13.MirageIceBlock.PHASED))));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome13.MiragePrismLanternBlock> MIRAGE_PRISM_LANTERN = BLOCKS.register("mirage_prism_lantern",
            name -> new ddraig.net.entropica.block.biome13.MiragePrismLanternBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .noOcclusion()
                    .strength(2.2F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.LANTERN)
                    .randomTicks()
                    .lightLevel(s -> 15)));

    // ==========================================
    // BIOME 14: 2.14 OASIS FLOES
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome14.FrostWillowLeavesBlock> FROST_WILLOW_LEAVES = BLOCKS.register("frost_willow_leaves",
            name -> new ddraig.net.entropica.block.biome14.FrostWillowLeavesBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.PLANT)
                    .strength(0.2F)
                    .sound(SoundType.GRASS)
                    .noOcclusion()
                    .ignitedByLava()
                    .isSuffocating((s, l, p) -> false)
                    .isViewBlocking((s, l, p) -> false)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome14.FrostWillowVinesBlock> FROST_WILLOW_VINES = BLOCKS.register("frost_willow_vines",
            name -> new ddraig.net.entropica.block.biome14.FrostWillowVinesBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.PLANT)
                    .replaceable()
                    .noCollision()
                    .noOcclusion()
                    .randomTicks()
                    .strength(0.2F)
                    .sound(SoundType.VINE)
                    .ignitedByLava()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .lightLevel(s -> 2)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome14.AmberResinBlock> AMBER_RESIN_BLOCK = BLOCKS.register("amber_resin_block",
            name -> new ddraig.net.entropica.block.biome14.AmberResinBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_ORANGE)
                    .friction(0.8F)
                    .strength(0.6F)
                    .sound(SoundType.HONEY_BLOCK)
                    .noOcclusion()
                    .lightLevel(s -> 4)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome14.AmberTorchBlock> AMBER_TORCH = BLOCKS.register("amber_torch",
            name -> new ddraig.net.entropica.block.biome14.AmberTorchBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 14)
                    .sound(SoundType.WOOD)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .randomTicks()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome14.WallAmberTorchBlock> WALL_AMBER_TORCH = BLOCKS.register("wall_amber_torch",
            name -> new ddraig.net.entropica.block.biome14.WallAmberTorchBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .overrideDescription(AMBER_TORCH.get().getDescriptionId())
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 14)
                    .sound(SoundType.WOOD)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .randomTicks()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome14.OasisDewBasinBlock> OASIS_DEW_BASIN = BLOCKS.register("oasis_dew_basin",
            name -> new ddraig.net.entropica.block.biome14.OasisDewBasinBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.QUARTZ)
                    .noOcclusion()
                    .strength(2.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)
                    .randomTicks()
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome14.OasisDewBasinBlock.INFUSED) ? 14 : 12)));

    // ==========================================
    // BIOME 15: 2.15 DUST-CRUSTED BERGS
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome15.DustCrustedIceBlock> DUST_CRUSTED_ICE = BLOCKS.register("dust_crusted_ice",
            name -> new ddraig.net.entropica.block.biome15.DustCrustedIceBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.ICE)
                    .friction(0.96F)
                    .strength(0.6F)
                    .sound(SoundType.GLASS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome15.GreySandBlock> GREY_SAND = BLOCKS.register("grey_sand",
            name -> new ddraig.net.entropica.block.biome15.GreySandBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .instrument(net.minecraft.world.level.block.state.properties.NoteBlockInstrument.SNARE)
                    .strength(0.5F)
                    .sound(SoundType.SAND)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome15.WindBlownDustScrubBlock> WIND_BLOWN_DUST_SCRUB = BLOCKS.register("wind_blown_dust_scrub",
            name -> new ddraig.net.entropica.block.biome15.WindBlownDustScrubBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.WOOD)
                    .noCollision()
                    .noOcclusion()
                    .instabreak()
                    .randomTicks()
                    .ignitedByLava()
                    .sound(SoundType.GRASS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome15.ToughFiberRopeBlock> TOUGH_FIBER_ROPE = BLOCKS.register("tough_fiber_rope",
            name -> new ddraig.net.entropica.block.biome15.ToughFiberRopeBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.SAND)
                    .noOcclusion()
                    .strength(0.4F)
                    .sound(SoundType.LADDER)
                    .ignitedByLava()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome15.WindBaffleLanternBlock> WIND_BAFFLE_LANTERN = BLOCKS.register("wind_baffle_lantern",
            name -> new ddraig.net.entropica.block.biome15.WindBaffleLanternBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .noOcclusion()
                    .strength(2.2F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.LANTERN)
                    .randomTicks()
                    .lightLevel(s -> 14)));

    // ==========================================
    // BIOME 16: 2.16 BLOOD-ICE SHALLOWS
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome16.SanguineIceBlock> SANGUINE_ICE = BLOCKS.register("sanguine_ice",
            name -> new ddraig.net.entropica.block.biome16.SanguineIceBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.CRIMSON_NYLIUM)
                    .friction(0.98F)
                    .strength(0.5F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .lightLevel(s -> 3)
                    .isValidSpawn((s, g, p, e) -> true)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome16.RedClaySandBlock> RED_CLAY_SAND = BLOCKS.register("red_clay_sand",
            name -> new ddraig.net.entropica.block.biome16.RedClaySandBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.TERRACOTTA_RED)
                    .instrument(net.minecraft.world.level.block.state.properties.NoteBlockInstrument.SNARE)
                    .strength(0.6F)
                    .sound(SoundType.SAND)));

    public static final RegistrySupplier<Block> SANGUINE_CLAY_BRICKS = BLOCKS.register("sanguine_clay_bricks",
            name -> new Block(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.TERRACOTTA_RED)
                    .instrument(net.minecraft.world.level.block.state.properties.NoteBlockInstrument.BASEDRUM)
                    .strength(2.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE_BRICKS)));

    public static final RegistrySupplier<StairBlock> SANGUINE_CLAY_BRICK_STAIRS = BLOCKS.register("sanguine_clay_brick_stairs",
            name -> new StairBlock(ModBlocks.SANGUINE_CLAY_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.TERRACOTTA_RED)
                    .instrument(net.minecraft.world.level.block.state.properties.NoteBlockInstrument.BASEDRUM)
                    .strength(2.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE_BRICKS)));

    public static final RegistrySupplier<SlabBlock> SANGUINE_CLAY_BRICK_SLAB = BLOCKS.register("sanguine_clay_brick_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.TERRACOTTA_RED)
                    .instrument(net.minecraft.world.level.block.state.properties.NoteBlockInstrument.BASEDRUM)
                    .strength(2.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE_BRICKS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome16.RedAlgaeBlock> RED_ALGAE = BLOCKS.register("red_algae",
            name -> new ddraig.net.entropica.block.biome16.RedAlgaeBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.CRIMSON_NYLIUM)
                    .noCollision()
                    .noOcclusion()
                    .instabreak()
                    .sound(SoundType.WET_GRASS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome16.CrimsonTideLanternBlock> CRIMSON_TIDE_LANTERN = BLOCKS.register("crimson_tide_lantern",
            name -> new ddraig.net.entropica.block.biome16.CrimsonTideLanternBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.CRIMSON_NYLIUM)
                    .noOcclusion()
                    .strength(2.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.LANTERN)
                    .randomTicks()
                    .lightLevel(s -> 15)));

    // ==========================================
    // BIOME 17: 2.17 ASTRAL SKERRIES
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome17.StarlightIceBlock> STARLIGHT_ICE = BLOCKS.register("starlight_ice",
            name -> new ddraig.net.entropica.block.biome17.StarlightIceBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.ICE)
                    .friction(0.985F)
                    .strength(0.6F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .lightLevel(s -> 5)
                    .isValidSpawn((s, g, p, e) -> true)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome17.StardustCrystalBlock> STARDUST_CRYSTAL_BLOCK = BLOCKS.register("stardust_crystal_block",
            name -> new ddraig.net.entropica.block.biome17.StardustCrystalBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DIAMOND)
                    .strength(1.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)
                    .lightLevel(s -> 9)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome17.StardustCrystalClusterBlock> STARDUST_CRYSTAL_CLUSTER = BLOCKS.register("stardust_crystal_cluster",
            name -> new ddraig.net.entropica.block.biome17.StardustCrystalClusterBlock(7.0F, 3.0F, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DIAMOND)
                    .forceSolidOn()
                    .noOcclusion()
                    .strength(1.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST_CLUSTER)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .lightLevel(s -> 12)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome17.RimeStarTussockBlock> RIME_STAR_TUSSOCK = BLOCKS.register("rime_star_tussock",
            name -> new ddraig.net.entropica.block.biome17.RimeStarTussockBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .noCollision()
                    .noOcclusion()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .lightLevel(s -> 3)));

    public static final RegistrySupplier<Block> POTTED_RIME_STAR_TUSSOCK = BLOCKS.register("potted_rime_star_tussock",
            name -> new FlowerPotBlock(ModBlocks.RIME_STAR_TUSSOCK.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 3)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome17.CelestialOrreryLanternBlock> CELESTIAL_ORRERY_LANTERN = BLOCKS.register("celestial_orrery_lantern",
            name -> new ddraig.net.entropica.block.biome17.CelestialOrreryLanternBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .noOcclusion()
                    .strength(2.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.LANTERN)
                    .randomTicks()
                    .lightLevel(s -> 15)));

    // ==========================================
    // BIOME 18: 2.18 AURA-GLAZED PEAK
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome18.CloudBankBlock> CLOUD_BANK_BLOCK = BLOCKS.register("cloud_bank_block",
            name -> new ddraig.net.entropica.block.biome18.CloudBankBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.SNOW)
                    .strength(0.35F)
                    .sound(SoundType.WOOL)
                    .noOcclusion()
                    .lightLevel(s -> 3)
                    .isViewBlocking((s, g, p) -> false)
                    .isSuffocating((s, g, p) -> false)));

    // ==========================================
    // BIOME 19: 3.19 SILVER-PINE TAIGA
    // ==========================================
    public static final RegistrySupplier<Block> POTTED_SILVER_PINE_SAPLING = BLOCKS.register("potted_silver_pine_sapling",
            name -> new FlowerPotBlock(ModBlocks.SILVER_PINE_SAPLING.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_SPRUCE_SAPLING)
                            .setId(ResourceKey.create(Registries.BLOCK, name))));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome19.SilverNeedleCarpetBlock> SILVER_NEEDLE_CARPET = BLOCKS.register("silver_needle_carpet",
            name -> new ddraig.net.entropica.block.biome19.SilverNeedleCarpetBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.PLANT)
                    .strength(0.15F)
                    .sound(SoundType.MOSS_CARPET)
                    .noOcclusion()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .isValidSpawn((s, g, p, e) -> false)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome19.SilverPineLanternBlock> SILVER_PINE_LANTERN = BLOCKS.register("silver_pine_lantern",
            name -> new ddraig.net.entropica.block.biome19.SilverPineLanternBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .noOcclusion()
                    .strength(2.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.LANTERN)
                    .randomTicks()
                    .lightLevel(s -> 15)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome19.SilverWintergreenBlock> SILVER_WINTERGREEN = BLOCKS.register("silver_wintergreen",
            name -> new ddraig.net.entropica.block.biome19.SilverWintergreenBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.PLANT)
                    .noCollision()
                    .noOcclusion()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.SWEET_BERRY_BUSH)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .lightLevel(s -> 2)));

    public static final RegistrySupplier<Block> POTTED_SILVER_WINTERGREEN = BLOCKS.register("potted_silver_wintergreen",
            name -> new FlowerPotBlock(ModBlocks.SILVER_WINTERGREEN.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 2)));

    // ==========================================
    // BIOME 20: 3.20 CRAGGED SCREE BLOCKS
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome20.LooseScreeSlabBlock> LOOSE_SCREE_SLAB = BLOCKS.register("loose_scree_slab",
            name -> new ddraig.net.entropica.block.biome20.LooseScreeSlabBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(0.75F, 1.5F)
                    .sound(SoundType.GRAVEL)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome20.QuartzRubbleBlock> QUARTZ_RUBBLE = BLOCKS.register("quartz_rubble",
            name -> new ddraig.net.entropica.block.biome20.QuartzRubbleBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.QUARTZ)
                    .strength(0.85F, 2.0F)
                    .sound(SoundType.GRAVEL)
                    .lightLevel(s -> 2)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome20.AegisScreeLanternBlock> AEGIS_SCREE_LANTERN = BLOCKS.register("aegis_scree_lantern",
            name -> new ddraig.net.entropica.block.biome20.AegisScreeLanternBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .noOcclusion()
                    .strength(3.0F, 9.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.LANTERN)
                    .randomTicks()
                    .lightLevel(s -> 15)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome20.QuartzSaxifrageBlock> QUARTZ_SAXIFRAGE = BLOCKS.register("quartz_saxifrage",
            name -> new ddraig.net.entropica.block.biome20.QuartzSaxifrageBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.QUARTZ)
                    .noCollision()
                    .noOcclusion()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .lightLevel(s -> 3)));

    public static final RegistrySupplier<Block> POTTED_QUARTZ_SAXIFRAGE = BLOCKS.register("potted_quartz_saxifrage",
            name -> new FlowerPotBlock(ModBlocks.QUARTZ_SAXIFRAGE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 3)));

    // ==========================================
    // BIOME 21: 3.21 SHADED RIDGE BLOCKS
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome21.VoidQuartzBlock> VOID_QUARTZ_BLOCK = BLOCKS.register("void_quartz_block",
            name -> new ddraig.net.entropica.block.biome21.VoidQuartzBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .destroyTime(1.5F)
                    .explosionResistance(6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)
                    .lightLevel(s -> 4)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome21.VoidQuartzClusterBlock> SMALL_VOID_QUARTZ_BUD = BLOCKS.register("small_void_quartz_bud",
            name -> new ddraig.net.entropica.block.biome21.VoidQuartzClusterBlock(4.0F, 4.0F, false, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .forceSolidOn()
                    .noOcclusion()
                    .destroyTime(1.5F)
                    .explosionResistance(1.5F)
                    .sound(SoundType.AMETHYST_CLUSTER)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> 1)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome21.VoidQuartzClusterBlock> MEDIUM_VOID_QUARTZ_BUD = BLOCKS.register("medium_void_quartz_bud",
            name -> new ddraig.net.entropica.block.biome21.VoidQuartzClusterBlock(7.0F, 3.0F, false, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .forceSolidOn()
                    .noOcclusion()
                    .destroyTime(1.5F)
                    .explosionResistance(1.5F)
                    .sound(SoundType.AMETHYST_CLUSTER)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> 2)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome21.VoidQuartzClusterBlock> LARGE_VOID_QUARTZ_BUD = BLOCKS.register("large_void_quartz_bud",
            name -> new ddraig.net.entropica.block.biome21.VoidQuartzClusterBlock(11.0F, 3.0F, false, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .forceSolidOn()
                    .noOcclusion()
                    .destroyTime(1.5F)
                    .explosionResistance(1.5F)
                    .sound(SoundType.AMETHYST_CLUSTER)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> 3)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome21.VoidQuartzClusterBlock> VOID_QUARTZ_CLUSTER = BLOCKS.register("void_quartz_cluster",
            name -> new ddraig.net.entropica.block.biome21.VoidQuartzClusterBlock(13.0F, 3.0F, true, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .forceSolidOn()
                    .noOcclusion()
                    .destroyTime(1.5F)
                    .explosionResistance(1.5F)
                    .sound(SoundType.AMETHYST_CLUSTER)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> 4)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome21.BuddingVoidQuartzBlock> BUDDING_VOID_QUARTZ = BLOCKS.register("budding_void_quartz",
            name -> new ddraig.net.entropica.block.biome21.BuddingVoidQuartzBlock(
                    BlockBehaviour.Properties.of()
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .mapColor(MapColor.COLOR_PURPLE)
                            .randomTicks()
                            .destroyTime(1.5F)
                            .explosionResistance(1.5F)
                            .sound(SoundType.AMETHYST)
                            .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                            .requiresCorrectToolForDrops()
                            .lightLevel(s -> 4),
                    () -> SMALL_VOID_QUARTZ_BUD.get(),
                    () -> MEDIUM_VOID_QUARTZ_BUD.get(),
                    () -> LARGE_VOID_QUARTZ_BUD.get(),
                    () -> VOID_QUARTZ_CLUSTER.get()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome21.EclipseRidgeLanternBlock> ECLIPSE_RIDGE_LANTERN = BLOCKS.register("eclipse_ridge_lantern",
            name -> new ddraig.net.entropica.block.biome21.EclipseRidgeLanternBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DEEPSLATE)
                    .noOcclusion()
                    .strength(3.5F, 9.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.LANTERN)
                    .randomTicks()
                    .lightLevel(s -> 15)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome21.PenumbraBellwortBlock> PENUMBRA_BELLWORT = BLOCKS.register("penumbra_bellwort",
            name -> new ddraig.net.entropica.block.biome21.PenumbraBellwortBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .noCollision()
                    .noOcclusion()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .lightLevel(s -> 3)));

    public static final RegistrySupplier<Block> POTTED_PENUMBRA_BELLWORT = BLOCKS.register("potted_penumbra_bellwort",
            name -> new FlowerPotBlock(ModBlocks.PENUMBRA_BELLWORT.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 3)));

    // ==========================================
    // BIOME 22: 3.22 VAPOROUS ALPINE BLOCKS
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome22.GeyserSinterBlock> GEYSER_SINTER = BLOCKS.register("geyser_sinter",
            name -> new ddraig.net.entropica.block.biome22.GeyserSinterBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .destroyTime(1.4F)
                    .explosionResistance(5.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.CALCITE)
                    .lightLevel(s -> 1)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome22.GeyserSpoutBlock> GEYSER_SPOUT = BLOCKS.register("geyser_spout",
            name -> new ddraig.net.entropica.block.biome22.GeyserSpoutBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .randomTicks()
                    .destroyTime(1.8F)
                    .explosionResistance(6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.CALCITE)
                    .lightLevel(s -> 3)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome22.AlpineVaporLanternBlock> ALPINE_VAPOR_LANTERN = BLOCKS.register("alpine_vapor_lantern",
            name -> new ddraig.net.entropica.block.biome22.AlpineVaporLanternBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.METAL)
                    .noOcclusion()
                    .strength(3.5F, 9.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.LANTERN)
                    .randomTicks()
                    .lightLevel(s -> 15)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome22.AlpineMistBellBlock> ALPINE_MIST_BELL = BLOCKS.register("alpine_mist_bell",
            name -> new ddraig.net.entropica.block.biome22.AlpineMistBellBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PINK)
                    .noCollision()
                    .noOcclusion()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .lightLevel(s -> 4)));

    public static final RegistrySupplier<Block> POTTED_ALPINE_MIST_BELL = BLOCKS.register("potted_alpine_mist_bell",
            name -> new FlowerPotBlock(ModBlocks.ALPINE_MIST_BELL.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 4)));

    // ==========================================
    // BIOME 23: 3.23 BOREAL HEATH BLOCKS
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome23.RottenPeatBlock> ROTTEN_PEAT = BLOCKS.register("rotten_peat",
            name -> new ddraig.net.entropica.block.biome23.RottenPeatBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(0.65F)
                    .randomTicks()
                    .sound(SoundType.ROOTED_DIRT)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome23.BorealHeatherBlock> BOREAL_HEATHER = BLOCKS.register("boreal_heather",
            name -> new ddraig.net.entropica.block.biome23.BorealHeatherBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_MAGENTA)
                    .noCollision()
                    .noOcclusion()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .lightLevel(s -> 3)));

    public static final RegistrySupplier<Block> POTTED_BOREAL_HEATHER = BLOCKS.register("potted_boreal_heather",
            name -> new FlowerPotBlock(ModBlocks.BOREAL_HEATHER.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 3)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome23.PeatWardLanternBlock> PEAT_WARD_LANTERN = BLOCKS.register("peat_ward_lantern",
            name -> new ddraig.net.entropica.block.biome23.PeatWardLanternBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.METAL)
                    .noOcclusion()
                    .strength(3.0F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.LANTERN)
                    .randomTicks()
                    .lightLevel(s -> 15)));

    // ==========================================
    // BIOME 25: 3.25 FROST-TOMB BARROW ANCIENT TOMB BLOCKS
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome25.FrostBarrowPillarBlock> FROST_BARROW_PILLAR = BLOCKS.register("frost_barrow_pillar",
            name -> new ddraig.net.entropica.block.biome25.FrostBarrowPillarBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(2.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE_BRICKS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome25.ChiseledFrostBarrowStoneBlock> CHISELED_FROST_BARROW_STONE = BLOCKS.register("chiseled_frost_barrow_stone",
            name -> new ddraig.net.entropica.block.biome25.ChiseledFrostBarrowStoneBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(2.0F, 6.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE_BRICKS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome25.FrostBreathTrapBlock> FROST_BREATH_TRAP = BLOCKS.register("frost_breath_trap",
            name -> new ddraig.net.entropica.block.biome25.FrostBreathTrapBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(2.2F, 7.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE_BRICKS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome25.BarrowBurialUrnBlock> BARROW_BURIAL_URN = BLOCKS.register("barrow_burial_urn",
            name -> new ddraig.net.entropica.block.biome25.BarrowBurialUrnBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.TERRACOTTA_BROWN)
                    .noOcclusion()
                    .strength(1.0F, 3.0F)
                    .sound(SoundType.DECORATED_POT)));

    // ==========================================
    // BIOME 26: 3.26 VOID-CRACKED ALPINE BLOCKS & FLORA
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome26.VoidStonePillarBlock> VOID_STONE_PILLAR = BLOCKS.register("void_stone_pillar",
            name -> new ddraig.net.entropica.block.biome26.VoidStonePillarBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(3.0F, 9.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE_TILES)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome26.ChiseledVoidStoneBlock> CHISELED_VOID_STONE = BLOCKS.register("chiseled_void_stone",
            name -> new ddraig.net.entropica.block.biome26.ChiseledVoidStoneBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(3.0F, 9.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE_TILES)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome26.VoidGravityTrapBlock> VOID_GRAVITY_TRAP = BLOCKS.register("void_gravity_trap",
            name -> new ddraig.net.entropica.block.biome26.VoidGravityTrapBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.2F, 9.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE_TILES)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome26.FissuredVoidRockBlock> FISSURED_VOID_ROCK = BLOCKS.register("fissured_void_rock",
            name -> new ddraig.net.entropica.block.biome26.FissuredVoidRockBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(2.8F, 8.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE)
                    .lightLevel(s -> 2)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome26.VoidWeaverVineBlock> VOID_WEAVER_VINE = BLOCKS.register("void_weaver_vine",
            name -> new ddraig.net.entropica.block.biome26.VoidWeaverVineBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .noCollision()
                    .noOcclusion()
                    .randomTicks()
                    .strength(0.2F)
                    .sound(SoundType.CAVE_VINES)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .lightLevel(s -> 5)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome26.NullFieldBrambleBlock> NULL_FIELD_BRAMBLE = BLOCKS.register("null_field_bramble",
            name -> new ddraig.net.entropica.block.biome26.NullFieldBrambleBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_BLACK)
                    .noCollision()
                    .noOcclusion()
                    .instabreak()
                    .sound(SoundType.SWEET_BERRY_BUSH)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));

    public static final RegistrySupplier<Block> POTTED_NULL_FIELD_BRAMBLE = BLOCKS.register("potted_null_field_bramble",
            name -> new FlowerPotBlock(ModBlocks.NULL_FIELD_BRAMBLE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))));

    // ==========================================
    // BIOME 27: 3.27 LUMINOUS CRAGS BLOCKS
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome27.AureateCalciteBlock> AUREATE_CALCITE = BLOCKS.register("aureate_calcite",
            name -> new ddraig.net.entropica.block.biome27.AureateCalciteBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.TERRACOTTA_YELLOW)
                    .strength(1.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.CALCITE)
                    .lightLevel(s -> 5)));

    public static final RegistrySupplier<SlabBlock> AUREATE_CALCITE_SLAB = BLOCKS.register("aureate_calcite_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.TERRACOTTA_YELLOW)
                    .strength(1.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.CALCITE)
                    .lightLevel(s -> 5)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome27.GoldVeinedAegisCrystalBlock> GOLD_VEINED_AEGIS_CRYSTAL = BLOCKS.register("gold_veined_aegis_crystal",
            name -> new ddraig.net.entropica.block.biome27.GoldVeinedAegisCrystalBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .strength(1.8F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)
                    .lightLevel(s -> 11)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome27.GoldVeinedAegisClusterBlock> GOLD_VEINED_AEGIS_CLUSTER = BLOCKS.register("gold_veined_aegis_cluster",
            name -> new ddraig.net.entropica.block.biome27.GoldVeinedAegisClusterBlock(7.0F, 3.0F, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DIAMOND)
                    .forceSolidOn()
                    .noOcclusion()
                    .strength(1.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST_CLUSTER)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .lightLevel(s -> 11)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome27.KintsugiSapphireOreBlock> KINTSUGI_SAPPHIRE_ORE = BLOCKS.register("kintsugi_sapphire_ore",
            name -> new ddraig.net.entropica.block.biome27.KintsugiSapphireOreBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.STONE)
                    .strength(3.2F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)
                    .lightLevel(s -> 4)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome27.KintsugiSapphireBlock> KINTSUGI_SAPPHIRE_BLOCK = BLOCKS.register("kintsugi_sapphire_block",
            name -> new ddraig.net.entropica.block.biome27.KintsugiSapphireBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.LAPIS)
                    .strength(4.5F, 9.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)
                    .lightLevel(s -> 11)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome27.LuminousCragLanternBlock> LUMINOUS_CRAG_LANTERN = BLOCKS.register("luminous_crag_lantern",
            name -> new ddraig.net.entropica.block.biome27.LuminousCragLanternBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .noOcclusion()
                    .strength(3.0F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.LANTERN)
                    .randomTicks()
                    .lightLevel(s -> 15)));

    // ==========================================
    // BIOME 28: 3.28 STORM-SWEPT RIDGES BLOCKS
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome28.WindShearedFulguriteBlock> WIND_SHEARED_FULGURITE = BLOCKS.register("wind_sheared_fulgurite",
            name -> new ddraig.net.entropica.block.biome28.WindShearedFulguriteBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(2.4F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.GLASS)
                    .lightLevel(s -> 3)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome28.ChargedFulguriteBlock> CHARGED_FULGURITE = BLOCKS.register("charged_fulgurite",
            name -> new ddraig.net.entropica.block.biome28.ChargedFulguriteBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DIAMOND)
                    .strength(2.8F, 9.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)
                    .lightLevel(s -> 10)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome28.StormRidgeLanternBlock> STORM_RIDGE_LANTERN = BLOCKS.register("storm_ridge_lantern",
            name -> new ddraig.net.entropica.block.biome28.StormRidgeLanternBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .noOcclusion()
                    .strength(3.0F, 9.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.LANTERN)
                    .randomTicks()
                    .lightLevel(s -> 15)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome28.FulguriteBrambleBlock> FULGURITE_BRAMBLE = BLOCKS.register("fulgurite_bramble",
            name -> new ddraig.net.entropica.block.biome28.FulguriteBrambleBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_BLACK)
                    .noCollision()
                    .noOcclusion()
                    .instabreak()
                    .sound(SoundType.SWEET_BERRY_BUSH)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome28.FulguriteBrambleBlock.PULSED) ? 6 : 4)));

    public static final RegistrySupplier<Block> POTTED_FULGURITE_BRAMBLE = BLOCKS.register("potted_fulgurite_bramble",
            name -> new FlowerPotBlock(ModBlocks.FULGURITE_BRAMBLE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 4)));

    // ==========================================
    // BIOME 29: 3.29 SPORE-WOOD ALPINE BLOCKS
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome29.MycelialTaigaLoamBlock> MYCELIAL_TAIGA_LOAM = BLOCKS.register("mycelial_taiga_loam",
            name -> new ddraig.net.entropica.block.biome29.MycelialTaigaLoamBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.PODZOL)
                    .strength(0.75F, 1.5F)
                    .sound(SoundType.ROOTED_DIRT)
                    .randomTicks()
                    .lightLevel(s -> 2)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome29.GoldenSporePolyporeBlock> GOLDEN_SPORE_POLYPORE = BLOCKS.register("golden_spore_polypore",
            name -> new ddraig.net.entropica.block.biome29.GoldenSporePolyporeBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .strength(0.65F, 2.0F)
                    .sound(SoundType.FUNGUS)
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome29.GoldenSporePolyporeBlock.PULSED) ? 7 : 5)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome29.GoldenSporePolyporeSlabBlock> GOLDEN_SPORE_POLYPORE_SLAB = BLOCKS.register("golden_spore_polypore_slab",
            name -> new ddraig.net.entropica.block.biome29.GoldenSporePolyporeSlabBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .strength(0.65F, 2.0F)
                    .sound(SoundType.FUNGUS)
                    .lightLevel(s -> 5)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome29.SporeWardenLanternBlock> SPORE_WARDEN_LANTERN = BLOCKS.register("spore_warden_lantern",
            name -> new ddraig.net.entropica.block.biome29.SporeWardenLanternBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .noOcclusion()
                    .strength(3.0F, 9.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.LANTERN)
                    .randomTicks()
                    .lightLevel(s -> 15)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome29.YellowSporePodBlock> YELLOW_SPORE_POD = BLOCKS.register("yellow_spore_pod",
            name -> new ddraig.net.entropica.block.biome29.YellowSporePodBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_YELLOW)
                    .noCollision()
                    .noOcclusion()
                    .instabreak()
                    .sound(SoundType.FUNGUS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .lightLevel(s -> 4)));

    public static final RegistrySupplier<Block> POTTED_YELLOW_SPORE_POD = BLOCKS.register("potted_yellow_spore_pod",
            name -> new FlowerPotBlock(ModBlocks.YELLOW_SPORE_POD.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 4)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome29.GoldenPineBeardBlock> GOLDEN_PINE_BEARD = BLOCKS.register("golden_pine_beard",
            name -> new ddraig.net.entropica.block.biome29.GoldenPineBeardBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .noCollision()
                    .noOcclusion()
                    .instabreak()
                    .randomTicks()
                    .sound(SoundType.VINE)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .lightLevel(s -> 3)));

    // ==========================================
    // BIOME 30: 3.30 MIRAGE PEAKS BLOCKS (PURE MIRAGE + TAIGA, 0 AEGIS, 0 SEDGE)
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome30.VitreousStoneBlock> VITREOUS_STONE = BLOCKS.register("vitreous_stone",
            name -> new ddraig.net.entropica.block.biome30.VitreousStoneBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.QUARTZ)
                    .strength(1.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.CALCITE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome30.MirageStrataStoneBlock> MIRAGE_STRATA_STONE = BLOCKS.register("mirage_strata_stone",
            name -> new ddraig.net.entropica.block.biome30.MirageStrataStoneBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.STONE)
                    .strength(1.6F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)));

    public static final RegistrySupplier<SlabBlock> MIRAGE_STRATA_SLAB = BLOCKS.register("mirage_strata_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.STONE)
                    .strength(1.6F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome30.ShimmeringMirageBlossomBlock> SHIMMERING_MIRAGE_BLOSSOM = BLOCKS.register("shimmering_mirage_blossom",
            name -> new ddraig.net.entropica.block.biome30.ShimmeringMirageBlossomBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DIAMOND)
                    .noCollision()
                    .noOcclusion()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .lightLevel(s -> 7)));

    public static final RegistrySupplier<Block> POTTED_SHIMMERING_MIRAGE_BLOSSOM = BLOCKS.register("potted_shimmering_mirage_blossom",
            name -> new FlowerPotBlock(ModBlocks.SHIMMERING_MIRAGE_BLOSSOM.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 7)));

    // ==========================================
    // ARID SPELLCRAFT: PETRIFIED WOOD BLOCKS
    // ==========================================
    public static final RegistrySupplier<Block> PETRIFIED_LOG = BLOCKS.register("petrified_log", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).requiresCorrectToolForDrops().strength(2.0F, 6.0F).sound(SoundType.BASALT)));
    public static final RegistrySupplier<Block> PETRIFIED_WOOD = BLOCKS.register("petrified_wood", name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).requiresCorrectToolForDrops().strength(2.0F, 6.0F).sound(SoundType.BASALT)));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #1/18: AMBER-RESIN PINE (18 BLOCKS + POTTED SAPLING)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower AMBER_PINE_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_amber_pine",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "twin_crown_amber_pine"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "ponderosa_amber_pine"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> AMBER_PINE_LOG = BLOCKS.register("amber_pine_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BROWN).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_AMBER_PINE_LOG = BLOCKS.register("stripped_amber_pine_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_PINE_WOOD = BLOCKS.register("amber_pine_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BROWN).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_AMBER_PINE_WOOD = BLOCKS.register("stripped_amber_pine_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_PINE_PLANKS = BLOCKS.register("amber_pine_planks",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_PINE_STAIRS = BLOCKS.register("amber_pine_stairs",
            name -> new StairBlock(ModBlocks.AMBER_PINE_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_PINE_SLAB = BLOCKS.register("amber_pine_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_PINE_VERTICAL_SLAB = BLOCKS.register("amber_pine_vertical_slab",
            name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_PINE_FENCE = BLOCKS.register("amber_pine_fence",
            name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_PINE_FENCE_GATE = BLOCKS.register("amber_pine_fence_gate",
            name -> new FenceGateBlock(WoodType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_PINE_DOOR = BLOCKS.register("amber_pine_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_PINE_TRAPDOOR = BLOCKS.register("amber_pine_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_PINE_BUTTON = BLOCKS.register("amber_pine_button",
            name -> new ButtonBlock(BlockSetType.SPRUCE, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_PINE_PRESSURE_PLATE = BLOCKS.register("amber_pine_pressure_plate",
            name -> new PressurePlateBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_PINE_CHEST = BLOCKS.register("amber_pine_chest",
            loc -> new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "amber_pine_chest"))).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.5f).sound(SoundType.WOOD),
                    "amber_pine"));
    public static final RegistrySupplier<Block> AMBER_PINE_BARREL = BLOCKS.register("amber_pine_barrel",
            name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_PINE_LEAVES = BLOCKS.register("amber_pine_leaves",
            name -> new ddraig.net.entropica.block.trees.AmberPineLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> AMBER_PINE_SAPLING = BLOCKS.register("amber_pine_sapling",
            name -> new net.minecraft.world.level.block.SaplingBlock(AMBER_PINE_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_AMBER_PINE_SAPLING = BLOCKS.register("potted_amber_pine_sapling",
            name -> new FlowerPotBlock(ModBlocks.AMBER_PINE_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_SPRUCE_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #2/18: BARROW BLACK-PINE (18 BLOCKS + POTTED SAPLING)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower BARROW_PINE_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_barrow_pine",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "weeping_barrow_pine"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "sentinel_barrow_pine"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> BARROW_PINE_LOG = BLOCKS.register("barrow_pine_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_BARROW_PINE_LOG = BLOCKS.register("stripped_barrow_pine_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_GRAY).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BARROW_PINE_WOOD = BLOCKS.register("barrow_pine_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_BARROW_PINE_WOOD = BLOCKS.register("stripped_barrow_pine_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_GRAY).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BARROW_PINE_PLANKS = BLOCKS.register("barrow_pine_planks",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BARROW_PINE_STAIRS = BLOCKS.register("barrow_pine_stairs",
            name -> new StairBlock(ModBlocks.BARROW_PINE_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BARROW_PINE_SLAB = BLOCKS.register("barrow_pine_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BARROW_PINE_VERTICAL_SLAB = BLOCKS.register("barrow_pine_vertical_slab",
            name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BARROW_PINE_FENCE = BLOCKS.register("barrow_pine_fence",
            name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BARROW_PINE_FENCE_GATE = BLOCKS.register("barrow_pine_fence_gate",
            name -> new FenceGateBlock(WoodType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BARROW_PINE_DOOR = BLOCKS.register("barrow_pine_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BARROW_PINE_TRAPDOOR = BLOCKS.register("barrow_pine_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BARROW_PINE_BUTTON = BLOCKS.register("barrow_pine_button",
            name -> new ButtonBlock(BlockSetType.SPRUCE, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BARROW_PINE_PRESSURE_PLATE = BLOCKS.register("barrow_pine_pressure_plate",
            name -> new PressurePlateBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BARROW_PINE_CHEST = BLOCKS.register("barrow_pine_chest",
            loc -> new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "barrow_pine_chest"))).mapColor(MapColor.COLOR_BLACK).destroyTime(2.5f).sound(SoundType.WOOD),
                    "barrow_pine"));
    public static final RegistrySupplier<Block> BARROW_PINE_BARREL = BLOCKS.register("barrow_pine_barrel",
            name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BARROW_PINE_LEAVES = BLOCKS.register("barrow_pine_leaves",
            name -> new ddraig.net.entropica.block.trees.BarrowPineLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> BARROW_PINE_SAPLING = BLOCKS.register("barrow_pine_sapling",
            name -> new net.minecraft.world.level.block.SaplingBlock(BARROW_PINE_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_BARROW_PINE_SAPLING = BLOCKS.register("potted_barrow_pine_sapling",
            name -> new FlowerPotBlock(ModBlocks.BARROW_PINE_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_SPRUCE_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #3/18: BRISTLECONE CRAG-PINE (18 BLOCKS + POTTED SAPLING)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower BRISTLECONE_PINE_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_bristlecone_pine",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "great_banner_bristlecone_pine"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "windswept_banner_bristlecone_pine"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> BRISTLECONE_PINE_LOG = BLOCKS.register("bristlecone_pine_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_BRISTLECONE_PINE_LOG = BLOCKS.register("stripped_bristlecone_pine_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BRISTLECONE_PINE_WOOD = BLOCKS.register("bristlecone_pine_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_BRISTLECONE_PINE_WOOD = BLOCKS.register("stripped_bristlecone_pine_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BRISTLECONE_PINE_PLANKS = BLOCKS.register("bristlecone_pine_planks",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BRISTLECONE_PINE_STAIRS = BLOCKS.register("bristlecone_pine_stairs",
            name -> new StairBlock(ModBlocks.BRISTLECONE_PINE_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BRISTLECONE_PINE_SLAB = BLOCKS.register("bristlecone_pine_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BRISTLECONE_PINE_VERTICAL_SLAB = BLOCKS.register("bristlecone_pine_vertical_slab",
            name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BRISTLECONE_PINE_FENCE = BLOCKS.register("bristlecone_pine_fence",
            name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BRISTLECONE_PINE_FENCE_GATE = BLOCKS.register("bristlecone_pine_fence_gate",
            name -> new FenceGateBlock(WoodType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BRISTLECONE_PINE_DOOR = BLOCKS.register("bristlecone_pine_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BRISTLECONE_PINE_TRAPDOOR = BLOCKS.register("bristlecone_pine_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BRISTLECONE_PINE_BUTTON = BLOCKS.register("bristlecone_pine_button",
            name -> new ButtonBlock(BlockSetType.SPRUCE, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BRISTLECONE_PINE_PRESSURE_PLATE = BLOCKS.register("bristlecone_pine_pressure_plate",
            name -> new PressurePlateBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BRISTLECONE_PINE_CHEST = BLOCKS.register("bristlecone_pine_chest",
            loc -> new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "bristlecone_pine_chest"))).mapColor(MapColor.SAND).destroyTime(2.5f).sound(SoundType.WOOD),
                    "bristlecone_pine"));
    public static final RegistrySupplier<Block> BRISTLECONE_PINE_BARREL = BLOCKS.register("bristlecone_pine_barrel",
            name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BRISTLECONE_PINE_LEAVES = BLOCKS.register("bristlecone_pine_leaves",
            name -> new ddraig.net.entropica.block.trees.BristleconePineLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> BRISTLECONE_PINE_SAPLING = BLOCKS.register("bristlecone_pine_sapling",
            name -> new net.minecraft.world.level.block.SaplingBlock(BRISTLECONE_PINE_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_BRISTLECONE_PINE_SAPLING = BLOCKS.register("potted_bristlecone_pine_sapling",
            name -> new FlowerPotBlock(ModBlocks.BRISTLECONE_PINE_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_SPRUCE_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #4/18: ASTRAL STAR-PINE (18 BLOCKS + POTTED SAPLING)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower ASTRAL_PINE_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_astral_pine",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "cathedral_trio_astral_pine"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "chandelier_astral_pine"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> ASTRAL_PINE_LOG = BLOCKS.register("astral_pine_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_ASTRAL_PINE_LOG = BLOCKS.register("stripped_astral_pine_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_PINE_WOOD = BLOCKS.register("astral_pine_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_ASTRAL_PINE_WOOD = BLOCKS.register("stripped_astral_pine_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_PINE_PLANKS = BLOCKS.register("astral_pine_planks",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_PINE_STAIRS = BLOCKS.register("astral_pine_stairs",
            name -> new StairBlock(ModBlocks.ASTRAL_PINE_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_PINE_SLAB = BLOCKS.register("astral_pine_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_PINE_VERTICAL_SLAB = BLOCKS.register("astral_pine_vertical_slab",
            name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_PINE_FENCE = BLOCKS.register("astral_pine_fence",
            name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_PINE_FENCE_GATE = BLOCKS.register("astral_pine_fence_gate",
            name -> new FenceGateBlock(WoodType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_PINE_DOOR = BLOCKS.register("astral_pine_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_PINE_TRAPDOOR = BLOCKS.register("astral_pine_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_PINE_BUTTON = BLOCKS.register("astral_pine_button",
            name -> new ButtonBlock(BlockSetType.SPRUCE, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_PINE_PRESSURE_PLATE = BLOCKS.register("astral_pine_pressure_plate",
            name -> new PressurePlateBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_PINE_CHEST = BLOCKS.register("astral_pine_chest",
            loc -> new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "astral_pine_chest"))).mapColor(MapColor.COLOR_LIGHT_BLUE).destroyTime(2.5f).sound(SoundType.WOOD),
                    "astral_pine"));
    public static final RegistrySupplier<Block> ASTRAL_PINE_BARREL = BLOCKS.register("astral_pine_barrel",
            name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_PINE_LEAVES = BLOCKS.register("astral_pine_leaves",
            name -> new ddraig.net.entropica.block.trees.AstralPineLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).destroyTime(0.2f).sound(SoundType.GRASS).lightLevel(s -> 2).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> ASTRAL_PINE_SAPLING = BLOCKS.register("astral_pine_sapling",
            name -> new net.minecraft.world.level.block.SaplingBlock(ASTRAL_PINE_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_ASTRAL_PINE_SAPLING = BLOCKS.register("potted_astral_pine_sapling",
            name -> new FlowerPotBlock(ModBlocks.ASTRAL_PINE_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_SPRUCE_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #5/18: SANGUINE RED-PINE (18 BLOCKS + POTTED SAPLING)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower SANGUINE_PINE_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_sanguine_pine",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "great_craggy_sanguine_pine"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "craggy_sanguine_pine"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> SANGUINE_PINE_LOG = BLOCKS.register("sanguine_pine_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_BLACK).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_SANGUINE_PINE_LOG = BLOCKS.register("stripped_sanguine_pine_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.CRIMSON_STEM).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SANGUINE_PINE_WOOD = BLOCKS.register("sanguine_pine_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_BLACK).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_SANGUINE_PINE_WOOD = BLOCKS.register("stripped_sanguine_pine_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.CRIMSON_STEM).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SANGUINE_PINE_PLANKS = BLOCKS.register("sanguine_pine_planks",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.CRIMSON_STEM).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SANGUINE_PINE_STAIRS = BLOCKS.register("sanguine_pine_stairs",
            name -> new StairBlock(ModBlocks.SANGUINE_PINE_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.CRIMSON_STEM).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SANGUINE_PINE_SLAB = BLOCKS.register("sanguine_pine_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.CRIMSON_STEM).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SANGUINE_PINE_VERTICAL_SLAB = BLOCKS.register("sanguine_pine_vertical_slab",
            name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.CRIMSON_STEM).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SANGUINE_PINE_FENCE = BLOCKS.register("sanguine_pine_fence",
            name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.CRIMSON_STEM).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SANGUINE_PINE_FENCE_GATE = BLOCKS.register("sanguine_pine_fence_gate",
            name -> new FenceGateBlock(WoodType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.CRIMSON_STEM).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SANGUINE_PINE_DOOR = BLOCKS.register("sanguine_pine_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.CRIMSON_STEM).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SANGUINE_PINE_TRAPDOOR = BLOCKS.register("sanguine_pine_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.CRIMSON_STEM).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SANGUINE_PINE_BUTTON = BLOCKS.register("sanguine_pine_button",
            name -> new ButtonBlock(BlockSetType.SPRUCE, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.CRIMSON_STEM).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SANGUINE_PINE_PRESSURE_PLATE = BLOCKS.register("sanguine_pine_pressure_plate",
            name -> new PressurePlateBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.CRIMSON_STEM).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SANGUINE_PINE_CHEST = BLOCKS.register("sanguine_pine_chest",
            loc -> new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "sanguine_pine_chest"))).mapColor(MapColor.CRIMSON_STEM).destroyTime(2.5f).sound(SoundType.WOOD),
                    "sanguine_pine"));
    public static final RegistrySupplier<Block> SANGUINE_PINE_BARREL = BLOCKS.register("sanguine_pine_barrel",
            name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.CRIMSON_STEM).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SANGUINE_PINE_LEAVES = BLOCKS.register("sanguine_pine_leaves",
            name -> new ddraig.net.entropica.block.trees.SanguinePineLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.NETHER).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> SANGUINE_PINE_SAPLING = BLOCKS.register("sanguine_pine_sapling",
            name -> new net.minecraft.world.level.block.SaplingBlock(SANGUINE_PINE_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.NETHER).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_SANGUINE_PINE_SAPLING = BLOCKS.register("potted_sanguine_pine_sapling",
            name -> new FlowerPotBlock(ModBlocks.SANGUINE_PINE_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_SPRUCE_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #6/18: VERDANT CANOPY-PARASOL GIANT MUSHROOM (6 BLOCKS + POTTED MUSHROOM)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower VERDANT_PARASOL_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_verdant_parasol",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "grand_umbrella_verdant_parasol"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "pagoda_verdant_parasol"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> VERDANT_PARASOL_STEM = BLOCKS.register("verdant_parasol_stem",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GLOW_LICHEN).strength(1.2f, 2.0f).sound(SoundType.STEM).ignitedByLava()));
    public static final RegistrySupplier<Block> VERDANT_PARASOL_HYPHAE = BLOCKS.register("verdant_parasol_hyphae",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GLOW_LICHEN).strength(1.2f, 2.0f).sound(SoundType.STEM).ignitedByLava()));
    public static final RegistrySupplier<Block> VERDANT_PARASOL_CAP_BLOCK = BLOCKS.register("verdant_parasol_cap_block",
            name -> new ddraig.net.entropica.block.trees.SporeMushroomCapBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.EMERALD).strength(0.4f).sound(SoundType.WOOD).ignitedByLava(), 0x38855D, 0x8CF0CF));
    public static final RegistrySupplier<Block> VERDANT_PARASOL_PORE_BLOCK = BLOCKS.register("verdant_parasol_pore_block",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GLOW_LICHEN).strength(0.3f).sound(SoundType.FUNGUS).ignitedByLava()));
    public static final RegistrySupplier<Block> VERDANT_PARASOL_GILL_BLOCK = BLOCKS.register("verdant_parasol_gill_block",
            name -> new ddraig.net.entropica.block.trees.SporeMushroomGillBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WARPED_WART_BLOCK).strength(0.3f).sound(SoundType.FUNGUS).lightLevel(s -> 10).ignitedByLava(), 0x72DBBA, 0x99F2D4));
    public static final RegistrySupplier<Block> VERDANT_PARASOL_MUSHROOM = BLOCKS.register("verdant_parasol_mushroom",
            name -> new ddraig.net.entropica.block.trees.SporeGiantMushroomPlantBlock(VERDANT_PARASOL_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.EMERALD).noCollision().randomTicks().instabreak().sound(SoundType.FUNGUS).lightLevel(s -> 3).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_VERDANT_PARASOL_MUSHROOM = BLOCKS.register("potted_verdant_parasol_mushroom",
            name -> new FlowerPotBlock(ModBlocks.VERDANT_PARASOL_MUSHROOM.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_RED_MUSHROOM).setId(ResourceKey.create(Registries.BLOCK, name)).lightLevel(s -> 3)));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #7/18: ABYSSAL LANTERN-CAP GIANT MUSHROOM (6 BLOCKS + POTTED MUSHROOM)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower ABYSSAL_LANTERN_CAP_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_abyssal_lantern_cap",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "medusa_dome_abyssal_lantern_cap"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "bell_abyssal_lantern_cap"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> ABYSSAL_LANTERN_CAP_STEM = BLOCKS.register("abyssal_lantern_cap_stem",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.DEEPSLATE).strength(1.4f, 2.5f).sound(SoundType.STEM)));
    public static final RegistrySupplier<Block> ABYSSAL_LANTERN_CAP_HYPHAE = BLOCKS.register("abyssal_lantern_cap_hyphae",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.DEEPSLATE).strength(1.4f, 2.5f).sound(SoundType.STEM)));
    public static final RegistrySupplier<Block> ABYSSAL_LANTERN_CAP_BLOCK = BLOCKS.register("abyssal_lantern_cap_block",
            name -> new ddraig.net.entropica.block.trees.SporeMushroomCapBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).strength(0.4f).sound(SoundType.SLIME_BLOCK).lightLevel(s -> 4), 0x4B4778, 0x6CE0BA));
    public static final RegistrySupplier<Block> ABYSSAL_LANTERN_CAP_PORE_BLOCK = BLOCKS.register("abyssal_lantern_cap_pore_block",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WARPED_HYPHAE).strength(0.3f).sound(SoundType.FUNGUS)));
    public static final RegistrySupplier<Block> ABYSSAL_LANTERN_CAP_GILL_BLOCK = BLOCKS.register("abyssal_lantern_cap_gill_block",
            name -> new ddraig.net.entropica.block.trees.SporeMushroomGillBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WARPED_WART_BLOCK).strength(0.3f).sound(SoundType.FUNGUS).lightLevel(s -> 13), 0x3DB59E, 0x94FAE2));
    public static final RegistrySupplier<Block> ABYSSAL_LANTERN_CAP_MUSHROOM = BLOCKS.register("abyssal_lantern_cap_mushroom",
            name -> new ddraig.net.entropica.block.trees.SporeGiantMushroomPlantBlock(ABYSSAL_LANTERN_CAP_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).noCollision().randomTicks().instabreak().sound(SoundType.FUNGUS).lightLevel(s -> 6).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_ABYSSAL_LANTERN_CAP_MUSHROOM = BLOCKS.register("potted_abyssal_lantern_cap_mushroom",
            name -> new FlowerPotBlock(ModBlocks.ABYSSAL_LANTERN_CAP_MUSHROOM.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_WARPED_FUNGUS).setId(ResourceKey.create(Registries.BLOCK, name)).lightLevel(s -> 6)));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #8/18: OCHRE DUNE-BOLETE GIANT MUSHROOM (6 BLOCKS + POTTED MUSHROOM)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower OCHRE_BOLETE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_ochre_bolete",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "great_badlands_ochre_bolete"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "badlands_ochre_bolete"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> OCHRE_BOLETE_STEM = BLOCKS.register("ochre_bolete_stem",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(1.5f, 3.0f).sound(SoundType.WOOD).ignitedByLava()));
    public static final RegistrySupplier<Block> OCHRE_BOLETE_HYPHAE = BLOCKS.register("ochre_bolete_hyphae",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(1.5f, 3.0f).sound(SoundType.WOOD).ignitedByLava()));
    public static final RegistrySupplier<Block> OCHRE_BOLETE_CAP_BLOCK = BLOCKS.register("ochre_bolete_cap_block",
            name -> new ddraig.net.entropica.block.trees.SporeMushroomCapBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_YELLOW).strength(0.5f).sound(SoundType.WOOD).ignitedByLava(), 0xB88232, 0xE0E372));
    public static final RegistrySupplier<Block> OCHRE_BOLETE_PORE_BLOCK = BLOCKS.register("ochre_bolete_pore_block",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(0.4f).sound(SoundType.FUNGUS).ignitedByLava()));
    public static final RegistrySupplier<Block> OCHRE_BOLETE_TUBE_BLOCK = BLOCKS.register("ochre_bolete_tube_block",
            name -> new ddraig.net.entropica.block.trees.SporeMushroomGillBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).strength(0.4f).sound(SoundType.SPONGE).lightLevel(s -> 5).ignitedByLava(), 0xA8AC3D, 0xE0E372));
    public static final RegistrySupplier<Block> OCHRE_BOLETE_MUSHROOM = BLOCKS.register("ochre_bolete_mushroom",
            name -> new ddraig.net.entropica.block.trees.SporeGiantMushroomPlantBlock(OCHRE_BOLETE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_YELLOW).noCollision().randomTicks().instabreak().sound(SoundType.FUNGUS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_OCHRE_BOLETE_MUSHROOM = BLOCKS.register("potted_ochre_bolete_mushroom",
            name -> new FlowerPotBlock(ModBlocks.OCHRE_BOLETE_MUSHROOM.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_BROWN_MUSHROOM).setId(ResourceKey.create(Registries.BLOCK, name))));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #9/18: AUREATE BLOSSOM-PEAR (18 BLOCKS + POTTED SAPLING)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower AUREATE_PEAR_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_aureate_pear",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "great_arch_aureate_pear"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "glade_arch_aureate_pear"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> AUREATE_PEAR_LOG = BLOCKS.register("aureate_pear_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_AUREATE_PEAR_LOG = BLOCKS.register("stripped_aureate_pear_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).destroyTime(2.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AUREATE_PEAR_WOOD = BLOCKS.register("aureate_pear_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).destroyTime(2.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_AUREATE_PEAR_WOOD = BLOCKS.register("stripped_aureate_pear_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).destroyTime(2.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AUREATE_PEAR_PLANKS = BLOCKS.register("aureate_pear_planks",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).strength(2.0f, 3.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AUREATE_PEAR_STAIRS = BLOCKS.register("aureate_pear_stairs",
            name -> new StairBlock(ModBlocks.AUREATE_PEAR_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).strength(2.0f, 3.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AUREATE_PEAR_SLAB = BLOCKS.register("aureate_pear_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).strength(2.0f, 3.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AUREATE_PEAR_VERTICAL_SLAB = BLOCKS.register("aureate_pear_vertical_slab",
            name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).strength(2.0f, 3.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AUREATE_PEAR_FENCE = BLOCKS.register("aureate_pear_fence",
            name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).strength(2.0f, 3.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AUREATE_PEAR_FENCE_GATE = BLOCKS.register("aureate_pear_fence_gate",
            name -> new FenceGateBlock(WoodType.CHERRY, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).strength(2.0f, 3.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AUREATE_PEAR_DOOR = BLOCKS.register("aureate_pear_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.CHERRY, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AUREATE_PEAR_TRAPDOOR = BLOCKS.register("aureate_pear_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.CHERRY, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AUREATE_PEAR_BUTTON = BLOCKS.register("aureate_pear_button",
            name -> new ButtonBlock(BlockSetType.CHERRY, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AUREATE_PEAR_PRESSURE_PLATE = BLOCKS.register("aureate_pear_pressure_plate",
            name -> new PressurePlateBlock(BlockSetType.CHERRY, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AUREATE_PEAR_CHEST = BLOCKS.register("aureate_pear_chest",
            loc -> new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "aureate_pear_chest"))).mapColor(MapColor.GOLD).destroyTime(2.5f).sound(SoundType.CHERRY_WOOD),
                    "aureate_pear"));
    public static final RegistrySupplier<Block> AUREATE_PEAR_BARREL = BLOCKS.register("aureate_pear_barrel",
            name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).destroyTime(2.5f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AUREATE_PEAR_LEAVES = BLOCKS.register("aureate_pear_leaves",
            name -> new ddraig.net.entropica.block.trees.AureatePearLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).destroyTime(0.2f).sound(SoundType.CHERRY_LEAVES).lightLevel(s -> 2).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> AUREATE_PEAR_SAPLING = BLOCKS.register("aureate_pear_sapling",
            name -> new net.minecraft.world.level.block.SaplingBlock(AUREATE_PEAR_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.GOLD).noCollision().randomTicks().instabreak().sound(SoundType.CHERRY_SAPLING).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_AUREATE_PEAR_SAPLING = BLOCKS.register("potted_aureate_pear_sapling",
            name -> new FlowerPotBlock(ModBlocks.AUREATE_PEAR_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_CHERRY_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #10/18: BLIGHT-THORN HAWTHORN (18 BLOCKS + POTTED SAPLING)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower BLIGHT_THORN_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_blight_thorn",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "great_mire_thorn_blight_hawthorn"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "mire_thorn_blight_hawthorn"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> BLIGHT_THORN_LOG = BLOCKS.register("blight_thorn_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_BROWN).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_BLIGHT_THORN_LOG = BLOCKS.register("stripped_blight_thorn_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLIGHT_THORN_WOOD = BLOCKS.register("blight_thorn_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_BROWN).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_BLIGHT_THORN_WOOD = BLOCKS.register("stripped_blight_thorn_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLIGHT_THORN_PLANKS = BLOCKS.register("blight_thorn_planks",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLIGHT_THORN_STAIRS = BLOCKS.register("blight_thorn_stairs",
            name -> new StairBlock(ModBlocks.BLIGHT_THORN_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLIGHT_THORN_SLAB = BLOCKS.register("blight_thorn_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLIGHT_THORN_VERTICAL_SLAB = BLOCKS.register("blight_thorn_vertical_slab",
            name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLIGHT_THORN_FENCE = BLOCKS.register("blight_thorn_fence",
            name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLIGHT_THORN_FENCE_GATE = BLOCKS.register("blight_thorn_fence_gate",
            name -> new FenceGateBlock(WoodType.MANGROVE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLIGHT_THORN_DOOR = BLOCKS.register("blight_thorn_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.MANGROVE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLIGHT_THORN_TRAPDOOR = BLOCKS.register("blight_thorn_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.MANGROVE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLIGHT_THORN_BUTTON = BLOCKS.register("blight_thorn_button",
            name -> new ButtonBlock(BlockSetType.MANGROVE, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLIGHT_THORN_PRESSURE_PLATE = BLOCKS.register("blight_thorn_pressure_plate",
            name -> new PressurePlateBlock(BlockSetType.MANGROVE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLIGHT_THORN_CHEST = BLOCKS.register("blight_thorn_chest",
            loc -> new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "blight_thorn_chest"))).mapColor(MapColor.SAND).destroyTime(2.5f).sound(SoundType.WOOD),
                    "blight_thorn"));
    public static final RegistrySupplier<Block> BLIGHT_THORN_BARREL = BLOCKS.register("blight_thorn_barrel",
            name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLIGHT_THORN_LEAVES = BLOCKS.register("blight_thorn_leaves",
            name -> new ddraig.net.entropica.block.trees.BlightThornLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> BLIGHT_THORN_SAPLING = BLOCKS.register("blight_thorn_sapling",
            name -> new net.minecraft.world.level.block.SaplingBlock(BLIGHT_THORN_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_BLIGHT_THORN_SAPLING = BLOCKS.register("potted_blight_thorn_sapling",
            name -> new FlowerPotBlock(ModBlocks.BLIGHT_THORN_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_DARK_OAK_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #11/18: SEPULCHER WEEPING-YEW (18 BLOCKS + POTTED SAPLING)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower SEPULCHER_YEW_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_sepulcher_yew",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "churchyard_sepulcher_yew"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "cloister_twin_sepulcher_yew"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> SEPULCHER_YEW_LOG = BLOCKS.register("sepulcher_yew_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_SEPULCHER_YEW_LOG = BLOCKS.register("stripped_sepulcher_yew_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SEPULCHER_YEW_WOOD = BLOCKS.register("sepulcher_yew_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_SEPULCHER_YEW_WOOD = BLOCKS.register("stripped_sepulcher_yew_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SEPULCHER_YEW_PLANKS = BLOCKS.register("sepulcher_yew_planks",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SEPULCHER_YEW_STAIRS = BLOCKS.register("sepulcher_yew_stairs",
            name -> new StairBlock(ModBlocks.SEPULCHER_YEW_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SEPULCHER_YEW_SLAB = BLOCKS.register("sepulcher_yew_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SEPULCHER_YEW_VERTICAL_SLAB = BLOCKS.register("sepulcher_yew_vertical_slab",
            name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SEPULCHER_YEW_FENCE = BLOCKS.register("sepulcher_YEW_fence".toLowerCase(),
            name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SEPULCHER_YEW_FENCE_GATE = BLOCKS.register("sepulcher_yew_fence_gate",
            name -> new FenceGateBlock(WoodType.PALE_OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SEPULCHER_YEW_DOOR = BLOCKS.register("sepulcher_yew_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.PALE_OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SEPULCHER_YEW_TRAPDOOR = BLOCKS.register("sepulcher_yew_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.PALE_OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SEPULCHER_YEW_BUTTON = BLOCKS.register("sepulcher_yew_button",
            name -> new ButtonBlock(BlockSetType.PALE_OAK, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SEPULCHER_YEW_PRESSURE_PLATE = BLOCKS.register("sepulcher_yew_pressure_plate",
            name -> new PressurePlateBlock(BlockSetType.PALE_OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SEPULCHER_YEW_CHEST = BLOCKS.register("sepulcher_yew_chest",
            loc -> new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "sepulcher_yew_chest"))).mapColor(MapColor.QUARTZ).destroyTime(2.5f).sound(SoundType.WOOD),
                    "sepulcher_yew"));
    public static final RegistrySupplier<Block> SEPULCHER_YEW_BARREL = BLOCKS.register("sepulcher_yew_barrel",
            name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SEPULCHER_YEW_LEAVES = BLOCKS.register("sepulcher_yew_leaves",
            name -> new ddraig.net.entropica.block.trees.SepulcherYewLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> SEPULCHER_YEW_SAPLING = BLOCKS.register("sepulcher_yew_sapling",
            name -> new net.minecraft.world.level.block.SaplingBlock(SEPULCHER_YEW_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_SEPULCHER_YEW_SAPLING = BLOCKS.register("potted_sepulcher_yew_sapling",
            name -> new FlowerPotBlock(ModBlocks.SEPULCHER_YEW_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_PALE_OAK_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #12/18: AURORAL PRISM-MAPLE (18 BLOCKS + POTTED SAPLING)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower AURORAL_MAPLE_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_auroral_maple",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "great_flame_auroral_maple"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "flame_auroral_maple"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> AURORAL_MAPLE_LOG = BLOCKS.register("auroral_maple_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).destroyTime(2.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_AURORAL_MAPLE_LOG = BLOCKS.register("stripped_auroral_maple_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_PINK).destroyTime(2.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AURORAL_MAPLE_WOOD = BLOCKS.register("auroral_maple_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.QUARTZ).destroyTime(2.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_AURORAL_MAPLE_WOOD = BLOCKS.register("stripped_auroral_maple_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_PINK).destroyTime(2.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AURORAL_MAPLE_PLANKS = BLOCKS.register("auroral_maple_planks",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_PINK).strength(2.0f, 3.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AURORAL_MAPLE_STAIRS = BLOCKS.register("auroral_maple_stairs",
            name -> new StairBlock(ModBlocks.AURORAL_MAPLE_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_PINK).strength(2.0f, 3.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AURORAL_MAPLE_SLAB = BLOCKS.register("auroral_maple_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_PINK).strength(2.0f, 3.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AURORAL_MAPLE_VERTICAL_SLAB = BLOCKS.register("auroral_maple_vertical_slab",
            name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_PINK).strength(2.0f, 3.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AURORAL_MAPLE_FENCE = BLOCKS.register("auroral_maple_fence",
            name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_PINK).strength(2.0f, 3.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AURORAL_MAPLE_FENCE_GATE = BLOCKS.register("auroral_maple_fence_gate",
            name -> new FenceGateBlock(WoodType.CHERRY, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_PINK).strength(2.0f, 3.0f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AURORAL_MAPLE_DOOR = BLOCKS.register("auroral_maple_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.CHERRY, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_PINK).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AURORAL_MAPLE_TRAPDOOR = BLOCKS.register("auroral_maple_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.CHERRY, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_PINK).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AURORAL_MAPLE_BUTTON = BLOCKS.register("auroral_maple_button",
            name -> new ButtonBlock(BlockSetType.CHERRY, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_PINK).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AURORAL_MAPLE_PRESSURE_PLATE = BLOCKS.register("auroral_maple_pressure_plate",
            name -> new PressurePlateBlock(BlockSetType.CHERRY, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_PINK).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AURORAL_MAPLE_CHEST = BLOCKS.register("auroral_maple_chest",
            loc -> new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "auroral_maple_chest"))).mapColor(MapColor.TERRACOTTA_PINK).destroyTime(2.5f).sound(SoundType.CHERRY_WOOD),
                    "auroral_maple"));
    public static final RegistrySupplier<Block> AURORAL_MAPLE_BARREL = BLOCKS.register("auroral_maple_barrel",
            name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_PINK).destroyTime(2.5f).sound(SoundType.CHERRY_WOOD)));
    public static final RegistrySupplier<Block> AURORAL_MAPLE_LEAVES = BLOCKS.register("auroral_maple_leaves",
            name -> new ddraig.net.entropica.block.trees.AuroralMapleLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WARPED_NYLIUM).destroyTime(0.2f).sound(SoundType.CHERRY_LEAVES).lightLevel(s -> 2).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> AURORAL_MAPLE_SAPLING = BLOCKS.register("auroral_maple_sapling",
            name -> new net.minecraft.world.level.block.SaplingBlock(AURORAL_MAPLE_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WARPED_NYLIUM).noCollision().randomTicks().instabreak().sound(SoundType.CHERRY_SAPLING).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_AURORAL_MAPLE_SAPLING = BLOCKS.register("potted_auroral_maple_sapling",
            name -> new FlowerPotBlock(ModBlocks.AURORAL_MAPLE_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_CHERRY_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #13/18: ECLIPSE EBONY (18 BLOCKS + POTTED SAPLING)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower ECLIPSE_EBONY_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_eclipse_ebony",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "umbrella_eclipse_ebony"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "forest_eclipse_ebony"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> ECLIPSE_EBONY_LOG = BLOCKS.register("eclipse_ebony_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_ECLIPSE_EBONY_LOG = BLOCKS.register("stripped_eclipse_ebony_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_BROWN).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ECLIPSE_EBONY_WOOD = BLOCKS.register("eclipse_ebony_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_ECLIPSE_EBONY_WOOD = BLOCKS.register("stripped_eclipse_ebony_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_BROWN).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ECLIPSE_EBONY_PLANKS = BLOCKS.register("eclipse_ebony_planks",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_BROWN).strength(2.5f, 3.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ECLIPSE_EBONY_STAIRS = BLOCKS.register("eclipse_ebony_stairs",
            name -> new StairBlock(ModBlocks.ECLIPSE_EBONY_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_BROWN).strength(2.5f, 3.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ECLIPSE_EBONY_SLAB = BLOCKS.register("eclipse_ebony_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_BROWN).strength(2.5f, 3.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ECLIPSE_EBONY_VERTICAL_SLAB = BLOCKS.register("eclipse_ebony_vertical_slab",
            name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_BROWN).strength(2.5f, 3.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ECLIPSE_EBONY_FENCE = BLOCKS.register("eclipse_ebony_fence",
            name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_BROWN).strength(2.5f, 3.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ECLIPSE_EBONY_FENCE_GATE = BLOCKS.register("eclipse_ebony_fence_gate",
            name -> new FenceGateBlock(WoodType.DARK_OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_BROWN).strength(2.5f, 3.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ECLIPSE_EBONY_DOOR = BLOCKS.register("eclipse_ebony_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.DARK_OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_BROWN).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ECLIPSE_EBONY_TRAPDOOR = BLOCKS.register("eclipse_ebony_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.DARK_OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_BROWN).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ECLIPSE_EBONY_BUTTON = BLOCKS.register("eclipse_ebony_button",
            name -> new ButtonBlock(BlockSetType.DARK_OAK, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_BROWN).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ECLIPSE_EBONY_PRESSURE_PLATE = BLOCKS.register("eclipse_ebony_pressure_plate",
            name -> new PressurePlateBlock(BlockSetType.DARK_OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_BROWN).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ECLIPSE_EBONY_CHEST = BLOCKS.register("eclipse_ebony_chest",
            loc -> new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "eclipse_ebony_chest"))).mapColor(MapColor.TERRACOTTA_BROWN).destroyTime(2.5f).sound(SoundType.WOOD),
                    "eclipse_ebony"));
    public static final RegistrySupplier<Block> ECLIPSE_EBONY_BARREL = BLOCKS.register("eclipse_ebony_barrel",
            name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_BROWN).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ECLIPSE_EBONY_LEAVES = BLOCKS.register("eclipse_ebony_leaves",
            name -> new ddraig.net.entropica.block.trees.EclipseEbonyLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> ECLIPSE_EBONY_SAPLING = BLOCKS.register("eclipse_ebony_sapling",
            name -> new net.minecraft.world.level.block.SaplingBlock(ECLIPSE_EBONY_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_ECLIPSE_EBONY_SAPLING = BLOCKS.register("potted_eclipse_ebony_sapling",
            name -> new FlowerPotBlock(ModBlocks.ECLIPSE_EBONY_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_DARK_OAK_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #14/18: ZEPHYR WHISPER-ASH (18 BLOCKS + POTTED SAPLING)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower ZEPHYR_ASH_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_zephyr_ash",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "great_wind_streaming_zephyr_ash"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "wind_streaming_zephyr_ash"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> ZEPHYR_ASH_LOG = BLOCKS.register("zephyr_ash_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_ZEPHYR_ASH_LOG = BLOCKS.register("stripped_zephyr_ash_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ZEPHYR_ASH_WOOD = BLOCKS.register("zephyr_ash_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_ZEPHYR_ASH_WOOD = BLOCKS.register("stripped_zephyr_ash_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ZEPHYR_ASH_PLANKS = BLOCKS.register("zephyr_ash_planks",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ZEPHYR_ASH_STAIRS = BLOCKS.register("zephyr_ash_stairs",
            name -> new StairBlock(ModBlocks.ZEPHYR_ASH_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ZEPHYR_ASH_SLAB = BLOCKS.register("zephyr_ash_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ZEPHYR_ASH_VERTICAL_SLAB = BLOCKS.register("zephyr_ash_vertical_slab",
            name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ZEPHYR_ASH_FENCE = BLOCKS.register("zephyr_ash_fence",
            name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ZEPHYR_ASH_FENCE_GATE = BLOCKS.register("zephyr_ash_fence_gate",
            name -> new FenceGateBlock(WoodType.BIRCH, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ZEPHYR_ASH_DOOR = BLOCKS.register("zephyr_ash_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.BIRCH, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ZEPHYR_ASH_TRAPDOOR = BLOCKS.register("zephyr_ash_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.BIRCH, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ZEPHYR_ASH_BUTTON = BLOCKS.register("zephyr_ash_button",
            name -> new ButtonBlock(BlockSetType.BIRCH, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ZEPHYR_ASH_PRESSURE_PLATE = BLOCKS.register("zephyr_ash_pressure_plate",
            name -> new PressurePlateBlock(BlockSetType.BIRCH, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ZEPHYR_ASH_CHEST = BLOCKS.register("zephyr_ash_chest",
            loc -> new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "zephyr_ash_chest"))).mapColor(MapColor.SAND).destroyTime(2.5f).sound(SoundType.WOOD),
                    "zephyr_ash"));
    public static final RegistrySupplier<Block> ZEPHYR_ASH_BARREL = BLOCKS.register("zephyr_ash_barrel",
            name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ZEPHYR_ASH_LEAVES = BLOCKS.register("zephyr_ash_leaves",
            name -> new ddraig.net.entropica.block.trees.ZephyrAshLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> ZEPHYR_ASH_SAPLING = BLOCKS.register("zephyr_ash_sapling",
            name -> new net.minecraft.world.level.block.SaplingBlock(ZEPHYR_ASH_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_ZEPHYR_ASH_SAPLING = BLOCKS.register("potted_zephyr_ash_sapling",
            name -> new FlowerPotBlock(ModBlocks.ZEPHYR_ASH_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_BIRCH_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #15/18: LAGOON BANYAN (18 BLOCKS + POTTED SAPLING)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower LAGOON_BANYAN_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_lagoon_banyan",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "great_walk_through_lagoon_banyan"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "walk_through_lagoon_banyan"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> LAGOON_BANYAN_LOG = BLOCKS.register("lagoon_banyan_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PODZOL).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_LAGOON_BANYAN_LOG = BLOCKS.register("stripped_lagoon_banyan_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> LAGOON_BANYAN_WOOD = BLOCKS.register("lagoon_banyan_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PODZOL).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_LAGOON_BANYAN_WOOD = BLOCKS.register("stripped_lagoon_banyan_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).destroyTime(2.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> LAGOON_BANYAN_PLANKS = BLOCKS.register("lagoon_banyan_planks",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> LAGOON_BANYAN_STAIRS = BLOCKS.register("lagoon_banyan_stairs",
            name -> new StairBlock(ModBlocks.LAGOON_BANYAN_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> LAGOON_BANYAN_SLAB = BLOCKS.register("lagoon_banyan_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> LAGOON_BANYAN_VERTICAL_SLAB = BLOCKS.register("lagoon_banyan_vertical_slab",
            name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> LAGOON_BANYAN_FENCE = BLOCKS.register("lagoon_banyan_fence",
            name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> LAGOON_BANYAN_FENCE_GATE = BLOCKS.register("lagoon_banyan_fence_gate",
            name -> new FenceGateBlock(WoodType.MANGROVE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> LAGOON_BANYAN_DOOR = BLOCKS.register("lagoon_banyan_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.MANGROVE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> LAGOON_BANYAN_TRAPDOOR = BLOCKS.register("lagoon_banyan_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.MANGROVE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> LAGOON_BANYAN_BUTTON = BLOCKS.register("lagoon_banyan_button",
            name -> new ButtonBlock(BlockSetType.MANGROVE, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> LAGOON_BANYAN_PRESSURE_PLATE = BLOCKS.register("lagoon_banyan_pressure_plate",
            name -> new PressurePlateBlock(BlockSetType.MANGROVE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> LAGOON_BANYAN_CHEST = BLOCKS.register("lagoon_banyan_chest",
            loc -> new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "lagoon_banyan_chest"))).mapColor(MapColor.TERRACOTTA_RED).destroyTime(2.5f).sound(SoundType.WOOD),
                    "lagoon_banyan"));
    public static final RegistrySupplier<Block> LAGOON_BANYAN_BARREL = BLOCKS.register("lagoon_banyan_barrel",
            name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> LAGOON_BANYAN_LEAVES = BLOCKS.register("lagoon_banyan_leaves",
            name -> new ddraig.net.entropica.block.trees.LagoonBanyanLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.EMERALD).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> LAGOON_BANYAN_SAPLING = BLOCKS.register("lagoon_banyan_sapling",
            name -> new net.minecraft.world.level.block.SaplingBlock(LAGOON_BANYAN_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.EMERALD).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_LAGOON_BANYAN_SAPLING = BLOCKS.register("potted_lagoon_banyan_sapling",
            name -> new FlowerPotBlock(ModBlocks.LAGOON_BANYAN_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_JUNGLE_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #16/18: OASIS FAN-PALM (18 BLOCKS + POTTED SAPLING)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower OASIS_PALM_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_oasis_palm",
                    0.35F,
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "royal_date_oasis_palm"))),
                    java.util.Optional.empty(),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "curved_oasis_palm"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "twin_spring_oasis_palm"))),
                    java.util.Optional.empty(),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> OASIS_PALM_LOG = BLOCKS.register("oasis_palm_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).destroyTime(2.0f).sound(SoundType.BAMBOO_WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_OASIS_PALM_LOG = BLOCKS.register("stripped_oasis_palm_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).destroyTime(2.0f).sound(SoundType.BAMBOO_WOOD)));
    public static final RegistrySupplier<Block> OASIS_PALM_WOOD = BLOCKS.register("oasis_palm_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).destroyTime(2.0f).sound(SoundType.BAMBOO_WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_OASIS_PALM_WOOD = BLOCKS.register("stripped_oasis_palm_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).destroyTime(2.0f).sound(SoundType.BAMBOO_WOOD)));
    public static final RegistrySupplier<Block> OASIS_PALM_PLANKS = BLOCKS.register("oasis_palm_planks",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.BAMBOO_WOOD)));
    public static final RegistrySupplier<Block> OASIS_PALM_STAIRS = BLOCKS.register("oasis_palm_stairs",
            name -> new StairBlock(ModBlocks.OASIS_PALM_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.BAMBOO_WOOD)));
    public static final RegistrySupplier<Block> OASIS_PALM_SLAB = BLOCKS.register("oasis_palm_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.BAMBOO_WOOD)));
    public static final RegistrySupplier<Block> OASIS_PALM_VERTICAL_SLAB = BLOCKS.register("oasis_palm_vertical_slab",
            name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.BAMBOO_WOOD)));
    public static final RegistrySupplier<Block> OASIS_PALM_FENCE = BLOCKS.register("oasis_palm_fence",
            name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.BAMBOO_WOOD)));
    public static final RegistrySupplier<Block> OASIS_PALM_FENCE_GATE = BLOCKS.register("oasis_palm_fence_gate",
            name -> new FenceGateBlock(WoodType.BAMBOO, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(2.0f, 3.0f).sound(SoundType.BAMBOO_WOOD)));
    public static final RegistrySupplier<Block> OASIS_PALM_DOOR = BLOCKS.register("oasis_palm_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.BAMBOO, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.BAMBOO_WOOD)));
    public static final RegistrySupplier<Block> OASIS_PALM_TRAPDOOR = BLOCKS.register("oasis_palm_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.BAMBOO, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.BAMBOO_WOOD)));
    public static final RegistrySupplier<Block> OASIS_PALM_BUTTON = BLOCKS.register("oasis_palm_button",
            name -> new ButtonBlock(BlockSetType.BAMBOO, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.BAMBOO_WOOD)));
    public static final RegistrySupplier<Block> OASIS_PALM_PRESSURE_PLATE = BLOCKS.register("oasis_palm_pressure_plate",
            name -> new PressurePlateBlock(BlockSetType.BAMBOO, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.BAMBOO_WOOD)));
    public static final RegistrySupplier<Block> OASIS_PALM_CHEST = BLOCKS.register("oasis_palm_chest",
            loc -> new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "oasis_palm_chest"))).mapColor(MapColor.SAND).destroyTime(2.5f).sound(SoundType.BAMBOO_WOOD),
                    "oasis_palm"));
    public static final RegistrySupplier<Block> OASIS_PALM_BARREL = BLOCKS.register("oasis_palm_barrel",
            name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.SAND).destroyTime(2.5f).sound(SoundType.BAMBOO_WOOD)));
    public static final RegistrySupplier<Block> OASIS_PALM_LEAVES = BLOCKS.register("oasis_palm_leaves",
            name -> new ddraig.net.entropica.block.trees.OasisPalmLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> OASIS_PALM_SAPLING = BLOCKS.register("oasis_palm_sapling",
            name -> new net.minecraft.world.level.block.SaplingBlock(OASIS_PALM_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_OASIS_PALM_SAPLING = BLOCKS.register("potted_oasis_palm_sapling",
            name -> new FlowerPotBlock(ModBlocks.OASIS_PALM_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_JUNGLE_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #17/18: CANYON MESQUITE (18 BLOCKS + POTTED SAPLING)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower CANYON_MESQUITE_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_canyon_mesquite",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "great_arroyo_umbrella_canyon_mesquite"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "arroyo_umbrella_canyon_mesquite"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> CANYON_MESQUITE_LOG = BLOCKS.register("canyon_mesquite_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.STONE).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_CANYON_MESQUITE_LOG = BLOCKS.register("stripped_canyon_mesquite_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CANYON_MESQUITE_WOOD = BLOCKS.register("canyon_mesquite_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.STONE).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_CANYON_MESQUITE_WOOD = BLOCKS.register("stripped_canyon_mesquite_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CANYON_MESQUITE_PLANKS = BLOCKS.register("canyon_mesquite_planks",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).strength(2.5f, 3.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CANYON_MESQUITE_STAIRS = BLOCKS.register("canyon_mesquite_stairs",
            name -> new StairBlock(ModBlocks.CANYON_MESQUITE_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).strength(2.5f, 3.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CANYON_MESQUITE_SLAB = BLOCKS.register("canyon_mesquite_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).strength(2.5f, 3.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CANYON_MESQUITE_VERTICAL_SLAB = BLOCKS.register("canyon_mesquite_vertical_slab",
            name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).strength(2.5f, 3.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CANYON_MESQUITE_FENCE = BLOCKS.register("canyon_mesquite_fence",
            name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).strength(2.5f, 3.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CANYON_MESQUITE_FENCE_GATE = BLOCKS.register("canyon_mesquite_fence_gate",
            name -> new FenceGateBlock(WoodType.ACACIA, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).strength(2.5f, 3.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CANYON_MESQUITE_DOOR = BLOCKS.register("canyon_mesquite_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.ACACIA, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CANYON_MESQUITE_TRAPDOOR = BLOCKS.register("canyon_mesquite_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.ACACIA, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CANYON_MESQUITE_BUTTON = BLOCKS.register("canyon_mesquite_button",
            name -> new ButtonBlock(BlockSetType.ACACIA, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CANYON_MESQUITE_PRESSURE_PLATE = BLOCKS.register("canyon_mesquite_pressure_plate",
            name -> new PressurePlateBlock(BlockSetType.ACACIA, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CANYON_MESQUITE_CHEST = BLOCKS.register("canyon_mesquite_chest",
            loc -> new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "canyon_mesquite_chest"))).mapColor(MapColor.TERRACOTTA_RED).destroyTime(2.5f).sound(SoundType.WOOD),
                    "canyon_mesquite"));
    public static final RegistrySupplier<Block> CANYON_MESQUITE_BARREL = BLOCKS.register("canyon_mesquite_barrel",
            name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.TERRACOTTA_RED).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CANYON_MESQUITE_LEAVES = BLOCKS.register("canyon_mesquite_leaves",
            name -> new ddraig.net.entropica.block.trees.CanyonMesquiteLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> CANYON_MESQUITE_SAPLING = BLOCKS.register("canyon_mesquite_sapling",
            name -> new net.minecraft.world.level.block.SaplingBlock(CANYON_MESQUITE_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_CANYON_MESQUITE_SAPLING = BLOCKS.register("potted_canyon_mesquite_sapling",
            name -> new FlowerPotBlock(ModBlocks.CANYON_MESQUITE_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_ACACIA_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #18/18: SOULFIRE CHAR-ASH (18 BLOCKS + POTTED SAPLING)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower SOULFIRE_ASH_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_soulfire_ash",
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "caldera_soulfire_ash"))),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "candelabra_soulfire_ash"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> SOULFIRE_ASH_LOG = BLOCKS.register("soulfire_ash_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).destroyTime(2.5f).sound(SoundType.NETHER_WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_SOULFIRE_ASH_LOG = BLOCKS.register("stripped_soulfire_ash_log",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).destroyTime(2.5f).sound(SoundType.NETHER_WOOD)));
    public static final RegistrySupplier<Block> SOULFIRE_ASH_WOOD = BLOCKS.register("soulfire_ash_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLACK).destroyTime(2.5f).sound(SoundType.NETHER_WOOD)));
    public static final RegistrySupplier<Block> STRIPPED_SOULFIRE_ASH_WOOD = BLOCKS.register("stripped_soulfire_ash_wood",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).destroyTime(2.5f).sound(SoundType.NETHER_WOOD)));
    public static final RegistrySupplier<Block> SOULFIRE_ASH_PLANKS = BLOCKS.register("soulfire_ash_planks",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).strength(2.5f, 3.5f).sound(SoundType.NETHER_WOOD)));
    public static final RegistrySupplier<Block> SOULFIRE_ASH_STAIRS = BLOCKS.register("soulfire_ash_stairs",
            name -> new StairBlock(ModBlocks.SOULFIRE_ASH_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).strength(2.5f, 3.5f).sound(SoundType.NETHER_WOOD)));
    public static final RegistrySupplier<Block> SOULFIRE_ASH_SLAB = BLOCKS.register("soulfire_ash_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).strength(2.5f, 3.5f).sound(SoundType.NETHER_WOOD)));
    public static final RegistrySupplier<Block> SOULFIRE_ASH_VERTICAL_SLAB = BLOCKS.register("soulfire_ash_vertical_slab",
            name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).strength(2.5f, 3.5f).sound(SoundType.NETHER_WOOD)));
    public static final RegistrySupplier<Block> SOULFIRE_ASH_FENCE = BLOCKS.register("soulfire_ash_fence",
            name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).strength(2.5f, 3.5f).sound(SoundType.NETHER_WOOD)));
    public static final RegistrySupplier<Block> SOULFIRE_ASH_FENCE_GATE = BLOCKS.register("soulfire_ash_fence_gate",
            name -> new FenceGateBlock(WoodType.WARPED, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).strength(2.5f, 3.5f).sound(SoundType.NETHER_WOOD)));
    public static final RegistrySupplier<Block> SOULFIRE_ASH_DOOR = BLOCKS.register("soulfire_ash_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.WARPED, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.NETHER_WOOD)));
    public static final RegistrySupplier<Block> SOULFIRE_ASH_TRAPDOOR = BLOCKS.register("soulfire_ash_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.WARPED, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.NETHER_WOOD)));
    public static final RegistrySupplier<Block> SOULFIRE_ASH_BUTTON = BLOCKS.register("soulfire_ash_button",
            name -> new ButtonBlock(BlockSetType.WARPED, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.NETHER_WOOD)));
    public static final RegistrySupplier<Block> SOULFIRE_ASH_PRESSURE_PLATE = BLOCKS.register("soulfire_ash_pressure_plate",
            name -> new PressurePlateBlock(BlockSetType.WARPED, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.NETHER_WOOD)));
    public static final RegistrySupplier<Block> SOULFIRE_ASH_CHEST = BLOCKS.register("soulfire_ash_chest",
            loc -> new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "soulfire_ash_chest"))).mapColor(MapColor.COLOR_BLUE).destroyTime(2.5f).sound(SoundType.NETHER_WOOD),
                    "soulfire_ash"));
    public static final RegistrySupplier<Block> SOULFIRE_ASH_BARREL = BLOCKS.register("soulfire_ash_barrel",
            name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).destroyTime(2.5f).sound(SoundType.NETHER_WOOD)));
    public static final RegistrySupplier<Block> SOULFIRE_ASH_LEAVES = BLOCKS.register("soulfire_ash_leaves",
            name -> new ddraig.net.entropica.block.trees.SoulfireAshLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).destroyTime(0.2f).sound(SoundType.WART_BLOCK).lightLevel(s -> 3).noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
    public static final RegistrySupplier<Block> SOULFIRE_ASH_SAPLING = BLOCKS.register("soulfire_ash_sapling",
            name -> new ddraig.net.entropica.block.trees.SoulfireAshSaplingBlock(SOULFIRE_ASH_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).noCollision().randomTicks().instabreak().lightLevel(s -> 3).sound(SoundType.FUNGUS).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_SOULFIRE_ASH_SAPLING = BLOCKS.register("potted_soulfire_ash_sapling",
            name -> new FlowerPotBlock(ModBlocks.SOULFIRE_ASH_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_WARPED_FUNGUS).setId(ResourceKey.create(Registries.BLOCK, name))));

    // ==========================================
    // BIOME 31: 3.31 AMBER PINE-VALE BLOCKS & FLORA (PURE OASIS + TAIGA, 0 SEDGE, 0 NEW LANTERN)
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome31.ResinousPineDuffBlock> RESINOUS_PINE_DUFF = BLOCKS.register("resinous_pine_duff",
            name -> new ddraig.net.entropica.block.biome31.ResinousPineDuffBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.PODZOL)
                    .strength(0.6f)
                    .randomTicks()
                    .sound(SoundType.ROOTED_DIRT)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome31.SeepingPinePitchBlock> SEEPING_PINE_PITCH = BLOCKS.register("seeping_pine_pitch",
            name -> new ddraig.net.entropica.block.biome31.SeepingPinePitchBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(1.2f, 2.5f)
                    .speedFactor(0.85f)
                    .lightLevel(s -> 3)
                    .sound(SoundType.HONEY_BLOCK)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome31.AmberSundewBlock> AMBER_SUNDEW = BLOCKS.register("amber_sundew",
            name -> new ddraig.net.entropica.block.biome31.AmberSundewBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 4)
                    .sound(SoundType.GRASS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_AMBER_SUNDEW = BLOCKS.register("potted_amber_sundew",
            name -> new FlowerPotBlock(ModBlocks.AMBER_SUNDEW.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_DANDELION)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 4)));

    // ==========================================
    // BIOME 32: 3.32 DUST-SCOURED ALPINE BLOCKS (PURE DUST + AEGIS, 0 NEW FLORA/LANTERN)
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome32.WindScouredLoessBlock> WIND_SCOURED_LOESS = BLOCKS.register("wind_scoured_loess",
            name -> new ddraig.net.entropica.block.biome32.WindScouredLoessBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.SAND)
                    .strength(0.8f, 2.0f)
                    .sound(SoundType.PACKED_MUD)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome32.AbrasiveGritDriftBlock> ABRASIVE_GRIT_DRIFT = BLOCKS.register("abrasive_grit_drift",
            name -> new ddraig.net.entropica.block.biome32.AbrasiveGritDriftBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(0.9f, 2.0f)
                    .lightLevel(s -> 2)
                    .sound(SoundType.GRAVEL)));

    // ==========================================
    // BIOME 33: 3.33 BLOOD-STONE RIDGES & SHARED SANGUINE FLORA
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome33.SanguineStoneBlock> SANGUINE_STONE = BLOCKS.register("sanguine_stone",
            name -> new ddraig.net.entropica.block.biome33.SanguineStoneBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.TERRACOTTA_RED)
                    .requiresCorrectToolForDrops()
                    .strength(1.6f, 6.0f)
                    .sound(SoundType.CALCITE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome33.CrimsonRidgeMossBlock> CRIMSON_RIDGE_MOSS = BLOCKS.register("crimson_ridge_moss",
            name -> new ddraig.net.entropica.block.biome33.CrimsonRidgeMossBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.CRIMSON_NYLIUM)
                    .strength(0.5f)
                    .randomTicks()
                    .lightLevel(s -> 2)
                    .sound(SoundType.MOSS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.TallSanguineLilyBlock> TALL_SANGUINE_LILY = BLOCKS.register("tall_sanguine_lily",
            name -> new ddraig.net.entropica.block.TallSanguineLilyBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_RED)
                    .instabreak()
                    .lightLevel(s -> 6)
                    .sound(SoundType.LILY_PAD)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome33.SanguineChaliceBloomBlock> SANGUINE_CHALICE_BLOOM = BLOCKS.register("sanguine_chalice_bloom",
            name -> new ddraig.net.entropica.block.biome33.SanguineChaliceBloomBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_RED)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 5)
                    .sound(SoundType.GRASS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_SANGUINE_CHALICE_BLOOM = BLOCKS.register("potted_sanguine_chalice_bloom",
            name -> new FlowerPotBlock(ModBlocks.SANGUINE_CHALICE_BLOOM.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 5)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome33.CrimsonVeinFernBlock> CRIMSON_VEIN_FERN = BLOCKS.register("crimson_vein_fern",
            name -> new ddraig.net.entropica.block.biome33.CrimsonVeinFernBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.CRIMSON_HYPHAE)
                    .noCollision()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_CRIMSON_VEIN_FERN = BLOCKS.register("potted_crimson_vein_fern",
            name -> new FlowerPotBlock(ModBlocks.CRIMSON_VEIN_FERN.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome33.SanguineCliffTendrilBlock> SANGUINE_CLIFF_TENDRIL = BLOCKS.register("sanguine_cliff_tendril",
            name -> new ddraig.net.entropica.block.biome33.SanguineCliffTendrilBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_RED)
                    .noCollision()
                    .randomTicks()
                    .instabreak()
                    .lightLevel(s -> s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.BERRIES) ? 6 : 0)
                    .sound(SoundType.CAVE_VINES)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome33.SanguineCliffTendrilPlantBlock> SANGUINE_CLIFF_TENDRIL_PLANT = BLOCKS.register("sanguine_cliff_tendril_plant",
            name -> new ddraig.net.entropica.block.biome33.SanguineCliffTendrilPlantBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_RED)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.BERRIES) ? 6 : 0)
                    .sound(SoundType.CAVE_VINES)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome33.HematiteSpurgeBlock> HEMATITE_SPURGE = BLOCKS.register("hematite_spurge",
            name -> new ddraig.net.entropica.block.biome33.HematiteSpurgeBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_RED)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 2)
                    .sound(SoundType.GRASS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_HEMATITE_SPURGE = BLOCKS.register("potted_hematite_spurge",
            name -> new FlowerPotBlock(ModBlocks.HEMATITE_SPURGE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 2)));

    // ==========================================
    // BIOME 34: 3.34 ASTRAL VALLEYS & SHARED ASTRAL/TAIGA FLORA
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome34.StarSparkleGrassBlock> STAR_SPARKLE_GRASS_BLOCK = BLOCKS.register("star_sparkle_grass_block",
            name -> new ddraig.net.entropica.block.biome34.StarSparkleGrassBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(0.6f)
                    .randomTicks()
                    .lightLevel(s -> 3)
                    .sound(SoundType.GRASS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome34.StarlitTaigaLoamBlock> STARLIT_TAIGA_LOAM = BLOCKS.register("starlit_taiga_loam",
            name -> new ddraig.net.entropica.block.biome34.StarlitTaigaLoamBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.PODZOL)
                    .strength(0.65f)
                    .lightLevel(s -> 1)
                    .sound(SoundType.ROOTED_DIRT)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome34.AstralLupineBlock> ASTRAL_LUPINE = BLOCKS.register("astral_lupine",
            name -> new ddraig.net.entropica.block.biome34.AstralLupineBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 6)
                    .sound(SoundType.GRASS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_ASTRAL_LUPINE = BLOCKS.register("potted_astral_lupine",
            name -> new FlowerPotBlock(ModBlocks.ASTRAL_LUPINE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 6)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome34.SilverStarFernBlock> SILVER_STAR_FERN = BLOCKS.register("silver_star_fern",
            name -> new ddraig.net.entropica.block.biome34.SilverStarFernBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 2)
                    .sound(SoundType.GRASS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_SILVER_STAR_FERN = BLOCKS.register("potted_silver_star_fern",
            name -> new FlowerPotBlock(ModBlocks.SILVER_STAR_FERN.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 2)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome34.StarDewBeardMossBlock> STAR_DEW_BEARD_MOSS = BLOCKS.register("star_dew_beard_moss",
            name -> new ddraig.net.entropica.block.biome34.StarDewBeardMossBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollision()
                    .randomTicks()
                    .instabreak()
                    .lightLevel(s -> s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.BERRIES) ? 7 : 2)
                    .sound(SoundType.CAVE_VINES)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome34.StarDewBeardMossPlantBlock> STAR_DEW_BEARD_MOSS_PLANT = BLOCKS.register("star_dew_beard_moss_plant",
            name -> new ddraig.net.entropica.block.biome34.StarDewBeardMossPlantBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.BERRIES) ? 7 : 2)
                    .sound(SoundType.CAVE_VINES)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    // ==========================================
    // CLASSIC 10 WOOD SUITES COMPLETION: DOORS, TRAPDOORS & POTTED SAPLINGS
    // ==========================================
    public static final RegistrySupplier<Block> RUBBER_DOOR = BLOCKS.register("rubber_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.JUNGLE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> RUBBER_TRAPDOOR = BLOCKS.register("rubber_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.JUNGLE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> POTTED_RUBBER_SAPLING = BLOCKS.register("potted_rubber_sapling",
            name -> new FlowerPotBlock(ModBlocks.RUBBER_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_JUNGLE_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    public static final RegistrySupplier<Block> ASTRAL_VEIL_WILLOW_DOOR = BLOCKS.register("astral_veil_willow_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_VEIL_WILLOW_TRAPDOOR = BLOCKS.register("astral_veil_willow_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> POTTED_ASTRAL_VEIL_WILLOW_SAPLING = BLOCKS.register("potted_astral_veil_willow_sapling",
            name -> new FlowerPotBlock(ModBlocks.ASTRAL_VEIL_WILLOW_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_OAK_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    public static final RegistrySupplier<Block> VOID_BLIGHT_MANGROVE_DOOR = BLOCKS.register("void_blight_mangrove_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.MANGROVE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> VOID_BLIGHT_MANGROVE_TRAPDOOR = BLOCKS.register("void_blight_mangrove_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.MANGROVE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_MAGENTA).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> POTTED_VOID_BLIGHT_MANGROVE_SAPLING = BLOCKS.register("potted_void_blight_mangrove_sapling",
            name -> new FlowerPotBlock(ModBlocks.VOID_BLIGHT_MANGROVE_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_MANGROVE_PROPAGULE).setId(ResourceKey.create(Registries.BLOCK, name))));

    public static final RegistrySupplier<Block> SILVER_PINE_DOOR = BLOCKS.register("silver_pine_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SILVER_PINE_TRAPDOOR = BLOCKS.register("silver_pine_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));

    public static final RegistrySupplier<Block> AMBER_DOOR = BLOCKS.register("amber_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> AMBER_TRAPDOOR = BLOCKS.register("amber_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> POTTED_AMBER_SAPLING = BLOCKS.register("potted_amber_sapling",
            name -> new FlowerPotBlock(ModBlocks.AMBER_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_OAK_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    public static final RegistrySupplier<Block> PYRE_ASH_CEDAR_DOOR = BLOCKS.register("pyre_ash_cedar_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.CRIMSON, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> PYRE_ASH_CEDAR_TRAPDOOR = BLOCKS.register("pyre_ash_cedar_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.CRIMSON, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> POTTED_PYRE_ASH_CEDAR_SAPLING = BLOCKS.register("potted_pyre_ash_cedar_sapling",
            name -> new FlowerPotBlock(ModBlocks.PYRE_ASH_CEDAR_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_CRIMSON_FUNGUS).setId(ResourceKey.create(Registries.BLOCK, name))));

    public static final RegistrySupplier<Block> ABYSSAL_SPORE_CYPRESS_DOOR = BLOCKS.register("abyssal_spore_cypress_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ABYSSAL_SPORE_CYPRESS_TRAPDOOR = BLOCKS.register("abyssal_spore_cypress_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> POTTED_ABYSSAL_SPORE_CYPRESS_SAPLING = BLOCKS.register("potted_abyssal_spore_cypress_sapling",
            name -> new FlowerPotBlock(ModBlocks.ABYSSAL_SPORE_CYPRESS_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_SPRUCE_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    public static final RegistrySupplier<Block> STARLIGHT_AETHER_BIRCH_DOOR = BLOCKS.register("starlight_aether_birch_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.BIRCH, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> STARLIGHT_AETHER_BIRCH_TRAPDOOR = BLOCKS.register("starlight_aether_birch_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.BIRCH, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> POTTED_STARLIGHT_AETHER_BIRCH_SAPLING = BLOCKS.register("potted_starlight_aether_birch_sapling",
            name -> new FlowerPotBlock(ModBlocks.STARLIGHT_AETHER_BIRCH_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_BIRCH_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    public static final RegistrySupplier<Block> BLOOD_ROOT_IRON_OAK_DOOR = BLOCKS.register("blood_root_iron_oak_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.DARK_OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BLOOD_ROOT_IRON_OAK_TRAPDOOR = BLOCKS.register("blood_root_iron_oak_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.DARK_OAK, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> POTTED_BLOOD_ROOT_IRON_OAK_SAPLING = BLOCKS.register("potted_blood_root_iron_oak_sapling",
            name -> new FlowerPotBlock(ModBlocks.BLOOD_ROOT_IRON_OAK_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_DARK_OAK_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    public static final RegistrySupplier<Block> MATERIA_ECHO_DOOR = BLOCKS.register("materia_echo_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.CHERRY, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> MATERIA_ECHO_TRAPDOOR = BLOCKS.register("materia_echo_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.CHERRY, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WOOD).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> POTTED_MATERIA_ECHO_SAPLING = BLOCKS.register("potted_materia_echo_sapling",
            name -> new FlowerPotBlock(ModBlocks.MATERIA_ECHO_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_CHERRY_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name))));

    // ==========================================
    // BIOME 35: 3.35 AURA ALPINE FLORA (F1-F3 — 0 CUSTOM TURF/LOAM)
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome35.AlpineEdelweissBlock> ALPINE_EDELWEISS = BLOCKS.register("alpine_edelweiss",
            name -> new ddraig.net.entropica.block.biome35.AlpineEdelweissBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.SNOW)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 4)
                    .sound(SoundType.GRASS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_ALPINE_EDELWEISS = BLOCKS.register("potted_alpine_edelweiss",
            name -> new FlowerPotBlock(ModBlocks.ALPINE_EDELWEISS.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 4)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome35.AuraWindBellBlock> AURA_WIND_BELL = BLOCKS.register("aura_wind_bell",
            name -> new ddraig.net.entropica.block.biome35.AuraWindBellBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DIAMOND)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 6)
                    .sound(SoundType.AMETHYST)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_AURA_WIND_BELL = BLOCKS.register("potted_aura_wind_bell",
            name -> new FlowerPotBlock(ModBlocks.AURA_WIND_BELL.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 6)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome35.ZephyrRibbonVineBlock> ZEPHYR_RIBBON_VINE = BLOCKS.register("zephyr_ribbon_vine",
            name -> new ddraig.net.entropica.block.biome35.ZephyrRibbonVineBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .noCollision()
                    .randomTicks()
                    .instabreak()
                    .lightLevel(s -> s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.BERRIES) ? 6 : 2)
                    .sound(SoundType.CAVE_VINES)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome35.ZephyrRibbonVinePlantBlock> ZEPHYR_RIBBON_VINE_PLANT = BLOCKS.register("zephyr_ribbon_vine_plant",
            name -> new ddraig.net.entropica.block.biome35.ZephyrRibbonVinePlantBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.BERRIES) ? 6 : 2)
                    .sound(SoundType.CAVE_VINES)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    // ==========================================
    // UNIFIED FLORA COMPLETION: MISSING FLOWER POTS
    // ==========================================
    public static final RegistrySupplier<Block> POTTED_SHIMMERPETAL = BLOCKS.register("potted_shimmerpetal",
            name -> new FlowerPotBlock(ModBlocks.SHIMMERPETAL.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 10)));

    public static final RegistrySupplier<Block> POTTED_AEGIS_ROSE = BLOCKS.register("potted_aegis_rose",
            name -> new FlowerPotBlock(ModBlocks.AEGIS_ROSE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 7)));

    public static final RegistrySupplier<Block> POTTED_SOUL_FLAME_ORCHID = BLOCKS.register("potted_soul_flame_orchid",
            name -> new FlowerPotBlock(ModBlocks.SOUL_FLAME_ORCHID.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 9)));

    public static final RegistrySupplier<Block> POTTED_AURORAL_BUTTERCUP = BLOCKS.register("potted_auroral_buttercup",
            name -> new FlowerPotBlock(ModBlocks.AURORAL_BUTTERCUP.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 7)));

    public static final RegistrySupplier<Block> POTTED_GALE_BLOOM_DANDELION = BLOCKS.register("potted_gale_bloom_dandelion",
            name -> new FlowerPotBlock(ModBlocks.GALE_BLOOM_DANDELION.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_DANDELION)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 4)));

    public static final RegistrySupplier<Block> POTTED_GALE_THISTLE = BLOCKS.register("potted_gale_thistle",
            name -> new FlowerPotBlock(ModBlocks.GALE_THISTLE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_DEAD_BUSH)
                            .setId(ResourceKey.create(Registries.BLOCK, name))));

    public static final RegistrySupplier<Block> POTTED_MIST_VEIL_MARSHMALLOW = BLOCKS.register("potted_mist_veil_marshmallow",
            name -> new FlowerPotBlock(ModBlocks.MIST_VEIL_MARSHMALLOW.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 5)));

    public static final RegistrySupplier<Block> POTTED_PYRE_SPROUT = BLOCKS.register("potted_pyre_sprout",
            name -> new FlowerPotBlock(ModBlocks.PYRE_SPROUT.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 10)));

    // ==========================================
    // BIOME 36: 3.36 COLD ABYSSAL CHASM (OVERWORLD CAVES — PURE ABYSS + TAIGA MATERIA)
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome36.AbyssalChasmMossBlock> ABYSSAL_CHASM_MOSS = BLOCKS.register("abyssal_chasm_moss",
            name -> new ddraig.net.entropica.block.biome36.AbyssalChasmMossBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(0.65F)
                    .randomTicks()
                    .lightLevel(s -> 2)
                    .sound(SoundType.MOSS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome36.DeepSeaSlateBlock> DEEP_SEA_SLATE = BLOCKS.register("deep_sea_slate",
            name -> new ddraig.net.entropica.block.biome36.DeepSeaSlateBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.DEEPSLATE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome36.AbyssalLichenBlock> ABYSSAL_LICHEN = BLOCKS.register("abyssal_lichen",
            name -> new ddraig.net.entropica.block.biome36.AbyssalLichenBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .replaceable()
                    .noCollision()
                    .strength(0.2F)
                    .sound(SoundType.GLOW_LICHEN)
                    .lightLevel(net.minecraft.world.level.block.GlowLichenBlock.emission(8))
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome36.HadalBellAnemoneBlock> HADAL_BELL_ANEMONE = BLOCKS.register("hadal_bell_anemone",
            name -> new ddraig.net.entropica.block.biome36.HadalBellAnemoneBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 7)
                    .sound(SoundType.WET_GRASS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_HADAL_BELL_ANEMONE = BLOCKS.register("potted_hadal_bell_anemone",
            name -> new FlowerPotBlock(ModBlocks.HADAL_BELL_ANEMONE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 7)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome36.AbyssRimeTendrilBlock> ABYSS_RIME_TENDRIL = BLOCKS.register("abyss_rime_tendril",
            name -> new ddraig.net.entropica.block.biome36.AbyssRimeTendrilBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollision()
                    .randomTicks()
                    .instabreak()
                    .lightLevel(s -> s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.BERRIES) ? 7 : 3)
                    .sound(SoundType.CAVE_VINES)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome36.AbyssRimeTendrilPlantBlock> ABYSS_RIME_TENDRIL_PLANT = BLOCKS.register("abyss_rime_tendril_plant",
            name -> new ddraig.net.entropica.block.biome36.AbyssRimeTendrilPlantBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.BERRIES) ? 7 : 3)
                    .sound(SoundType.CAVE_VINES)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    // ==========================================
    // BIOME 37: 4.37 MOSSY MEADOW BLOCKS & FLORA (PURE OVERGROWTH + VITAE)
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.VitaeMossBlock> VITAE_MOSS = BLOCKS.register("vitae_moss",
            name -> new ddraig.net.entropica.block.biome37.VitaeMossBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(0.1F)
                    .lightLevel(s -> 3)
                    .sound(SoundType.MOSS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.CushionedTurfSlabBlock> VITAE_MOSS_SLAB = BLOCKS.register("vitae_moss_slab",
            name -> new ddraig.net.entropica.block.biome37.CushionedTurfSlabBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(0.1F)
                    .lightLevel(s -> 3)
                    .sound(SoundType.MOSS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.OvergrownStoneBlock> OVERGROWN_STONE = BLOCKS.register("overgrown_stone",
            name -> new ddraig.net.entropica.block.biome37.OvergrownStoneBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .requiresCorrectToolForDrops()
                    .strength(1.5F, 6.0F)
                    .randomTicks()
                    .sound(SoundType.STONE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.CushionedTurfSlabBlock> OVERGROWN_STONE_SLAB = BLOCKS.register("overgrown_stone_slab",
            name -> new ddraig.net.entropica.block.biome37.CushionedTurfSlabBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .requiresCorrectToolForDrops()
                    .strength(1.5F, 6.0F)
                    .sound(SoundType.STONE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.OvergrownRockBlock> OVERGROWN_CALCITE = BLOCKS.register("overgrown_calcite",
            name -> new ddraig.net.entropica.block.biome37.OvergrownRockBlock(Blocks.CALCITE, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .requiresCorrectToolForDrops()
                    .strength(1.2F, 4.0F)
                    .randomTicks()
                    .sound(SoundType.CALCITE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.CushionedTurfSlabBlock> OVERGROWN_CALCITE_SLAB = BLOCKS.register("overgrown_calcite_slab",
            name -> new ddraig.net.entropica.block.biome37.CushionedTurfSlabBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .requiresCorrectToolForDrops()
                    .strength(1.2F, 4.0F)
                    .sound(SoundType.CALCITE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.OvergrownRockBlock> OVERGROWN_DIORITE = BLOCKS.register("overgrown_diorite",
            name -> new ddraig.net.entropica.block.biome37.OvergrownRockBlock(Blocks.DIORITE, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .requiresCorrectToolForDrops()
                    .strength(1.5F, 6.0F)
                    .randomTicks()
                    .sound(SoundType.STONE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.CushionedTurfSlabBlock> OVERGROWN_DIORITE_SLAB = BLOCKS.register("overgrown_diorite_slab",
            name -> new ddraig.net.entropica.block.biome37.CushionedTurfSlabBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .requiresCorrectToolForDrops()
                    .strength(1.5F, 6.0F)
                    .sound(SoundType.STONE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.OvergrownRockBlock> OVERGROWN_GRANITE = BLOCKS.register("overgrown_granite",
            name -> new ddraig.net.entropica.block.biome37.OvergrownRockBlock(Blocks.GRANITE, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .requiresCorrectToolForDrops()
                    .strength(1.5F, 6.0F)
                    .randomTicks()
                    .sound(SoundType.STONE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.CushionedTurfSlabBlock> OVERGROWN_GRANITE_SLAB = BLOCKS.register("overgrown_granite_slab",
            name -> new ddraig.net.entropica.block.biome37.CushionedTurfSlabBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .requiresCorrectToolForDrops()
                    .strength(1.5F, 6.0F)
                    .sound(SoundType.STONE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.OvergrownDeepslateBlock> OVERGROWN_DEEPSLATE = BLOCKS.register("overgrown_deepslate",
            name -> new ddraig.net.entropica.block.biome37.OvergrownDeepslateBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 6.0F)
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome37.OvergrownDeepslateBlock.MOSS_TYPE).getLightEmission())
                    .randomTicks()
                    .sound(SoundType.DEEPSLATE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.OvergrownDeepslateSlabBlock> OVERGROWN_DEEPSLATE_SLAB = BLOCKS.register("overgrown_deepslate_slab",
            name -> new ddraig.net.entropica.block.biome37.OvergrownDeepslateSlabBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 6.0F)
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome37.OvergrownDeepslateSlabBlock.MOSS_TYPE).getLightEmission())
                    .sound(SoundType.DEEPSLATE)));

    // 5 Non-Glowing Deep Moss Blocks (Light 0)
    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.DeepMossBlock> DEEP_MOSS_TEAL_BLOCK = BLOCKS.register("deep_moss_teal_block",
            name -> new ddraig.net.entropica.block.biome37.DeepMossBlock(ddraig.net.entropica.block.biome37.DeepMossType.TEAL, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).strength(0.1F).sound(SoundType.MOSS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.DeepMossBlock> DEEP_MOSS_YELLOW_BLOCK = BLOCKS.register("deep_moss_yellow_block",
            name -> new ddraig.net.entropica.block.biome37.DeepMossBlock(ddraig.net.entropica.block.biome37.DeepMossType.YELLOW, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_YELLOW).strength(0.1F).sound(SoundType.MOSS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.DeepMossBlock> DEEP_MOSS_RED_BLOCK = BLOCKS.register("deep_moss_red_block",
            name -> new ddraig.net.entropica.block.biome37.DeepMossBlock(ddraig.net.entropica.block.biome37.DeepMossType.RED, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_RED).strength(0.1F).sound(SoundType.MOSS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.DeepMossBlock> DEEP_MOSS_BLUE_BLOCK = BLOCKS.register("deep_moss_blue_block",
            name -> new ddraig.net.entropica.block.biome37.DeepMossBlock(ddraig.net.entropica.block.biome37.DeepMossType.BLUE, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).strength(0.1F).sound(SoundType.MOSS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.DeepMossBlock> DEEP_MOSS_PURPLE_BLOCK = BLOCKS.register("deep_moss_purple_block",
            name -> new ddraig.net.entropica.block.biome37.DeepMossBlock(ddraig.net.entropica.block.biome37.DeepMossType.PURPLE, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).strength(0.1F).sound(SoundType.MOSS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));

    // 5 Glowing Bioluminescent & Noble-Gas Deep Moss Blocks (Light 8)
    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.DeepMossBlock> GLOWING_DEEP_MOSS_ORANGE_BLOCK = BLOCKS.register("glowing_deep_moss_orange_block",
            name -> new ddraig.net.entropica.block.biome37.DeepMossBlock(ddraig.net.entropica.block.biome37.DeepMossType.GLOWING_ORANGE, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_ORANGE).strength(0.1F).lightLevel(s -> 8).sound(SoundType.MOSS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.DeepMossBlock> GLOWING_DEEP_MOSS_LIME_BLOCK = BLOCKS.register("glowing_deep_moss_lime_block",
            name -> new ddraig.net.entropica.block.biome37.DeepMossBlock(ddraig.net.entropica.block.biome37.DeepMossType.GLOWING_LIME, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_GREEN).strength(0.1F).lightLevel(s -> 8).sound(SoundType.MOSS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.DeepMossBlock> GLOWING_DEEP_MOSS_BLUE_BLOCK = BLOCKS.register("glowing_deep_moss_blue_block",
            name -> new ddraig.net.entropica.block.biome37.DeepMossBlock(ddraig.net.entropica.block.biome37.DeepMossType.GLOWING_BLUE, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.1F).lightLevel(s -> 8).sound(SoundType.MOSS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.DeepMossBlock> GLOWING_DEEP_MOSS_NEON_BLOCK = BLOCKS.register("glowing_deep_moss_neon_block",
            name -> new ddraig.net.entropica.block.biome37.DeepMossBlock(ddraig.net.entropica.block.biome37.DeepMossType.GLOWING_NEON, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.CRIMSON_NYLIUM).strength(0.1F).lightLevel(s -> 8).sound(SoundType.MOSS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.DeepMossBlock> GLOWING_DEEP_MOSS_ARGON_BLOCK = BLOCKS.register("glowing_deep_moss_argon_block",
            name -> new ddraig.net.entropica.block.biome37.DeepMossBlock(ddraig.net.entropica.block.biome37.DeepMossType.GLOWING_ARGON, BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_PURPLE).strength(0.1F).lightLevel(s -> 8).sound(SoundType.MOSS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));

    // Subterranean Deep-Moss Mushroom Tree Suite (Color-Matched across all 11 DeepMossType strains!)
    public static final RegistrySupplier<RotatedPillarBlock> DEEP_MOSS_MUSHROOM_STEM = BLOCKS.register("deep_moss_mushroom_stem",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.QUARTZ)
                    .strength(1.3F, 2.5F)
                    .sound(SoundType.STEM)));
    public static final RegistrySupplier<RotatedPillarBlock> DEEP_MOSS_MUSHROOM_HYPHAE = BLOCKS.register("deep_moss_mushroom_hyphae",
            name -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(1.3F, 2.5F)
                    .sound(SoundType.STEM)));
    public static final RegistrySupplier<Block> DEEP_MOSS_MUSHROOM_PORE_BLOCK = BLOCKS.register("deep_moss_mushroom_pore_block",
            name -> new Block(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.QUARTZ)
                    .strength(0.35F)
                    .sound(SoundType.FUNGUS)));
    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.DeepMossMushroomCapBlock> DEEP_MOSS_MUSHROOM_CAP_BLOCK = BLOCKS.register("deep_moss_mushroom_cap_block",
            name -> new ddraig.net.entropica.block.biome37.DeepMossMushroomCapBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(0.4F)
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome37.DeepMossMushroomCapBlock.MOSS_TYPE).getCapLightEmission())
                    .sound(SoundType.FUNGUS)));
    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.DeepMossMushroomGillBlock> DEEP_MOSS_MUSHROOM_GILL_BLOCK = BLOCKS.register("deep_moss_mushroom_gill_block",
            name -> new ddraig.net.entropica.block.biome37.DeepMossMushroomGillBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.WARPED_WART_BLOCK)
                    .strength(0.3F)
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome37.DeepMossMushroomGillBlock.MOSS_TYPE).getGillLightEmission())
                    .sound(SoundType.FUNGUS)));
    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.DeepMossMushroomPlantBlock> DEEP_MOSS_MUSHROOM = BLOCKS.register("deep_moss_mushroom",
            name -> new ddraig.net.entropica.block.biome37.DeepMossMushroomPlantBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome37.DeepMossMushroomPlantBlock.MOSS_TYPE).getSmallMushroomLightEmission())
                    .sound(SoundType.FUNGUS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_DEEP_MOSS_MUSHROOM = BLOCKS.register("potted_deep_moss_mushroom",
            name -> new FlowerPotBlock(ModBlocks.DEEP_MOSS_MUSHROOM.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_BROWN_MUSHROOM)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 4)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.SunDewCloverBlock> SUN_DEW_CLOVER = BLOCKS.register("sun_dew_clover",
            name -> new ddraig.net.entropica.block.biome37.SunDewCloverBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 4)
                    .sound(SoundType.MOSS_CARPET)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.MeadowButterBellBlock> MEADOW_BUTTER_BELL = BLOCKS.register("meadow_butter_bell",
            name -> new ddraig.net.entropica.block.biome37.MeadowButterBellBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 6)
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_MEADOW_BUTTER_BELL = BLOCKS.register("potted_meadow_butter_bell",
            name -> new FlowerPotBlock(ModBlocks.MEADOW_BUTTER_BELL.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 6)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.MossCurtainVineBlock> MOSS_CURTAIN_VINE = BLOCKS.register("moss_curtain_vine",
            name -> new ddraig.net.entropica.block.biome37.MossCurtainVineBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .noCollision()
                    .randomTicks()
                    .instabreak()
                    .lightLevel(s -> s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.BERRIES) ? 6 : 2)
                    .sound(SoundType.CAVE_VINES)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.MossCurtainVinePlantBlock> MOSS_CURTAIN_VINE_PLANT = BLOCKS.register("moss_curtain_vine_plant",
            name -> new ddraig.net.entropica.block.biome37.MossCurtainVinePlantBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.BERRIES) ? 6 : 2)
                    .sound(SoundType.CAVE_VINES)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    // ==========================================
    // BIOME 38: 4.38 WHISPERING GROVE BLOCKS, FUTURE-REUSE LAGOON BLOCKS, FLORA & 3D WIND-CHIME
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome38.WhisperingMossBlock> WHISPERING_MOSS = BLOCKS.register("whispering_moss",
            name -> new ddraig.net.entropica.block.biome38.WhisperingMossBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.WARPED_NYLIUM)
                    .strength(0.1F)
                    .lightLevel(s -> 3)
                    .sound(SoundType.MOSS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY), "abyssal_root_stone"));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome38.AbyssalRootStoneBlock> ABYSSAL_ROOT_STONE = BLOCKS.register("abyssal_root_stone",
            name -> new ddraig.net.entropica.block.biome38.AbyssalRootStoneBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.WARPED_NYLIUM)
                    .requiresCorrectToolForDrops()
                    .strength(1.5F, 6.0F)
                    .randomTicks()
                    .sound(SoundType.STONE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome38.WhisperingMossBlock> LAGOON_TURF_MOSS = BLOCKS.register("lagoon_turf_moss",
            name -> new ddraig.net.entropica.block.biome38.WhisperingMossBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(0.1F)
                    .lightLevel(s -> 3)
                    .sound(SoundType.MOSS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY), "lagoon_overgrown_stone"));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome38.AbyssalRootStoneBlock> LAGOON_OVERGROWN_STONE = BLOCKS.register("lagoon_overgrown_stone",
            name -> new ddraig.net.entropica.block.biome38.AbyssalRootStoneBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .requiresCorrectToolForDrops()
                    .strength(1.5F, 6.0F)
                    .randomTicks()
                    .sound(SoundType.STONE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.CushionedTurfSlabBlock> LAGOON_OVERGROWN_STONE_SLAB = BLOCKS.register("lagoon_overgrown_stone_slab",
            name -> new ddraig.net.entropica.block.biome37.CushionedTurfSlabBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .requiresCorrectToolForDrops()
                    .strength(1.5F, 6.0F)
                    .sound(SoundType.STONE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome38.WhisperReedBlock> WHISPER_REED = BLOCKS.register("whisper_reed",
            name -> new ddraig.net.entropica.block.biome38.WhisperReedBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollision()
                    .randomTicks()
                    .instabreak()
                    .lightLevel(s -> 5)
                    .sound(SoundType.WET_GRASS)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome38.HushBellLilyBlock> HUSH_BELL_LILY = BLOCKS.register("hush_bell_lily",
            name -> new ddraig.net.entropica.block.biome38.HushBellLilyBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 7)
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_HUSH_BELL_LILY = BLOCKS.register("potted_hush_bell_lily",
            name -> new FlowerPotBlock(ModBlocks.HUSH_BELL_LILY.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 7)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome38.CanopyWhisperTendrilBlock> CANOPY_WHISPER_TENDRIL = BLOCKS.register("canopy_whisper_tendril",
            name -> new ddraig.net.entropica.block.biome38.CanopyWhisperTendrilBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollision()
                    .randomTicks()
                    .instabreak()
                    .lightLevel(s -> s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.BERRIES) ? 8 : 3)
                    .sound(SoundType.CAVE_VINES)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome38.CanopyWhisperTendrilPlantBlock> CANOPY_WHISPER_TENDRIL_PLANT = BLOCKS.register("canopy_whisper_tendril_plant",
            name -> new ddraig.net.entropica.block.biome38.CanopyWhisperTendrilPlantBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.BERRIES) ? 8 : 3)
                    .sound(SoundType.CAVE_VINES)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome38.EchoingHushChimeBlock> ECHOING_HUSH_CHIME = BLOCKS.register("echoing_hush_chime",
            name -> new ddraig.net.entropica.block.biome38.EchoingHushChimeBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollision()
                    .randomTicks()
                    .strength(0.4F)
                    .lightLevel(s -> 6)
                    .sound(SoundType.AMETHYST_CLUSTER)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    // ==========================================
    // BIOME 39: 4.39 STATIC STEPPE BLOCKS & FLORA (LIGHTNING + OVERGROWTH, 0 AMPOULE, 0 TUNING-ROD)
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome39.SteppeTurfStoneBlock> STEPPE_TURF_STONE = BLOCKS.register("steppe_turf_stone",
            name -> new ddraig.net.entropica.block.biome39.SteppeTurfStoneBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .requiresCorrectToolForDrops()
                    .strength(1.5F, 6.0F)
                    .randomTicks()
                    .sound(SoundType.STONE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome39.MagneticIronSandBlock> MAGNETIC_IRON_SAND = BLOCKS.register("magnetic_iron_sand",
            name -> new ddraig.net.entropica.block.biome39.MagneticIronSandBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(0.6F)
                    .randomTicks()
                    .sound(SoundType.SAND)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome39.ShatteredFulguriteBlock> SHATTERED_FULGURITE = BLOCKS.register("shattered_fulgurite",
            name -> new ddraig.net.entropica.block.biome39.ShatteredFulguriteBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_BLACK)
                    .requiresCorrectToolForDrops()
                    .strength(2.2F, 7.5F)
                    .lightLevel(s -> 6)
                    .sound(SoundType.GLASS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome39.FulguriteGravelGlassBlock> FULGURITE_GRAVEL_GLASS = BLOCKS.register("fulgurite_gravel_glass",
            name -> new ddraig.net.entropica.block.biome39.FulguriteGravelGlassBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GRAY)
                    .requiresCorrectToolForDrops()
                    .strength(1.8F, 6.0F)
                    .lightLevel(s -> 5)
                    .sound(SoundType.GLASS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome39.GalvanicFeatherGrassBlock> GALVANIC_FEATHER_GRASS = BLOCKS.register("galvanic_feather_grass",
            name -> new ddraig.net.entropica.block.biome39.GalvanicFeatherGrassBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 4)
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome39.SparkThistleBlock> SPARK_THISTLE = BLOCKS.register("spark_thistle",
            name -> new ddraig.net.entropica.block.biome39.SparkThistleBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 5)
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_SPARK_THISTLE = BLOCKS.register("potted_spark_thistle",
            name -> new FlowerPotBlock(ModBlocks.SPARK_THISTLE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 5)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome39.LodestoneLichenMatBlock> LODESTONE_LICHEN_MAT = BLOCKS.register("lodestone_lichen_mat",
            name -> new ddraig.net.entropica.block.biome39.LodestoneLichenMatBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 3)
                    .sound(SoundType.MOSS_CARPET)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    // ==========================================
    // BIOME 40: 4.40 BLIGHTED ORCHARD BLOCKS & FLORA (BLIGHT + OVERGROWTH, 0 NECROTIC SOIL, 0 CUSTOM TURF)
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome40.BlightedBarkMulchBlock> BLIGHTED_BARK_MULCH = BLOCKS.register("blighted_bark_mulch",
            name -> new ddraig.net.entropica.block.biome40.BlightedBarkMulchBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.PODZOL)
                    .strength(0.55F)
                    .randomTicks()
                    .sound(SoundType.ROOTED_DIRT)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome40.BlightFungalCapBlock> BLIGHT_FUNGAL_CAP_BLOCK = BLOCKS.register("blight_fungal_cap_block",
            name -> new ddraig.net.entropica.block.biome40.BlightFungalCapBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(0.35F)
                    .lightLevel(s -> 4)
                    .sound(SoundType.FUNGUS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome40.BlightBlossomBellBlock> BLIGHT_BLOSSOM_BELL = BLOCKS.register("blight_blossom_bell",
            name -> new ddraig.net.entropica.block.biome40.BlightBlossomBellBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 3)
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_BLIGHT_BLOSSOM_BELL = BLOCKS.register("potted_blight_blossom_bell",
            name -> new FlowerPotBlock(ModBlocks.BLIGHT_BLOSSOM_BELL.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 3)));

    // ==========================================
    // BIOME 41: 4.41 BARROW HEATH BLOCKS, FLORA & 3D SEPULCHER LYCH-BELL (BARROW + OVERGROWTH)
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome41.BarrowHeathTurfBlock> BARROW_HEATH_TURF = BLOCKS.register("barrow_heath_turf",
            name -> new ddraig.net.entropica.block.biome41.BarrowHeathTurfBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GRASS)
                    .strength(0.6F)
                    .randomTicks()
                    .sound(SoundType.GRASS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome41.CairnBellHeatherBlock> CAIRN_BELL_HEATHER = BLOCKS.register("cairn_bell_heather",
            name -> new ddraig.net.entropica.block.biome41.CairnBellHeatherBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 3)
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_CAIRN_BELL_HEATHER = BLOCKS.register("potted_cairn_bell_heather",
            name -> new FlowerPotBlock(ModBlocks.CAIRN_BELL_HEATHER.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 3)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome41.SepulcherLychBellBlock> SEPULCHER_LYCH_BELL = BLOCKS.register("sepulcher_lych_bell",
            name -> new ddraig.net.entropica.block.biome41.SepulcherLychBellBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .requiresCorrectToolForDrops()
                    .strength(2.5F, 6.0F)
                    .lightLevel(s -> 10)
                    .sound(SoundType.COPPER)
                    .noOcclusion()));

    // ==========================================
    // BIOME 42: 4.42 VOID-TOUCHED GRASSLANDS BLOCKS, FLORA, TEMPORARY PAD & 3D WAYSTONE (NULL-U + OVERGROWTH)
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome42.SingularityCloverTurfBlock> NULL_CLOVER_TURF = BLOCKS.register("null_clover_turf",
            name -> new ddraig.net.entropica.block.biome42.SingularityCloverTurfBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(0.75F, 3.0F)
                    .lightLevel(s -> 3)
                    .randomTicks()
                    .sound(SoundType.GRASS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome42.RiftPlumeGrassBlock> RIFT_PLUME_GRASS = BLOCKS.register("rift_plume_grass",
            name -> new ddraig.net.entropica.block.biome42.RiftPlumeGrassBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .replaceable()
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 4)
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome42.PhaseSnapBellflowerBlock> PHASE_SNAP_BELLFLOWER = BLOCKS.register("phase_snap_bellflower",
            name -> new ddraig.net.entropica.block.biome42.PhaseSnapBellflowerBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 5)
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_PHASE_SNAP_BELLFLOWER = BLOCKS.register("potted_phase_snap_bellflower",
            name -> new FlowerPotBlock(ModBlocks.PHASE_SNAP_BELLFLOWER.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 5)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome42.PocketGladeMossPadBlock> POCKET_GLADE_MOSS_PAD = BLOCKS.register("pocket_glade_moss_pad",
            name -> new ddraig.net.entropica.block.biome42.PocketGladeMossPadBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(0.2F, 1.0F)
                    .lightLevel(s -> 5)
                    .randomTicks()
                    .noLootTable()
                    .sound(SoundType.MOSS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome42.HorizonPhaseWaystoneBlock> HORIZON_PHASE_WAYSTONE = BLOCKS.register("horizon_phase_waystone",
            name -> new ddraig.net.entropica.block.biome42.HorizonPhaseWaystoneBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.0F, 12.0F)
                    .lightLevel(s -> 11)
                    .sound(SoundType.DEEPSLATE)
                    .noOcclusion()));

    // ==========================================
    // BIOME 43: 4.43 RADIANT FIELDS GILDED TURF, 3D FLORA & MATERIA-POWERED 3D VITAE CORE (VITAE + OVERGROWTH)
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome43.GildedSpringTurfBlock> GILDED_VITAE_TURF = BLOCKS.register("gilded_vitae_turf",
            name -> new ddraig.net.entropica.block.biome43.GildedSpringTurfBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .strength(0.75F, 3.0F)
                    .lightLevel(s -> 4)
                    .randomTicks()
                    .sound(SoundType.GRASS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome43.OvergrownAureateCalciteBlock> OVERGROWN_AUREATE_CALCITE = BLOCKS.register("overgrown_aureate_calcite",
            name -> new ddraig.net.entropica.block.biome43.OvergrownAureateCalciteBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .requiresCorrectToolForDrops()
                    .strength(1.5F, 6.0F)
                    .lightLevel(s -> 2)
                    .randomTicks()
                    .sound(SoundType.CALCITE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.CushionedTurfSlabBlock> OVERGROWN_AUREATE_CALCITE_SLAB = BLOCKS.register("overgrown_aureate_calcite_slab",
            name -> new ddraig.net.entropica.block.biome37.CushionedTurfSlabBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_GREEN)
                    .requiresCorrectToolForDrops()
                    .strength(1.5F, 6.0F)
                    .lightLevel(s -> 2)
                    .sound(SoundType.CALCITE)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome43.GoldenPollenGrassBlock> GOLDEN_POLLEN_GRASS = BLOCKS.register("golden_pollen_grass",
            name -> new ddraig.net.entropica.block.biome43.GoldenPollenGrassBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .replaceable()
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 3)
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome43.SunChaliceLilyBlock> SUN_CHALICE_LILY = BLOCKS.register("sun_chalice_lily",
            name -> new ddraig.net.entropica.block.biome43.SunChaliceLilyBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 6)
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_SUN_CHALICE_LILY = BLOCKS.register("potted_sun_chalice_lily",
            name -> new FlowerPotBlock(ModBlocks.SUN_CHALICE_LILY.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 6)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome43.VitaeCoreBlock> VITAE_CORE = BLOCKS.register("vitae_core",
            name -> new ddraig.net.entropica.block.biome43.VitaeCoreBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .strength(2.5F, 10.0F)
                    .lightLevel(s -> s.getValue(ddraig.net.entropica.block.biome43.VitaeCoreBlock.LIT) ? 12 : 2)
                    .sound(SoundType.CALCITE)
                    .noOcclusion()));

    // ==========================================
    // BIOME 44: 4.44 STORM-SWEPT PLAINS — STORM CAPACITOR ACCUMULATOR BLOCK
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome44.StormCapacitorBlock> STORM_CAPACITOR = BLOCKS.register("storm_capacitor",
            name -> new ddraig.net.entropica.block.biome44.StormCapacitorBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_CYAN)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 9.0F)
                    .lightLevel(ddraig.net.entropica.block.biome44.StormCapacitorBlock::computeLightEmission)
                    .sound(SoundType.COPPER)));

    // ==========================================
    // BIOME 46: 4.46 SHIMMERING GLADE — SUN-DEW PRISM-LILY & MIRAGE SUN-CATCHER (MIRAGE + OVERGROWTH)
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome46.SunDewPrismLilyBlock> SUN_DEW_PRISM_LILY = BLOCKS.register("sun_dew_prism_lily",
            name -> new ddraig.net.entropica.block.biome46.SunDewPrismLilyBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 6)
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_SUN_DEW_PRISM_LILY = BLOCKS.register("potted_sun_dew_prism_lily",
            name -> new FlowerPotBlock(ModBlocks.SUN_DEW_PRISM_LILY.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 6)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome46.MirageSunCatcherBlock> MIRAGE_SUN_CATCHER = BLOCKS.register("mirage_sun_catcher",
            name -> new ddraig.net.entropica.block.biome46.MirageSunCatcherBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.GOLD)
                    .requiresCorrectToolForDrops()
                    .strength(2.5F, 9.0F)
                    .lightLevel(ddraig.net.entropica.block.biome46.MirageSunCatcherBlock::computeLightEmission)
                    .sound(SoundType.AMETHYST)
                    .noOcclusion()));

    // ==========================================
    // BIOME 47: 4.47 AMBER GLADE — AMBER-TEAR ORCHID & AMBER SAP-CONDENSER (OASIS + OVERGROWTH)
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome47.AmberTearOrchidBlock> AMBER_TEAR_ORCHID = BLOCKS.register("amber_tear_orchid",
            name -> new ddraig.net.entropica.block.biome47.AmberTearOrchidBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_ORANGE)
                    .noCollision()
                    .instabreak()
                    .lightLevel(s -> 6)
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .noOcclusion()));

    public static final RegistrySupplier<Block> POTTED_AMBER_TEAR_ORCHID = BLOCKS.register("potted_amber_tear_orchid",
            name -> new FlowerPotBlock(ModBlocks.AMBER_TEAR_ORCHID.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)
                            .setId(ResourceKey.create(Registries.BLOCK, name))
                            .lightLevel(s -> 6)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome47.AmberSapCondenserBlock> AMBER_SAP_CONDENSER = BLOCKS.register("amber_sap_condenser",
            name -> new ddraig.net.entropica.block.biome47.AmberSapCondenserBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_ORANGE)
                    .requiresCorrectToolForDrops()
                    .strength(2.5F, 9.0F)
                    .lightLevel(ddraig.net.entropica.block.biome47.AmberSapCondenserBlock::computeLightEmission)
                    .sound(SoundType.COPPER)
                    .noOcclusion()));

    // ==========================================
    // BIOME 49: 4.49 CRIMSON ORCHARD — SINEW-BLADE TURF (+ SLAB) & SANGUINE SAP-PRESS (BLOOD + OVERGROWTH)
    // ==========================================
    public static final RegistrySupplier<ddraig.net.entropica.block.biome49.SinewBladeTurfBlock> SINEW_BLADE_TURF = BLOCKS.register("sinew_blade_turf",
            name -> new ddraig.net.entropica.block.biome49.SinewBladeTurfBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.CRIMSON_NYLIUM)
                    .randomTicks()
                    .strength(0.65F)
                    .sound(SoundType.GRASS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome37.CushionedTurfSlabBlock> SINEW_BLADE_TURF_SLAB = BLOCKS.register("sinew_blade_turf_slab",
            name -> new ddraig.net.entropica.block.biome37.CushionedTurfSlabBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.CRIMSON_NYLIUM)
                    .strength(0.65F)
                    .sound(SoundType.GRASS)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome49.SanguineSapPressBlock> SANGUINE_SAP_PRESS = BLOCKS.register("sanguine_sap_press",
            name -> new ddraig.net.entropica.block.biome49.SanguineSapPressBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.COLOR_RED)
                    .requiresCorrectToolForDrops()
                    .strength(2.5F, 9.0F)
                    .lightLevel(ddraig.net.entropica.block.biome49.SanguineSapPressBlock::computeLightEmission)
                    .sound(SoundType.COPPER)
                    .noOcclusion()));

    // ==========================================
    // BIOME 50: 4.50 ASTRAL GROVE — L1 ASTRAL WOOD (20 BLOCKS), L2 CONSTELLATION WOOD (20 BLOCKS) & STAR-DEW CONDENSER (I2)
    // ==========================================
    public static final net.minecraft.world.level.block.grower.TreeGrower ASTRAL_WOOD_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_astral_wood",
                    java.util.Optional.empty(),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "astral_grove_nebula_dome_willow"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> ASTRAL_WOOD_LOG = BLOCKS.register("astral_wood_log",
            name -> new ddraig.net.entropica.block.trees.TranslucentRotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).destroyTime(2.0f).sound(SoundType.WOOD).noOcclusion().lightLevel(s -> 2)));
    public static final RegistrySupplier<Block> STRIPPED_ASTRAL_WOOD_LOG = BLOCKS.register("stripped_astral_wood_log",
            name -> new ddraig.net.entropica.block.trees.TranslucentRotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).destroyTime(2.0f).sound(SoundType.WOOD).noOcclusion().lightLevel(s -> 4)));
    public static final RegistrySupplier<Block> ASTRAL_WOOD_WOOD = BLOCKS.register("astral_wood_wood",
            name -> new ddraig.net.entropica.block.trees.TranslucentRotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_BLUE).destroyTime(2.0f).sound(SoundType.WOOD).noOcclusion().lightLevel(s -> 2)));
    public static final RegistrySupplier<Block> STRIPPED_ASTRAL_WOOD_WOOD = BLOCKS.register("stripped_astral_wood_wood",
            name -> new ddraig.net.entropica.block.trees.TranslucentRotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).destroyTime(2.0f).sound(SoundType.WOOD).noOcclusion().lightLevel(s -> 4)));
    public static final RegistrySupplier<Block> ASTRAL_WOOD_PLANKS = BLOCKS.register("astral_wood_planks",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_WOOD_STAIRS = BLOCKS.register("astral_wood_stairs",
            name -> new StairBlock(ModBlocks.ASTRAL_WOOD_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_WOOD_SLAB = BLOCKS.register("astral_wood_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_WOOD_VERTICAL_SLAB = BLOCKS.register("astral_wood_vertical_slab",
            name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_WOOD_FENCE = BLOCKS.register("astral_wood_fence",
            name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_WOOD_FENCE_GATE = BLOCKS.register("astral_wood_fence_gate",
            name -> new FenceGateBlock(WoodType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_WOOD_DOOR = BLOCKS.register("astral_wood_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_WOOD_TRAPDOOR = BLOCKS.register("astral_wood_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_WOOD_BUTTON = BLOCKS.register("astral_wood_button",
            name -> new ButtonBlock(BlockSetType.SPRUCE, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_WOOD_PRESSURE_PLATE = BLOCKS.register("astral_wood_pressure_plate",
            name -> new PressurePlateBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_WOOD_CHEST = BLOCKS.register("astral_wood_chest",
            loc -> new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "astral_wood_chest"))).mapColor(MapColor.COLOR_LIGHT_BLUE).destroyTime(2.5f).sound(SoundType.WOOD),
                    "astral_wood"));
    public static final RegistrySupplier<Block> ASTRAL_WOOD_BARREL = BLOCKS.register("astral_wood_barrel",
            name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> ASTRAL_WOOD_LEAVES = BLOCKS.register("astral_wood_leaves",
            name -> new ddraig.net.entropica.block.trees.TranslucentAstralLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().lightLevel(s -> 4).isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false), 0x80A4E6, 0xDFEEFF));
    public static final RegistrySupplier<Block> ASTRAL_WOOD_SAPLING = BLOCKS.register("astral_wood_sapling",
            name -> new net.minecraft.world.level.block.SaplingBlock(ASTRAL_WOOD_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_LIGHT_BLUE).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).lightLevel(s -> 2).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_ASTRAL_WOOD_SAPLING = BLOCKS.register("potted_astral_wood_sapling",
            name -> new FlowerPotBlock(ModBlocks.ASTRAL_WOOD_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_SPRUCE_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name)).lightLevel(s -> 2)));

    public static final net.minecraft.world.level.block.grower.TreeGrower CONSTELLATION_WOOD_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    "entropica_constellation_wood",
                    java.util.Optional.empty(),
                    java.util.Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("entropica", "astral_grove_helix_constellation_tree"))),
                    java.util.Optional.empty()
            );

    public static final RegistrySupplier<Block> CONSTELLATION_WOOD_LOG = BLOCKS.register("constellation_wood_log",
            name -> new ddraig.net.entropica.block.trees.TranslucentRotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WARPED_STEM).destroyTime(2.0f).sound(SoundType.WOOD).noOcclusion().lightLevel(s -> 2)));
    public static final RegistrySupplier<Block> STRIPPED_CONSTELLATION_WOOD_LOG = BLOCKS.register("stripped_constellation_wood_log",
            name -> new ddraig.net.entropica.block.trees.TranslucentRotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.0f).sound(SoundType.WOOD).noOcclusion().lightLevel(s -> 6)));
    public static final RegistrySupplier<Block> CONSTELLATION_WOOD_WOOD = BLOCKS.register("constellation_wood_wood",
            name -> new ddraig.net.entropica.block.trees.TranslucentRotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.WARPED_STEM).destroyTime(2.0f).sound(SoundType.WOOD).noOcclusion().lightLevel(s -> 2)));
    public static final RegistrySupplier<Block> STRIPPED_CONSTELLATION_WOOD_WOOD = BLOCKS.register("stripped_constellation_wood_wood",
            name -> new ddraig.net.entropica.block.trees.TranslucentRotatedPillarBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.0f).sound(SoundType.WOOD).noOcclusion().lightLevel(s -> 6)));
    public static final RegistrySupplier<Block> CONSTELLATION_WOOD_PLANKS = BLOCKS.register("constellation_wood_planks",
            name -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CONSTELLATION_WOOD_STAIRS = BLOCKS.register("constellation_wood_stairs",
            name -> new StairBlock(ModBlocks.CONSTELLATION_WOOD_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CONSTELLATION_WOOD_SLAB = BLOCKS.register("constellation_wood_slab",
            name -> new SlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CONSTELLATION_WOOD_VERTICAL_SLAB = BLOCKS.register("constellation_wood_vertical_slab",
            name -> new ddraig.net.entropica.block.VerticalSlabBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CONSTELLATION_WOOD_FENCE = BLOCKS.register("constellation_wood_fence",
            name -> new FenceBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CONSTELLATION_WOOD_FENCE_GATE = BLOCKS.register("constellation_wood_fence_gate",
            name -> new FenceGateBlock(WoodType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CONSTELLATION_WOOD_DOOR = BLOCKS.register("constellation_wood_door",
            name -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).strength(3.0f).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CONSTELLATION_WOOD_TRAPDOOR = BLOCKS.register("constellation_wood_trapdoor",
            name -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).strength(3.0f).noOcclusion().isValidSpawn((s, g, p, e) -> false).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CONSTELLATION_WOOD_BUTTON = BLOCKS.register("constellation_wood_button",
            name -> new ButtonBlock(BlockSetType.SPRUCE, 30, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CONSTELLATION_WOOD_PRESSURE_PLATE = BLOCKS.register("constellation_wood_pressure_plate",
            name -> new PressurePlateBlock(BlockSetType.SPRUCE, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).noCollision().destroyTime(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CONSTELLATION_WOOD_CHEST = BLOCKS.register("constellation_wood_chest",
            loc -> new ddraig.net.entropica.block.ModChestBlock(() -> ModBlockEntities.MOD_CHEST.get(),
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("entropica", "constellation_wood_chest"))).mapColor(MapColor.COLOR_CYAN).destroyTime(2.5f).sound(SoundType.WOOD),
                    "constellation_wood"));
    public static final RegistrySupplier<Block> CONSTELLATION_WOOD_BARREL = BLOCKS.register("constellation_wood_barrel",
            name -> new ddraig.net.entropica.block.ModBarrelBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(2.5f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> CONSTELLATION_WOOD_LEAVES = BLOCKS.register("constellation_wood_leaves",
            name -> new ddraig.net.entropica.block.trees.TranslucentAstralLeavesBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion().lightLevel(s -> 4).isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false), 0x6CAEC4, 0xD4F6FF));
    public static final RegistrySupplier<Block> CONSTELLATION_WOOD_SAPLING = BLOCKS.register("constellation_wood_sapling",
            name -> new net.minecraft.world.level.block.SaplingBlock(CONSTELLATION_WOOD_TREE_GROWER, BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, name)).mapColor(MapColor.COLOR_CYAN).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).lightLevel(s -> 2).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noOcclusion()));
    public static final RegistrySupplier<Block> POTTED_CONSTELLATION_WOOD_SAPLING = BLOCKS.register("potted_constellation_wood_sapling",
            name -> new FlowerPotBlock(ModBlocks.CONSTELLATION_WOOD_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_SPRUCE_SAPLING).setId(ResourceKey.create(Registries.BLOCK, name)).lightLevel(s -> 2)));

    public static final RegistrySupplier<ddraig.net.entropica.block.biome50.StarDewCondenserBlock> STAR_DEW_CONDENSER = BLOCKS.register("star_dew_condenser",
            name -> new ddraig.net.entropica.block.biome50.StarDewCondenserBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, name))
                    .mapColor(MapColor.QUARTZ)
                    .requiresCorrectToolForDrops()
                    .strength(2.5F, 9.0F)
                    .lightLevel(ddraig.net.entropica.block.biome50.StarDewCondenserBlock::computeLightEmission)
                    .sound(SoundType.AMETHYST)
                    .noOcclusion()));
}

