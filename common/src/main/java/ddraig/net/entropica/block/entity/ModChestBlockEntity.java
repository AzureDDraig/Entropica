package ddraig.net.entropica.block.entity;

import ddraig.net.entropica.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ModChestBlockEntity extends ChestBlockEntity {
    private static BlockEntityType<?> resolveType() {
        var opt = net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getOptional(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("entropica", "mod_chest"));
        return opt.isPresent() ? opt.get() : ModBlockEntities.MOD_CHEST.get();
    }

    public ModChestBlockEntity(BlockPos pos, BlockState state) {
        super(resolveType(), pos, state);
    }

    public ModChestBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
