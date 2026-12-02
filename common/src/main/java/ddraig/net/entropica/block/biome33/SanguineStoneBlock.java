package ddraig.net.entropica.block.biome33;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Sanguine Stone ({@code entropica:sanguine_stone}) — Quartz-Veined Sanguine Jasper
 * bedrock of {@code 3.33 Blood-Stone Ridges} ({@code 0} passive environmental hazard).
 * <ul>
 *   <li>Emits subtle upward crimson mineral motes on exposed ridge faces.</li>
 *   <li>Pulses brighter crimson mineral motes when Redstone-powered or broken.</li>
 *   <li>Drops {@code 2-3} {@code entropica:sanguine_hematite_shard} without Silk Touch.</li>
 * </ul>
 */
public class SanguineStoneBlock extends Block {

    public static final MapCodec<SanguineStoneBlock> CODEC = simpleCodec(SanguineStoneBlock::new);

    private static final DustParticleOptions SANGUINE_MOTE = new DustParticleOptions(0xB81D2E, 0.72F);
    private static final DustParticleOptions POWERED_SANGUINE_MOTE = new DustParticleOptions(0xEF3B4F, 0.95F);

    public SanguineStoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        boolean powered = level.hasNeighborSignal(pos);
        int chance = powered ? 4 : 28;
        if (random.nextInt(chance) == 0 && level.isEmptyBlock(pos.above())) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() + 1.04D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            level.addParticle(powered ? POWERED_SANGUINE_MOTE : SANGUINE_MOTE, x, y, z, 0.0D, 0.018D, 0.0D);
        }
    }

    @Override
    protected void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack stack, boolean dropExperience) {
        super.spawnAfterBreak(state, level, pos, stack, dropExperience);
        level.sendParticles(
                POWERED_SANGUINE_MOTE,
                pos.getX() + 0.5D,
                pos.getY() + 0.55D,
                pos.getZ() + 0.5D,
                8,
                0.28D,
                0.28D,
                0.28D,
                0.02D
        );
    }
}
