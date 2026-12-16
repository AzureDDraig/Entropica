package ddraig.net.entropica.block.biome37;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.item.biome37.ScraperItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Overgrown Deepslate Slab ({@code entropica:overgrown_deepslate_slab}) — single unified top-half
 * side-UV ({@code [0, 0, 16, 8]}) half-slab supporting all {@code 11} {@link DeepMossType} strains
 * without requiring any extra bare Deepslate Slab block:
 * <ul>
 *   <li>Crafted directly from {@code Overgrown Deepslate} ({@code 3 -> 6} or Stonecutter {@code 1 -> 2}),
 *       and recrafts {@code 2 Slabs -> 1 Overgrown Deepslate}.</li>
 *   <li>When scraped with a {@link ScraperItem} or Axe, a double slab reverts to full {@link Blocks#DEEPSLATE}
 *       and a single half-slab reverts to vanilla {@link Blocks#COBBLED_DEEPSLATE_SLAB} (requiring zero
 *       custom bare Deepslate Slab blocks).</li>
 * </ul>
 */
public class OvergrownDeepslateSlabBlock extends SlabBlock {

    public static final MapCodec<OvergrownDeepslateSlabBlock> CODEC = simpleCodec(OvergrownDeepslateSlabBlock::new);
    public static final EnumProperty<DeepMossType> MOSS_TYPE = OvergrownDeepslateBlock.MOSS_TYPE;

    public OvergrownDeepslateSlabBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(MOSS_TYPE, DeepMossType.NORMAL));
    }

    @Override
    public MapCodec<? extends SlabBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(MOSS_TYPE);
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext useContext) {
        DeepMossType heldMoss = DeepMossType.NORMAL;
        var stateProps = useContext.getItemInHand().get(DataComponents.BLOCK_STATE);
        if (stateProps != null) {
            DeepMossType parsed = stateProps.get(MOSS_TYPE);
            if (parsed != null) {
                heldMoss = parsed;
            }
        }
        if (state.getValue(MOSS_TYPE) != heldMoss) {
            return false;
        }
        return super.canBeReplaced(state, useContext);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, 0.80F, level.damageSources().fall());
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return state.getValue(MOSS_TYPE).applyToStack(new ItemStack(this), MOSS_TYPE);
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hitResult
    ) {
        if (ScraperItem.isScraper(stack)) {
            DeepMossType mossType = state.getValue(MOSS_TYPE);
            SlabType slabType = state.getValue(TYPE);
            level.playSound(player, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 0.9F, 1.08F);
            level.playSound(player, pos, SoundEvents.MOSS_BREAK, SoundSource.BLOCKS, 0.75F, 1.05F);
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                int count = slabType == SlabType.DOUBLE ? 2 : 1;
                Block.popResourceFromFace(serverLevel, pos, hitResult.getDirection(), new ItemStack(mossType.resolveScrapItem(), count));
                BlockState bareTarget = slabType == SlabType.DOUBLE
                        ? Blocks.DEEPSLATE.defaultBlockState()
                        : Blocks.COBBLED_DEEPSLATE_SLAB.defaultBlockState()
                                .setValue(TYPE, slabType)
                                .setValue(WATERLOGGED, state.getValue(WATERLOGGED));
                serverLevel.setBlockAndUpdate(pos, bareTarget);
                serverLevel.sendParticles(
                        ParticleTypes.SCRAPE,
                        pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D,
                        6, 0.28D, 0.06D, 0.28D, 0.01D
                );
                stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        DustParticleOptions mote = state.getValue(MOSS_TYPE).getParticleOptions();
        if (mote != null && random.nextInt(18) == 0 && level.getBlockState(pos.above()).isAir()) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() + 0.58D + random.nextDouble() * 0.50D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            level.addParticle(mote, x, y, z, 0.0D, 0.006D, 0.0D);
        }
    }
}
