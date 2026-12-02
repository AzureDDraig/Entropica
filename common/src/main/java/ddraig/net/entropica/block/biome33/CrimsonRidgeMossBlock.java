package ddraig.net.entropica.block.biome33;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Crimson Ridge-Moss ({@code entropica:crimson_ridge_moss}) — Velvet Carmine Cushion-Moss
 * ground cover of {@code 3.33 Blood-Stone Ridges} ({@code Light 2}, {@code 0} hazard).
 * <ul>
 *   <li>{@code fallOn}: cushions {@code 35%} of fall damage ({@code 0.65F} damage multiplier).</li>
 *   <li>{@code stepOn}: gently eases alpine chill ({@code -5} freeze ticks).</li>
 *   <li>{@link BonemealableBlock}: spreads onto adjacent {@code sanguine_stone}, {@code red_terracotta},
 *       {@code terracotta}, {@code tuff}, or {@code stone} and sprouts Sanguine &amp; Aegis ridge flora.</li>
 * </ul>
 */
public class CrimsonRidgeMossBlock extends Block implements BonemealableBlock {

    public static final MapCodec<CrimsonRidgeMossBlock> CODEC = simpleCodec(CrimsonRidgeMossBlock::new);

    private static final DustParticleOptions CARMINE_SPORE_MOTE = new DustParticleOptions(0xC82337, 0.68F);

    private static final ResourceLocation SANGUINE_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_stone");
    private static final String[] SPROUT_FLORA_IDS = {
            "crimson_vein_fern",
            "sanguine_chalice_bloom",
            "hematite_spurge",
            "red_algae",
            "aegis_rose"
    };

    public CrimsonRidgeMossBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, 0.65F, level.damageSources().fall());
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (entity instanceof LivingEntity living && living.getTicksFrozen() > 0) {
            living.setTicksFrozen(Math.max(0, living.getTicksFrozen() - 5));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(40) == 0 && level.isEmptyBlock(pos.above())) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() + 1.04D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            level.addParticle(CARMINE_SPORE_MOTE, x, y, z, 0.0D, 0.012D, 0.0D);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return level.getBlockState(pos.above()).isAir();
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        Block sanguineStone = BuiltInRegistries.BLOCK.getOptional(SANGUINE_STONE_ID).orElse(Blocks.RED_TERRACOTTA);

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) + Math.abs(dz) > 3) {
                    continue;
                }
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos targetPos = pos.offset(dx, dy, dz);
                    BlockPos abovePos = targetPos.above();
                    if (!level.getBlockState(abovePos).isAir()) {
                        continue;
                    }
                    BlockState targetState = level.getBlockState(targetPos);
                    if (canConvertToMoss(targetState, sanguineStone) && random.nextFloat() < 0.55F) {
                        level.setBlock(targetPos, this.defaultBlockState(), 3);
                        targetState = this.defaultBlockState();
                    }
                    if (targetState.is(this) && random.nextFloat() < 0.28F) {
                        String floraId = SPROUT_FLORA_IDS[random.nextInt(SPROUT_FLORA_IDS.length)];
                        BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, floraId))
                                .ifPresent(floraBlock -> {
                                    BlockState floraState = floraBlock.defaultBlockState();
                                    if (floraState.canSurvive(level, abovePos)) {
                                        level.setBlock(abovePos, floraState, 3);
                                    }
                                });
                    }
                }
            }
        }
    }

    private static boolean canConvertToMoss(BlockState state, Block sanguineStone) {
        return state.is(sanguineStone)
                || state.is(Blocks.RED_TERRACOTTA)
                || state.is(Blocks.TERRACOTTA)
                || state.is(Blocks.STONE)
                || state.is(Blocks.TUFF);
    }
}
