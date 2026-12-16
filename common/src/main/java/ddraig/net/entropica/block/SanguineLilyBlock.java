package ddraig.net.entropica.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.WaterlilyBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SanguineLilyBlock extends WaterlilyBlock implements BonemealableBlock {
    protected static final VoxelShape PAD_SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 1.5D, 15.0D);
    protected static final VoxelShape OUTLINE_SHAPE = Shapes.or(PAD_SHAPE, Block.box(3.0D, 1.5D, 3.0D, 13.0D, 12.0D, 13.0D));

    public SanguineLilyBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return OUTLINE_SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return PAD_SHAPE;
    }

    @Override
    protected net.minecraft.world.InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hitResult) {
        if (ddraig.net.entropica.util.FloraHarvestHelper.tryShearHarvest(level, pos, state, player, hand)) {
            return net.minecraft.world.InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {

        super.stepOn(level, pos, state, entity);
        if (!level.isClientSide() && entity instanceof LivingEntity living) {
            if (living.getHealth() < living.getMaxHealth()) {
                living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 0, false, true));
            }
        }
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        if (random.nextInt(25) == 0 && canGrowTallStalk(level, pos)) {
            growIntoTallStalk(level, pos);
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
        if (canGrowTallStalk(level, pos)) {
            growIntoTallStalk(level, pos);
        } else {
            popResource(level, pos, new ItemStack(this.asItem()));
        }
    }

    private static boolean canGrowTallStalk(LevelReader level, BlockPos pos) {
        return ddraig.net.entropica.registry.ModBlocks.TALL_SANGUINE_LILY.isBound()
                && level.isEmptyBlock(pos.above())
                && pos.above().getY() < level.getMaxY();
    }

    private static void growIntoTallStalk(ServerLevel level, BlockPos pos) {
        net.minecraft.world.level.block.DoublePlantBlock.placeAt(
                level,
                ddraig.net.entropica.registry.ModBlocks.TALL_SANGUINE_LILY.get().defaultBlockState(),
                pos,
                2
        );
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(2) == 0) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.6;
            double y = pos.getY() + 0.15 + random.nextDouble() * 0.2;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.6;

            level.addParticle(ParticleTypes.CRIMSON_SPORE, x, y, z, 0.0, 0.02, 0.0);
            if (random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.DAMAGE_INDICATOR, x, y + 0.1, z, 0.0, 0.03, 0.0);
            }
        }
    }
}
