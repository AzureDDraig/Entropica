package ddraig.net.entropica.block.biome29;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.biome12.CryoSporeCenserBlock;
import ddraig.net.entropica.effect.MycelialWardEffect;
import ddraig.net.entropica.effect.SporeClarityEffect;
import ddraig.net.entropica.item.biome12.SporeFilterMaskItem;
import ddraig.net.entropica.item.biome29.SporeStalkerMoccasinsItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Set;

/**
 * Yellow Spore Pod ({@code entropica:yellow_spore_pod}) — plump golden forest-floor puffball pod
 * of 3.29 Spore-Wood Alpine.
 * <ul>
 *   <li>Survives on grass, dirt, podzol, coarse dirt, moss, {@code frozen_spore_moss},
 *       {@code mycelial_taiga_loam}, {@code golden_spore_polypore}, snow block, stone, tuff, and logs.</li>
 *   <li>Stepping inside without sneaking, native Spore/Taiga fauna immunity, or
 *       {@link SporeStalkerMoccasinsItem} squishes the pod ({@link #DEFLATED} = {@code true}) for
 *       {@code 100} ticks, emitting {@code Redstone 5} and puffing golden spore clouds.</li>
 *   <li>Hostile {@link Enemy} monsters suffer {@code Slowness II} ({@code 60t}) &amp; {@code Blindness} ({@code 60t});
 *       unprotected players/entities receive {@code Nausea} ({@code 80t} = {@code 4s}).</li>
 * </ul>
 */
public class YellowSporePodBlock extends BushBlock {
    public static final MapCodec<YellowSporePodBlock> CODEC = simpleCodec(YellowSporePodBlock::new);
    public static final BooleanProperty DEFLATED = BooleanProperty.create("deflated");

    public static final int REBOUND_TICKS = 100;
    public static final int DEFLATED_REDSTONE_SIGNAL = 5;
    public static final int NAUSEA_TICKS = 80;
    public static final int ENEMY_DEBUFF_TICKS = 60;
    public static final int YELLOW_SPORE_COLOR = 0xEAB308;

