package ddraig.net.entropica.block;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.trees.EchoFruitingLeavesHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;

/**
 * Shared ground-substrate helper ensuring terrestrial Entropica plants grow on soil, grass,
 * gravel, stone, or solid snow blocks (replacing thin snow layers) rather than on bare ice
 * or stacked atop snow layers.
 */
public final class EntropicaFloraGroundHelper {

    private static final Set<String> ENTROPICA_ICE_PATHS = Set.of(
            "runic_blue_ice",
            "glimmer_ice",
            "rotten_ice",
            "blighted_packed_ice",
            "steaming_ice",
            "fulgurite_ice",
            "radiant_glaze_ice",
            "zephyr_ice",
            "spore_glazed_ice",
            "mirage_ice",
            "dust_crusted_ice",
            "sanguine_ice"
    );

    private static final Set<String> ENTROPICA_MINERAL_SAND_OR_CLAY_PATHS = Set.of(
            "glass_sand",
            "grey_sand",
            "red_clay_sand"
    );

    private EntropicaFloraGroundHelper() {
    }

    public static boolean isAnyIce(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.ICE)
                || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE)
                || state.is(Blocks.FROSTED_ICE)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (key != null
                && Entropica.MODID.equals(key.getNamespace())
                && ENTROPICA_ICE_PATHS.contains(key.getPath())) {
            return true;
        }
        try {
            return state.is(BlockTags.ICE);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    public static boolean isIceOrSnowLayer(BlockState state) {
        if (state == null) {
            return false;
        }
        return state.is(Blocks.SNOW) || isAnyIce(state);
    }

    public static boolean isSolidSnowBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.POWDER_SNOW)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return key != null
                && Entropica.MODID.equals(key.getNamespace())
                && "radiant_snow_block".equals(key.getPath());
    }

    public static boolean isEntropicaMineralSandOrClay(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return key != null
                && Entropica.MODID.equals(key.getNamespace())
                && ENTROPICA_MINERAL_SAND_OR_CLAY_PATHS.contains(key.getPath());
    }

    public static boolean isLeavesBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.getBlock() instanceof LeavesBlock) {
            return true;
        }
        return EchoFruitingLeavesHelper.isImplementedEntropicaHostLeaves(state);
    }

    public static boolean isLogOrWoodOrPlanks(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (key != null) {
            String path = key.getPath();
            if (path.endsWith("_log")
                    || path.endsWith("_wood")
                    || path.endsWith("_planks")
                    || path.endsWith("_stem")
                    || path.endsWith("_hyphae")) {
                return true;
            }
        }
        try {
            return state.is(BlockTags.LOGS) || state.is(BlockTags.PLANKS);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    public static boolean isValidDirectionalFloraSupport(BlockState supportState, LevelReader level, BlockPos supportPos, Direction facing) {
        if (supportState == null || supportState.isAir() || !supportState.getFluidState().isEmpty()) {
            return false;
        }
        if (isLeavesBlock(supportState) || supportState.is(Blocks.SNOW)) {
            return false;
        }
        if (facing == Direction.UP && isAnyIce(supportState)) {
            return false;
        }
        if (supportState.is(Blocks.NETHERRACK)
                || supportState.is(Blocks.SOUL_SAND)
                || supportState.is(Blocks.SOUL_SOIL)
                || supportState.is(Blocks.CRIMSON_NYLIUM)
                || supportState.is(Blocks.WARPED_NYLIUM)
                || supportState.is(Blocks.NETHER_WART_BLOCK)
                || supportState.is(Blocks.WARPED_WART_BLOCK)
                || supportState.is(Blocks.BASALT)
                || supportState.is(Blocks.SMOOTH_BASALT)
                || supportState.is(Blocks.BLACKSTONE)
                || supportState.is(Blocks.POLISHED_BLACKSTONE)
                || supportState.is(Blocks.MAGMA_BLOCK)) {
            return true;
        }
        if (facing == Direction.UP && isSolidSnowBlock(supportState)) {
            return true;
        }
        return supportState.isFaceSturdy(level, supportPos, facing);
    }
}
