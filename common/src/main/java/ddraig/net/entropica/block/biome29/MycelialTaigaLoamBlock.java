package ddraig.net.entropica.block.biome29;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;

/**
 * Mycelial Taiga Loam ({@code entropica:mycelial_taiga_loam}) — warm, golden hyphae-threaded
 * Spore &amp; Taiga Materia forest-floor earth of 3.29 Spore-Wood Alpine ({@code Light 2},
 * completely safe to walk on with zero nausea hazard).
 * <ul>
 *   <li>{@code fallOn}: cushions fall damage to {@code 0.75F} ({@code 25%} reduction).</li>
 *   <li>{@code randomTick}: {@code 1-in-6} chance to gently nurture a {@link BonemealableBlock}
 *       directly above, or spread nearby mushrooms, {@code yellow_spore_pod}, {@code silver_wintergreen},
 *       or saplings onto empty loam above.</li>
 * </ul>
 */
public class MycelialTaigaLoamBlock extends Block {
    public static final MapCodec<MycelialTaigaLoamBlock> CODEC = simpleCodec(MycelialTaigaLoamBlock::new);
    public static final float FALL_DAMAGE_MULTIPLIER = 0.75F;

    private static final Set<String> SPREADABLE_MOD_FLORA_PATHS = Set.of(
            "yellow_spore_pod",
            "silver_wintergreen",
            "mycelial_spore_cap",
            "cinder_spore_mushroom"
    );

    public MycelialTaigaLoamBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, FALL_DAMAGE_MULTIPLIER, level.damageSources().fall());
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(6) != 0) {
            return;
        }

        BlockPos above = pos.above();
        BlockState aboveState = level.getBlockState(above);

        if (!aboveState.isAir()) {
            if (aboveState.getBlock() instanceof BonemealableBlock growable
                    && growable.isValidBonemealTarget(level, above, aboveState)
                    && growable.isBonemealSuccess(level, random, above, aboveState)) {
                growable.performBonemeal(level, random, above, aboveState);
                level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                        above.getX() + 0.5D, above.getY() + 0.35D, above.getZ() + 0.5D,
                        3, 0.22D, 0.14D, 0.22D, 0.01D);
            }
            return;
        }

        // Count nearby flora so natural loam spreading stays tasteful and non-overcrowded
        int nearbyFlora = 0;
        BlockState candidateSeed = null;
        for (int attempt = 0; attempt < 8; attempt++) {
            BlockPos scanPos = above.offset(
                    random.nextInt(5) - 2,
                    random.nextInt(3) - 1,
                    random.nextInt(5) - 2
            );
            if (!level.hasChunkAt(scanPos)) {
                continue;
            }
            BlockState scanState = level.getBlockState(scanPos);
            if (isSpreadableAlpineFlora(scanState)) {
                nearbyFlora++;
                if (candidateSeed == null) {
                    candidateSeed = scanState.getBlock().defaultBlockState();
                }
            }
        }

        if (candidateSeed != null && nearbyFlora < 4 && candidateSeed.canSurvive(level, above)) {
            level.setBlock(above, candidateSeed, 2);
            level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                    above.getX() + 0.5D, above.getY() + 0.25D, above.getZ() + 0.5D,
                    4, 0.24D, 0.12D, 0.24D, 0.01D);
        }
    }

    public static boolean isSpreadableAlpineFlora(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        Block block = state.getBlock();
        if (block instanceof MushroomBlock
                || block instanceof SaplingBlock
                || block instanceof YellowSporePodBlock
                || state.is(Blocks.BROWN_MUSHROOM)
                || state.is(Blocks.RED_MUSHROOM)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
        if (key != null) {
            String path = key.getPath();
            if (Entropica.MODID.equals(key.getNamespace())
                    && (SPREADABLE_MOD_FLORA_PATHS.contains(path) || path.endsWith("_sapling"))) {
                return true;
            }
        }
        try {
            return state.is(BlockTags.SAPLINGS);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(18) == 0 && level.getBlockState(pos.above()).isAir()) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() + 1.03D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            level.addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, x, y, z, 0.0D, 0.01D, 0.0D);
        }
    }
}
