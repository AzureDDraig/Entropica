package ddraig.net.entropica.block.biome21;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.spell.engine.SpellLingeringZoneManager;
import ddraig.net.entropica.util.EntityHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Void Quartz Block (entropica:void_quartz_block) — Abyssal Corona Geode-Quartz masonry of
 * 3.21 Shaded Ridge (Light 4). Chimes softly under crystal impacts, anchors ridge spire peaks,
 * and muffles footsteps on shadowed outcrops to dampen nearby monster aggro range.
 */
public class VoidQuartzBlock extends AmethystBlock {
    public static final MapCodec<VoidQuartzBlock> CODEC = simpleCodec(VoidQuartzBlock::new);

    public VoidQuartzBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends AmethystBlock> codec() {
        return CODEC;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel
                && entity instanceof Player player && player.isAlive() && !player.isSpectator()) {
            long now = serverLevel.getGameTime();
            CompoundTag data = EntityHelper.getPersistentData(player);
            long prev = data.getLong(SpellLingeringZoneManager.TAG_ARID_VEIL_UNTIL).orElse(0L);
            if (prev < now + 30L) {
                data.putLong(SpellLingeringZoneManager.TAG_ARID_VEIL_UNTIL, now + 30L);
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(14) == 0) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + 1.02D;
            double z = pos.getZ() + random.nextDouble();
            if (level.isEmptyBlock(pos.above())) {
                if (random.nextInt(3) == 0) {
                    level.addParticle(new DustParticleOptions(0x67E8F9, 0.55F), x, y, z, 0.0D, 0.008D, 0.0D);
                } else {
                    level.addParticle(new DustParticleOptions(0x7C3AED, 0.65F), x, y, z, 0.0D, 0.008D, 0.0D);
                }
            } else if (random.nextInt(4) == 0) {
                level.addParticle(ParticleTypes.END_ROD,
                        pos.getX() + 0.2D + random.nextDouble() * 0.6D,
                        pos.getY() + 0.2D + random.nextDouble() * 0.6D,
                        pos.getZ() + 0.2D + random.nextDouble() * 0.6D,
                        0.0D, 0.006D, 0.0D);
            }
        }
    }
}
