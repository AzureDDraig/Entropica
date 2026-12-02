package ddraig.net.entropica.block.biome34;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.EntropicaFlowerBlock;
import ddraig.net.entropica.registry.ModItems;
import ddraig.net.entropica.registry.ModParticles;
import ddraig.net.entropica.util.FloraHarvestHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Astral Lupine ({@code entropica:astral_lupine}) — subalpine violet-and-cyan wildflower spike
 * shared across {@code 3.34 Astral Valleys} and {@code 4.50 Astral Grove} ({@code Light 6}).
 * <ul>
 *   <li>Shears harvest {@code 1-2} {@code entropica:stardust_bell_petal} (zero drop bloat).</li>
 *   <li>Right-clicking with a {@link Items#GLASS_BOTTLE} collects {@code entropica:stardust_nectar}
 *       on a {@code 5}-minute per-flower cooldown.</li>
 *   <li>{@link BonemealableBlock}: spreads to nearby valley turf or pops an extra bloom.</li>
 * </ul>
 */
public class AstralLupineBlock extends EntropicaFlowerBlock implements BonemealableBlock {

    private static final long NECTAR_COOLDOWN_TICKS = 6000L;
    private static final Map<BlockPos, Long> NECTAR_COOLDOWNS = new ConcurrentHashMap<>();

    private static final ResourceLocation STAR_SPARKLE_GRASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "star_sparkle_grass_block");
    private static final ResourceLocation STARLIT_TAIGA_LOAM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "starlit_taiga_loam");
    private static final ResourceLocation AURORAL_FEATHER_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "auroral_feather_moss");
    private static final ResourceLocation ASTRAL_MARBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "astral_marble");

    public AstralLupineBlock(Properties properties) {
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
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (FloraHarvestHelper.tryShearHarvest(level, pos, state, player, hand)) {
            return InteractionResult.SUCCESS;
        }
        if (stack.is(Items.GLASS_BOTTLE)) {
            long now = level.getGameTime();
            Long last = NECTAR_COOLDOWNS.get(pos);
            if (last != null && (now - last) < NECTAR_COOLDOWN_TICKS) {
                return InteractionResult.PASS;
            }
            NECTAR_COOLDOWNS.put(pos.immutable(), now);
            if (!level.isClientSide() && ModItems.STARDUST_NECTAR.isBound()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                ItemStack nectar = new ItemStack(ModItems.STARDUST_NECTAR.get());
                if (!player.getInventory().add(nectar)) {
                    player.drop(nectar, false);
                }
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.15F);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(5) == 0 && ModParticles.SPECTRUM_SPARKLE.isBound()) {
            double x = pos.getX() + 0.30D + random.nextDouble() * 0.40D;
            double y = pos.getY() + 0.35D + random.nextDouble() * 0.45D;
            double z = pos.getZ() + 0.30D + random.nextDouble() * 0.40D;
            level.addParticle(ModParticles.SPECTRUM_SPARKLE.get(), x, y, z, 0.58F, 0.52F, 0.98F);
        }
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
