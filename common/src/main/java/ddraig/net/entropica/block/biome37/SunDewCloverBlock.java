package ddraig.net.entropica.block.biome37;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sun-Dew Clover ({@code entropica:sun_dew_clover}) — low 4-way seamless emerald &amp; golden-dew
 * meadow clover mat ({@code Light 4}) across {@code 4.37 Mossy Meadow}, {@code 4.43 Radiant Fields},
 * and {@code 4.53 Aegis Meadow}.
 * <ul>
 *   <li>Shears harvest the clover mat intact ({@code 0} drop bloat when broken by hand).</li>
 *   <li>Right-clicking with a {@link Items#GLASS_BOTTLE} collects {@code entropica:vitae_nectar}
 *       on a {@code 5}-minute per-patch cooldown.</li>
 * </ul>
 */
public class SunDewCloverBlock extends Block implements BonemealableBlock {

    public static final MapCodec<SunDewCloverBlock> CODEC = simpleCodec(SunDewCloverBlock::new);
    public static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 1.5D, 16.0D);

    private static final long NECTAR_COOLDOWN_TICKS = 6000L;
    private static final Map<BlockPos, Long> NECTAR_COOLDOWNS = new ConcurrentHashMap<>();

    private static final ResourceLocation VITAE_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vitae_moss");
    private static final ResourceLocation OVERGROWN_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_stone");

    private static final DustParticleOptions SUN_DEW_SPARK =
            new DustParticleOptions(0xF6CE4A, 0.50F);

    public SunDewCloverBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        if (below == null
                || below.isAir()
                || !below.getFluidState().isEmpty()
                || ddraig.net.entropica.block.EntropicaFloraGroundHelper.isLeavesBlock(below)
                || ddraig.net.entropica.block.EntropicaFloraGroundHelper.isIceOrSnowLayer(below)
                || ddraig.net.entropica.block.EntropicaFloraGroundHelper.isLogOrWoodOrPlanks(below)) {
            return false;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(below.getBlock());
        if (VITAE_MOSS_ID.equals(key)
                || OVERGROWN_STONE_ID.equals(key)
                || OvergrownSpreadHelper.isOvergrownTurfBlock(below)
                || below.is(Blocks.GRASS_BLOCK)
                || below.is(Blocks.MOSS_BLOCK)
                || below.is(Blocks.DIRT)
                || below.is(Blocks.COARSE_DIRT)
                || below.is(Blocks.PODZOL)) {
            return true;
        }
        try {
            if (below.is(BlockTags.DIRT)) {
                return true;
            }
        } catch (IllegalStateException ignored) {
        }
        return below.isFaceSturdy(level, belowPos, Direction.UP);
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess scheduledTickAccess,
            BlockPos pos,
            Direction direction,
            BlockPos neighborPos,
            BlockState neighborState,
            RandomSource random
    ) {
        if (!state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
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
            if (!level.isClientSide() && ModItems.VITAE_NECTAR.isBound()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                ItemStack nectar = new ItemStack(ModItems.VITAE_NECTAR.get());
                if (!player.getInventory().add(nectar)) {
                    player.drop(nectar, false);
                }
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.18F);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(15) == 0) {
            double x = pos.getX() + 0.20D + random.nextDouble() * 0.60D;
            double y = pos.getY() + 0.12D + random.nextDouble() * 0.18D;
            double z = pos.getZ() + 0.20D + random.nextDouble() * 0.60D;
            level.addParticle(SUN_DEW_SPARK, x, y, z, 0.0D, 0.008D, 0.0D);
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
