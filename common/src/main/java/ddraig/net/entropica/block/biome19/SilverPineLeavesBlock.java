package ddraig.net.entropica.block.biome19;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import ddraig.net.entropica.block.trees.EchoFruitingLeavesBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Silver Pine Leaves — metallic silver-green conifer boughs of 3.19 Silver-Pine Taiga.
 * Never decays unexpectedly on sweeping Cathedral 2x2 Silver Pine canopies, gently sheds
 * metallic silver-green pine-needle particles from branches, and yields Silver Needles when
 * pruned with Shears (while breaking with Shears drops the intact leaf block via loot table).
 */
public class SilverPineLeavesBlock extends EchoFruitingLeavesBlock {
    public static final MapCodec<SilverPineLeavesBlock> CODEC = simpleCodec(SilverPineLeavesBlock::new);

    public SilverPineLeavesBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(Items.SHEARS) && !player.isShiftKeyDown() && ModItems.SILVER_NEEDLES.isBound()) {
            if (player.getCooldowns().isOnCooldown(stack)) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                int count = 1 + serverLevel.random.nextInt(2);
                Block.popResource(serverLevel, pos, new ItemStack(ModItems.SILVER_NEEDLES.get(), count));
                EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                stack.hurtAndBreak(1, player, slot);
                player.getCooldowns().addCooldown(stack, 12);
                serverLevel.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.85F, 1.25F);
                serverLevel.sendParticles(new DustParticleOptions(0xA8C8BE, 0.85F),
                        pos.getX() + 0.5D, pos.getY() + 0.35D, pos.getZ() + 0.5D,
                        6, 0.3D, 0.25D, 0.3D, 0.02D);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(12) != 0) {
            return;
        }
        BlockPos below = pos.below();
        if (level.getBlockState(below).isCollisionShapeFullBlock(level, below)) {
            return;
        }

        double x = pos.getX() + random.nextDouble();
        double y = pos.getY() - 0.05D;
        double z = pos.getZ() + random.nextDouble();
        if (random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.SNOWFLAKE, x, y, z, 0.008D, -0.02D, 0.006D);
        } else {
            level.addParticle(new DustParticleOptions(0xA8C8BE, 0.72F), x, y, z, 0.01D, -0.018D, 0.008D);
        }
    }
}
