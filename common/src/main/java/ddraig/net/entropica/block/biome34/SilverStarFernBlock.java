package ddraig.net.entropica.block.biome34;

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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Silver-Star Fern ({@code entropica:silver_star_fern}) — frosted periwinkle-and-teal pine
 * understory fern ({@code Light 2}, {@code 0} step hazard), shared across Astral &amp; Taiga
 * biomes ({@code 3.34 Astral Valleys}, {@code 3.35}, {@code 4.50 Astral Grove}).
 */
public class SilverStarFernBlock extends EntropicaFlowerBlock implements BonemealableBlock {

    private static final ResourceLocation STAR_SPARKLE_GRASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "star_sparkle_grass_block");
    private static final ResourceLocation STARLIT_TAIGA_LOAM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "starlit_taiga_loam");
    private static final ResourceLocation AURORAL_FEATHER_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "auroral_feather_moss");
    private static final ResourceLocation ASTRAL_MARBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "astral_marble");

    public SilverStarFernBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(state, level, pos)
                || state.is(BlockTags.DIRT)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.SNOW_BLOCK)
                || isModBlock(state, STAR_SPARKLE_GRASS_ID)
                || isModBlock(state, STARLIT_TAIGA_LOAM_ID)
                || isModBlock(state, AURORAL_FEATHER_MOSS_ID)
                || isModBlock(state, ASTRAL_MARBLE_ID);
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
