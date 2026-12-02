package ddraig.net.entropica.block.biome33;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.EntropicaFlowerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Hematite Spurge ({@code entropica:hematite_spurge}) — low metallic-slate &amp; scarlet
 * quartz-dusted stonecrop rosette ({@code Light 2}, {@code 0} step hazard), shared across
 * dry &amp; rocky Sanguine biomes ({@code 3.33 Blood-Stone Ridges}, {@code 6.90 Crimson Dunes},
 * {@code 7.100 Sanguine Lakes}).
 */
public class HematiteSpurgeBlock extends EntropicaFlowerBlock implements BonemealableBlock {

    private static final VoxelShape ROSETTE_SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 8.0D, 14.0D);

    private static final ResourceLocation SANGUINE_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_stone");
    private static final ResourceLocation CRIMSON_RIDGE_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "crimson_ridge_moss");
    private static final ResourceLocation RED_CLAY_SAND_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "red_clay_sand");
    private static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    private static final ResourceLocation QUARTZ_RUBBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "quartz_rubble");

    public HematiteSpurgeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return ROSETTE_SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(state, level, pos)
                || state.is(BlockTags.DIRT)
                || state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(BlockTags.BASE_STONE_NETHER)
                || state.is(Blocks.RED_TERRACOTTA)
                || state.is(Blocks.TERRACOTTA)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.SMOOTH_QUARTZ)
                || state.is(Blocks.RED_SAND)
                || state.is(Blocks.SAND)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.CRIMSON_NYLIUM)
                || isModBlock(state, SANGUINE_STONE_ID)
                || isModBlock(state, CRIMSON_RIDGE_MOSS_ID)
                || isModBlock(state, RED_CLAY_SAND_ID)
                || isModBlock(state, AEGIS_PLATED_STONE_ID)
                || isModBlock(state, QUARTZ_RUBBLE_ID);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        boolean spread = false;
        for (int i = 0; i < 6; i++) {
            BlockPos candidate = pos.offset(
                    random.nextInt(5) - 2,
                    random.nextInt(3) - 1,
                    random.nextInt(5) - 2
            );
            if (level.getBlockState(candidate).isAir() && this.defaultBlockState().canSurvive(level, candidate)) {
                level.setBlock(candidate, this.defaultBlockState(), 3);
                spread = true;
                break;
            }
        }
        if (!spread) {
            popResource(level, pos, new ItemStack(this.asItem()));
        }
    }

    private static boolean isModBlock(BlockState state, ResourceLocation id) {
        return BuiltInRegistries.BLOCK.getOptional(id).map(state::is).orElse(false);
    }
}
