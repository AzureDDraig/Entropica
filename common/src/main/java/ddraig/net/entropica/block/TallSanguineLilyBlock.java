package ddraig.net.entropica.block;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.util.FloraHarvestHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Tall Sanguine Lily ({@code entropica:tall_sanguine_lily}) — mature 2-block stalked form
 * grown upward from {@link SanguineLilyBlock} ({@code Lily A} notched burgundy pad at the base
 * with a 2-block-tall crimson star-lily stalk rising above water or shoreline soil!).
 */
public class TallSanguineLilyBlock extends DoublePlantBlock implements BonemealableBlock {

    protected static final VoxelShape PAD_SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 1.5D, 15.0D);
    protected static final VoxelShape LOWER_SHAPE = Shapes.or(PAD_SHAPE, Block.box(2.5D, 1.5D, 2.5D, 13.5D, 16.0D, 13.5D));
    protected static final VoxelShape UPPER_SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 15.0D, 14.0D);

    private static final ResourceLocation CRIMSON_RIDGE_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "crimson_ridge_moss");
    private static final ResourceLocation RED_CLAY_SAND_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "red_clay_sand");
    private static final ResourceLocation SANGUINE_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_stone");

    public TallSanguineLilyBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER ? UPPER_SHAPE : LOWER_SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER ? Shapes.empty() : PAD_SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        FluidState fluidBelow = level.getFluidState(pos);
        FluidState fluidHere = level.getFluidState(pos.above());
        if ((fluidBelow.getType() == Fluids.WATER || state.getBlock() instanceof IceBlock)
                && fluidHere.getType() == Fluids.EMPTY) {
            return true;
        }
        return super.mayPlaceOn(state, level, pos)
                || state.is(BlockTags.DIRT)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.MUD)
                || state.is(Blocks.CLAY)
                || state.is(Blocks.RED_SAND)
                || isModBlock(state, CRIMSON_RIDGE_MOSS_ID)
                || isModBlock(state, RED_CLAY_SAND_ID)
                || isModBlock(state, SANGUINE_STONE_ID);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (FloraHarvestHelper.tryShearHarvest(level, pos, state, player, hand)) {
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!level.isClientSide() && entity instanceof LivingEntity living && living.getHealth() < living.getMaxHealth()) {
            living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 50, 0, false, true));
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
        ItemStack drop = ModBlocks.SANGUINE_LILY.isBound()
                ? new ItemStack(ModBlocks.SANGUINE_LILY.get())
                : new ItemStack(this.asItem());
        popResource(level, pos, drop);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(3) == 0) {
            double x = pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.65D;
            double y = pos.getY() + 0.25D + random.nextDouble() * 0.60D;
            double z = pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.65D;
            level.addParticle(ParticleTypes.CRIMSON_SPORE, x, y, z, 0.0D, 0.02D, 0.0D);
        }
    }

    private static boolean isModBlock(BlockState state, ResourceLocation id) {
        return BuiltInRegistries.BLOCK.getOptional(id).map(state::is).orElse(false);
    }
}
