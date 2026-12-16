package ddraig.net.entropica.entity.projectile;

import ddraig.net.entropica.block.biome42.PocketGladeMossPadBlock;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModEntityTypes;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;

/**
 * Thrown {@code Pocket-Glade Seed-Pod} ({@code entropica:pocket_glade_pod}) — blooms a temporary
 * {@code 12s} {@code 3x3} hovering moss-and-void stepping-pad ({@code entropica:pocket_glade_moss_pad})
 * either on impact OR after {@code 14} ticks in mid-air over chasms, with {@code 0} permanent block griefing!
 */
public class PocketGladePodEntity extends ThrowableItemProjectile {

    private boolean bloomed = false;

    public PocketGladePodEntity(EntityType<? extends PocketGladePodEntity> type, Level level) {
        super(type, level);
    }

    public PocketGladePodEntity(Level level, LivingEntity shooter, ItemStack stack) {
        super(ModEntityTypes.POCKET_GLADE_POD.get(), shooter, level, stack);
    }

    public PocketGladePodEntity(Level level, double x, double y, double z, ItemStack stack) {
        super(ModEntityTypes.POCKET_GLADE_POD.get(), x, y, z, level, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.POCKET_GLADE_POD.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.level().addParticle(ParticleTypes.PORTAL,
                    this.getX(), this.getY(), this.getZ(),
                    0.0D, -0.02D, 0.0D);
            return;
        }
        // Mid-air chasm bloom after 14 ticks (~10-12 blocks thrown across a sinkhole!)
        if (!this.bloomed && this.tickCount >= 14 && this.level() instanceof ServerLevel serverLevel) {
            bloomHoveringPad(serverLevel, this.blockPosition());
            this.discard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.bloomed && this.level() instanceof ServerLevel serverLevel) {
            BlockPos center = BlockPos.containing(result.getLocation());
            if (!serverLevel.getBlockState(center).isAir() && serverLevel.getBlockState(center.above()).isAir()) {
                center = center.above();
            }
            bloomHoveringPad(serverLevel, center);
            this.discard();
        }
    }

    private void bloomHoveringPad(ServerLevel level, BlockPos center) {
        this.bloomed = true;
        Block padBlock = ModBlocks.POCKET_GLADE_MOSS_PAD.isBound()
                ? ModBlocks.POCKET_GLADE_MOSS_PAD.get()
                : Blocks.MOSS_BLOCK;
        BlockState padState = padBlock.defaultBlockState();

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos p = center.offset(dx, 0, dz);
                BlockState cur = level.getBlockState(p);
                if (cur.isAir() || (cur.canBeReplaced() && cur.getFluidState().isEmpty())) {
                    level.setBlockAndUpdate(p, padState);
                    if (padBlock instanceof PocketGladeMossPadBlock) {
                        level.scheduleTick(p, padBlock, PocketGladeMossPadBlock.LIFETIME_TICKS + Math.abs(dx * 7 + dz * 11));
                    }
                }
            }
        }

        level.sendParticles(ParticleTypes.END_ROD,
                center.getX() + 0.5D, center.getY() + 0.65D, center.getZ() + 0.5D,
                16, 0.9D, 0.2D, 0.9D, 0.04D);
        level.sendParticles(ParticleTypes.PORTAL,
                center.getX() + 0.5D, center.getY() + 0.45D, center.getZ() + 0.5D,
                22, 0.95D, 0.2D, 0.95D, 0.10D);
        level.playSound(null, center, SoundEvents.MOSS_PLACE, SoundSource.BLOCKS, 0.95F, 1.1F);
        level.playSound(null, center, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.BLOCKS, 0.65F, 1.35F);
    }
}
