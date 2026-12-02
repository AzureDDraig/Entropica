package ddraig.net.entropica.block.biome23;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Rotten Peat (entropica:rotten_peat) — fibrous bog-umber & amber-root humus block
 * of 3.23 Boreal Heath.
 * - Cushions fall damage (0.45F fall damage multiplier).
 * - Smelts 12 items (2400 ticks) as a rich compressed peat furnace fuel.
 * - Randomly ticks to gently nourish & propagate nearby mushrooms, Boreal Blight-Heather,
 *   Barrow Moss Carpet, and Grave Moss across damp moorland banks.
 */
public class RottenPeatBlock extends Block {
    public static final MapCodec<RottenPeatBlock> CODEC = simpleCodec(RottenPeatBlock::new);
    public static final float FALL_DAMAGE_MULTIPLIER = 0.45F;
    public static final int FURNACE_BURN_TIME_TICKS = 2400;

    public RottenPeatBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    public static boolean isRottenPeat(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.getBlock() instanceof RottenPeatBlock) {
            return true;
        }
        if (ModBlocks.ROTTEN_PEAT.isBound() && state.is(ModBlocks.ROTTEN_PEAT.get())) {
            return true;
        }
        return "rotten_peat".equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath());
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, FALL_DAMAGE_MULTIPLIER, level.damageSources().fall());
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(5) != 0) {
            return;
        }
        BlockPos abovePos = pos.above();
        BlockState aboveState = level.getBlockState(abovePos);

        // If a boostable bog flora/fungus sits atop this Rotten Peat, gently propagate it onto an adjacent peat/soil bank
        if (isBoostableBogFlora(aboveState)) {
            int nearbySame = 0;
            for (BlockPos scan : BlockPos.betweenClosed(abovePos.offset(-2, -1, -2), abovePos.offset(2, 1, 2))) {
                if (level.getBlockState(scan).is(aboveState.getBlock())) {
                    nearbySame++;
                    if (nearbySame >= 4) {
                        return;
                    }
                }
            }
            BlockPos targetPos = abovePos.offset(
                    random.nextInt(3) - 1,
                    random.nextInt(3) - 1,
                    random.nextInt(3) - 1
            );
            if (!targetPos.equals(abovePos) && level.isEmptyBlock(targetPos) && aboveState.canSurvive(level, targetPos)) {
                level.setBlock(targetPos, aboveState.getBlock().defaultBlockState(), 2);
            }
        } else if (aboveState.isAir()) {
            // Pull a nearby mushroom, heather, or moss onto bare Rotten Peat
            BlockPos donorPos = abovePos.offset(
                    random.nextInt(5) - 2,
                    random.nextInt(3) - 1,
                    random.nextInt(5) - 2
            );
            BlockState donorState = level.getBlockState(donorPos);
            if (isBoostableBogFlora(donorState)) {
                BlockState planted = donorState.getBlock().defaultBlockState();
                if (planted.canSurvive(level, abovePos)) {
                    int nearbyCount = 0;
                    for (BlockPos scan : BlockPos.betweenClosed(abovePos.offset(-2, -1, -2), abovePos.offset(2, 1, 2))) {
                        if (level.getBlockState(scan).is(donorState.getBlock())) {
                            nearbyCount++;
                        }
                    }
                    if (nearbyCount < 4) {
                        level.setBlock(abovePos, planted, 2);
                    }
                }
            }
        }
    }

    public static boolean isBoostableBogFlora(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        Block block = state.getBlock();
        if (block == Blocks.BROWN_MUSHROOM || block == Blocks.RED_MUSHROOM || block instanceof BorealHeatherBlock) {
            return true;
        }
        if ((ModBlocks.BOREAL_HEATHER.isBound() && block == ModBlocks.BOREAL_HEATHER.get())
                || (ModBlocks.BARROW_MOSS.isBound() && block == ModBlocks.BARROW_MOSS.get())
                || (ModBlocks.BARROW_MOSS_CARPET.isBound() && block == ModBlocks.BARROW_MOSS_CARPET.get())
                || (ModBlocks.GRAVE_MOSS.isBound() && block == ModBlocks.GRAVE_MOSS.get())
                || (ModBlocks.SOOT_VEIL_BLIGHT_CAP.isBound() && block == ModBlocks.SOOT_VEIL_BLIGHT_CAP.get())
                || (ModBlocks.RIME_CAP_MUSHROOM.isBound() && block == ModBlocks.RIME_CAP_MUSHROOM.get())) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(block).getPath();
        return "boreal_heather".equals(path)
                || "barrow_moss_carpet".equals(path)
                || "grave_moss".equals(path)
                || "soot_veil_blight_cap".equals(path)
                || "rime_cap_mushroom".equals(path);
    }
}
