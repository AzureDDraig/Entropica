package ddraig.net.entropica.block.biome42;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Temporary {@code 12s} ({@code 240}-tick) hovering moss-and-void stepping-pad block
 * ({@code entropica:pocket_glade_moss_pad}, {@code Light 5}) bloomed by a thrown
 * {@code Pocket-Glade Seed-Pod}.
 * <ul>
 *   <li>Completely cushions falls ({@code 0} fall damage) and drops nothing when broken.</li>
 *   <li>Automatically dissolves back to {@link Blocks#AIR} after {@code 240} ticks (with
 *       random-tick fallback so zero orphaned blocks ever remain across chunk reloads).</li>
 * </ul>
 */
public class PocketGladeMossPadBlock extends Block {

    public static final MapCodec<PocketGladeMossPadBlock> CODEC = simpleCodec(PocketGladeMossPadBlock::new);

    public static final int LIFETIME_TICKS = 240;

    public PocketGladeMossPadBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && !oldState.is(this)) {
            level.scheduleTick(pos, this, LIFETIME_TICKS + level.getRandom().nextInt(25));
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        dissolvePad(level, pos);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        dissolvePad(level, pos);
    }

    private static void dissolvePad(ServerLevel level, BlockPos pos) {
        level.sendParticles(ParticleTypes.PORTAL,
                pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                5, 0.25D, 0.15D, 0.25D, 0.05D);
        level.playSound(null, pos, SoundEvents.MOSS_BREAK, SoundSource.BLOCKS, 0.35F, 1.25F);
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, 0.0F, level.damageSources().fall());
    }
}
