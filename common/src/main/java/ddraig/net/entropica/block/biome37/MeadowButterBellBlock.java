package ddraig.net.entropica.block.biome37;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.EntropicaFlowerBlock;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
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
 * Meadow Butter-Bell ({@code entropica:meadow_butter_bell}) — sunlit nodding golden-cream
 * bellflower of {@code 4.37 Mossy Meadow}, {@code 4.46 Shimmering Glade}, and
 * {@code 4.47 Amber Glade} ({@code Light 6}).
 * <ul>
 *   <li>Shears harvest the flower intact; breaking by hand drops {@code entropica:vitae_petal}.</li>
 *   <li>Right-clicking with a {@link Items#GLASS_BOTTLE} collects {@code entropica:amber_nectar}
 *       on a {@code 5}-minute per-flower cooldown.</li>
 * </ul>
 */
public class MeadowButterBellBlock extends EntropicaFlowerBlock implements BonemealableBlock {

    private static final long NECTAR_COOLDOWN_TICKS = 6000L;
    private static final Map<BlockPos, Long> NECTAR_COOLDOWNS = new ConcurrentHashMap<>();

    private static final ResourceLocation VITAE_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vitae_moss");
    private static final ResourceLocation OVERGROWN_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_stone");

    private static final DustParticleOptions BUTTER_GOLD_MOTE =
            new DustParticleOptions(0xFFE46C, 0.55F);

    public MeadowButterBellBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        if (state == null || state.isAir()) {
            return false;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (VITAE_MOSS_ID.equals(key)
                || OVERGROWN_STONE_ID.equals(key)
                || OvergrownSpreadHelper.isOvergrownTurfBlock(state)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.FARMLAND)) {
            return true;
        }
        try {
            if (state.is(BlockTags.DIRT)) {
                return true;
            }
        } catch (IllegalStateException ignored) {
        }
        return super.mayPlaceOn(state, level, pos);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(Items.GLASS_BOTTLE)) {
            long now = level.getGameTime();
            Long last = NECTAR_COOLDOWNS.get(pos);
            if (last != null && (now - last) < NECTAR_COOLDOWN_TICKS) {
                return InteractionResult.PASS;
            }
            NECTAR_COOLDOWNS.put(pos.immutable(), now);
            if (!level.isClientSide() && ModItems.AMBER_NECTAR.isBound()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                ItemStack nectar = new ItemStack(ModItems.AMBER_NECTAR.get());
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
        if (random.nextInt(12) == 0) {
            double x = pos.getX() + 0.30D + random.nextDouble() * 0.40D;
            double y = pos.getY() + 0.45D + random.nextDouble() * 0.35D;
            double z = pos.getZ() + 0.30D + random.nextDouble() * 0.40D;
            level.addParticle(BUTTER_GOLD_MOTE, x, y, z, 0.0D, 0.010D, 0.0D);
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
        for (int i = 0; i < 4; i++) {
            BlockPos targetPos = pos.offset(random.nextInt(3) - 1, random.nextInt(3) - 1, random.nextInt(3) - 1);
            if (level.getBlockState(targetPos).isAir() && this.defaultBlockState().canSurvive(level, targetPos)) {
                level.setBlock(targetPos, this.defaultBlockState(), 2);
                return;
            }
        }
    }
}