    public static final VoxelShape INFLATED_SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 11.0D, 14.0D);
    public static final VoxelShape DEFLATED_SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 6.0D, 14.0D);

    private static final Set<String> VALID_MOD_GROUND_PATHS = Set.of(
            "frozen_spore_moss",
            "mycelial_taiga_loam",
            "golden_spore_polypore",
            "blue_frozen_moss"
    );

    private static final Set<String> EXEMPT_SPORE_TAIGA_FAUNA = Set.of(
            "mycelial_spore_weaver",
            "spore_drifter",
            "arctic_lynx",
            "overgrowth_ovis",
            "amber_weeping_stag",
            "grot"
    );

    public YellowSporePodBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(DEFLATED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DEFLATED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(DEFLATED) ? DEFLATED_SHAPE : INFLATED_SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState floor, BlockGetter level, BlockPos pos) {
        if (floor == null || floor.isAir()) {
            return false;
        }
        if (floor.is(Blocks.GRASS_BLOCK)
                || floor.is(Blocks.DIRT)
                || floor.is(Blocks.PODZOL)
                || floor.is(Blocks.COARSE_DIRT)
                || floor.is(Blocks.MOSS_BLOCK)
                || floor.is(Blocks.PALE_MOSS_BLOCK)
                || floor.is(Blocks.SNOW_BLOCK)
                || floor.is(Blocks.STONE)
                || floor.is(Blocks.TUFF)
                || floor.getBlock() instanceof MycelialTaigaLoamBlock
                || floor.getBlock() instanceof GoldenSporePolyporeBlock) {
            return true;
        }

        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(floor.getBlock());
        if (key != null) {
            String path = key.getPath();
            if (Entropica.MODID.equals(key.getNamespace()) && VALID_MOD_GROUND_PATHS.contains(path)) {
                return true;
            }
            if (path.endsWith("_log") || path.endsWith("_wood")) {
                return true;
            }
        }

        try {
            return floor.is(BlockTags.DIRT) || floor.is(BlockTags.LOGS);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(DEFLATED) ? DEFLATED_REDSTONE_SIGNAL : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return state.getValue(DEFLATED) ? DEFLATED_REDSTONE_SIGNAL : 0;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier applier, boolean isInside) {
        super.entityInside(state, level, pos, entity, applier, isInside);

        if (state.getValue(DEFLATED) || !(entity instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }
        if (living instanceof Player player && player.isSpectator()) {
            return;
        }
        if (living.isSteppingCarefully() || living.isShiftKeyDown()) {
            return;
        }
        if (isNativeSporeTaigaFauna(living) || SporeStalkerMoccasinsItem.hasSporeStalkerMoccasins(living)) {
            return;
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            serverLevel.setBlock(pos, state.setValue(DEFLATED, true), 3);
            serverLevel.updateNeighborsAt(pos, this);
            serverLevel.scheduleTick(pos, this, REBOUND_TICKS);

            serverLevel.playSound(null, pos, SoundEvents.PUFFER_FISH_BLOW_OUT, SoundSource.BLOCKS, 0.70F, 1.15F);
            serverLevel.playSound(null, pos, SoundEvents.MOSS_STEP, SoundSource.BLOCKS, 0.80F, 0.90F);
            serverLevel.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                    pos.getX() + 0.5D, pos.getY() + 0.45D, pos.getZ() + 0.5D,
                    16, 0.35D, 0.25D, 0.35D, 0.04D);
            serverLevel.sendParticles(new DustParticleOptions(YELLOW_SPORE_COLOR, 0.95F),
                    pos.getX() + 0.5D, pos.getY() + 0.45D, pos.getZ() + 0.5D,
                    12, 0.32D, 0.22D, 0.32D, 0.03D);

            if (living instanceof Enemy) {
                living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, ENEMY_DEBUFF_TICKS, 1));
                living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, ENEMY_DEBUFF_TICKS, 0));
            } else if (!(living instanceof Player pl && pl.isCreative()) && !isProtectedFromSporeBurst(level, pos, living)) {
                living.addEffect(new MobEffectInstance(MobEffects.NAUSEA, NAUSEA_TICKS, 0));
            }
        }
    }

    public static boolean isNativeSporeTaigaFauna(LivingEntity living) {
        if (living == null) {
            return false;
        }
        ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(living.getType());
        return key != null && EXEMPT_SPORE_TAIGA_FAUNA.contains(key.getPath());
    }

    public static boolean isProtectedFromSporeBurst(Level level, BlockPos pos, LivingEntity living) {
        return MycelialWardEffect.hasMycelialWard(living)
                || SporeClarityEffect.hasSporeClarity(living)
                || SporeFilterMaskItem.hasSporeFilterMask(living)
                || SporeWardenLanternBlock.isProtectedByLantern(level, pos)
                || CryoSporeCenserBlock.isProtectedByCenser(level, pos);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.is(this)) {
            return;
        }
        if (state.getValue(DEFLATED)) {
            level.setBlock(pos, state.setValue(DEFLATED, false), 3);
            level.updateNeighborsAt(pos, this);
            level.playSound(null, pos, SoundEvents.MOSS_PLACE, SoundSource.BLOCKS, 0.45F, 1.25F);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
        if (state.getValue(DEFLATED)) {
            level.updateNeighborsAt(pos, this);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (!state.getValue(DEFLATED) && random.nextInt(12) == 0) {
            double x = pos.getX() + 0.25D + random.nextDouble() * 0.50D;
            double y = pos.getY() + 0.45D + random.nextDouble() * 0.25D;
            double z = pos.getZ() + 0.25D + random.nextDouble() * 0.50D;
            level.addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, x, y, z, 0.0D, 0.01D, 0.0D);
        }
    }
}
