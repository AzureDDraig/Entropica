package ddraig.net.entropica.block.biome31;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.biome10.VitaeSpringStoneBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Set;

/**
 * Amber Sundew ({@code entropica:amber_sundew}) — glistening resin-dewed Oasis &amp; Taiga Materia
 * rosette plant of 3.31 Amber Pine-Vale.
 * <p>
 * Snags pest arthropods ({@link Spider}, {@link Silverfish}, {@link Endermite} — never Bees)
 * in sticky golden droplets, inflicting {@code Slowness II}.
 */
public class AmberSundewBlock extends BushBlock {

    public static final MapCodec<AmberSundewBlock> CODEC = simpleCodec(AmberSundewBlock::new);
    public static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 11.0D, 14.0D);

    public static final int PEST_SLOWNESS_TICKS = 50;
    public static final int PEST_SLOWNESS_AMPLIFIER = 1;
    public static final int AMBER_DEW_GLINT_COLOR = 0xFBBF24;

    private static final DustParticleOptions AMBER_DEW_DUST =
            new DustParticleOptions(AMBER_DEW_GLINT_COLOR, 0.65F);

    private static final Set<String> VALID_MOD_GROUND_PATHS = Set.of(
            "resinous_pine_duff",
            "seeping_pine_pitch",
            "vitae_spring_stone"
    );

    public AmberSundewBlock(Properties properties) {
        super(properties);
    }

    @SuppressWarnings("unchecked")
    @Override
    public MapCodec<BushBlock> codec() {
        return (MapCodec<BushBlock>) (MapCodec<?>) CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        if (state == null || state.isAir()) {
            return false;
        }
        Block block = state.getBlock();
        if (state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.MUD)
                || state.is(Blocks.STONE)
                || state.is(Blocks.GRANITE)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.MOSSY_COBBLESTONE)
                || block instanceof ResinousPineDuffBlock
                || block instanceof SeepingPinePitchBlock
                || block instanceof VitaeSpringStoneBlock) {
            return true;
        }

        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
        if (key != null && Entropica.MODID.equals(key.getNamespace()) && VALID_MOD_GROUND_PATHS.contains(key.getPath())) {
            return true;
        }

        try {
            return state.is(BlockTags.DIRT);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier applier, boolean isInside) {
        super.entityInside(state, level, pos, entity, applier, isInside);

        if (!(entity instanceof LivingEntity living) || !living.isAlive() || living.isSpectator()) {
            return;
        }
        if (!isHostilePestArthropod(living)) {
            return;
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            living.addEffect(new MobEffectInstance(
                    MobEffects.SLOWNESS, PEST_SLOWNESS_TICKS, PEST_SLOWNESS_AMPLIFIER, false, true, true));

            if (level.getGameTime() % 10L == 0L) {
                serverLevel.sendParticles(
                        AMBER_DEW_DUST,
                        pos.getX() + 0.5D,
                        pos.getY() + 0.35D,
                        pos.getZ() + 0.5D,
                        2,
                        0.22D,
                        0.14D,
                        0.22D,
                        0.01D
                );
            }
        }
    }

    public static boolean isHostilePestArthropod(LivingEntity living) {
        if (living == null || living.getType() == EntityType.BEE) {
            return false;
        }
        ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(living.getType());
        if (key != null && "bee".equals(key.getPath())) {
            return false;
        }
        return living instanceof Spider
                || living instanceof Silverfish
                || living instanceof Endermite;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(10) != 0) {
            return;
        }
        double x = pos.getX() + 0.25D + random.nextDouble() * 0.50D;
        double y = pos.getY() + 0.30D + random.nextDouble() * 0.40D;
        double z = pos.getZ() + 0.25D + random.nextDouble() * 0.50D;
        level.addParticle(AMBER_DEW_DUST, x, y, z, 0.0D, 0.008D, 0.0D);
    }
}
