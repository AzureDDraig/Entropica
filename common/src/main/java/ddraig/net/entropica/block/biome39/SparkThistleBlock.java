package ddraig.net.entropica.block.biome39;

import ddraig.net.entropica.block.EntropicaFlowerBlock;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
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
 * Spark-Thistle ({@code entropica:spark_thistle}) — Light-3D cyan-and-gold electric steppe thistle
 * of {@code 4.39 Static Steppe} ({@code Light 5}, Flower-Pot compatible).
 */
public class SparkThistleBlock extends EntropicaFlowerBlock implements BonemealableBlock {

    private static final long NECTAR_COOLDOWN_TICKS = 6000L;
    private static final Map<BlockPos, Long> NECTAR_COOLDOWNS = new ConcurrentHashMap<>();

    public SparkThistleBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        if (state == null || state.isAir()) {
            return false;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("steppe_turf_stone".equals(path)
                || "magnetic_iron_sand".equals(path)
                || "overgrown_stone".equals(path)
                || "vitae_moss".equals(path)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.SAND)) {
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
            if (!level.isClientSide() && ModItems.FULGURITE_NECTAR.isBound()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                ItemStack nectar = new ItemStack(ModItems.FULGURITE_NECTAR.get());
                if (!player.getInventory().add(nectar)) {
                    player.drop(nectar, false);
                }
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.85F, 1.25F);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(14) == 0) {
            level.addParticle(
                    ParticleTypes.ELECTRIC_SPARK,
                    pos.getX() + 0.30D + random.nextDouble() * 0.40D,
                    pos.getY() + 0.55D + random.nextDouble() * 0.30D,
                    pos.getZ() + 0.30D + random.nextDouble() * 0.40D,
                    0.0D, 0.01D, 0.0D
            );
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
            BlockPos candidate = pos.offset(random.nextInt(5) - 2, random.nextInt(3) - 1, random.nextInt(5) - 2);
            if (level.getBlockState(candidate).isAir() && this.defaultBlockState().canSurvive(level, candidate)) {
                level.setBlock(candidate, this.defaultBlockState(), 3);
                break;
            }
        }
    }
}
