package ddraig.net.entropica.registry.neoforge;

import ddraig.net.entropica.block.DilutedEssenceFluidBlock;
import ddraig.net.entropica.block.biome50.LiquidStarlightFluidBlock;
import ddraig.net.entropica.registry.ModBlocks;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class ModBlocksImpl {
    public static RegistrySupplier<Block> registerDilutedEssenceBlock() {
        return ModBlocks.BLOCKS.register("diluted_essence_fluid_block",
                name -> new DilutedEssenceFluidBlock(ModFluidsNeoForge.getSource(),
                        BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                                .setId(ResourceKey.create(Registries.BLOCK, name))
                                .noLootTable()
                                .liquid()));
    }

    public static RegistrySupplier<Block> registerLiquidStarlightBlock() {
        return ModBlocks.BLOCKS.register("liquid_starlight_block",
                name -> new LiquidStarlightFluidBlock(ModFluidsNeoForge.getLiquidStarlightSource(),
                        BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                                .setId(ResourceKey.create(Registries.BLOCK, name))
                                .mapColor(MapColor.COLOR_LIGHT_BLUE)
                                .lightLevel(s -> 10)
                                .noLootTable()
                                .liquid()));
    }
}
