package ddraig.net.entropica.block.entity;

import ddraig.net.entropica.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class AstralMirrorBlockEntity extends BlockEntity {
    private int clientTicks = 0;

    private static net.minecraft.world.level.block.entity.BlockEntityType<?> resolveType() {
        var opt = net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getOptional(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("entropica", "astral_mirror"));
        return opt.isPresent() ? opt.get() : ModBlockEntities.ASTRAL_MIRROR_BE.get();
    }

    public AstralMirrorBlockEntity(BlockPos pos, BlockState blockState) {
        super(resolveType(), pos, blockState);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, AstralMirrorBlockEntity entity) {
        entity.clientTicks++;
    }

    public int getClientTicks() {
        return clientTicks;
    }
}
