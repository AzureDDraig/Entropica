package ddraig.net.entropica.block.biome28;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.TempestWardEffect;
import ddraig.net.entropica.item.biome28.GaleAnchorCramponsItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * Fulgurite Bramble ({@code entropica:fulgurite_bramble}) — glassy static-charged storm bramble
 * clinging to windswept ridges in 3.28 Storm-Swept Ridges.
 * <ul>
 *   <li>Survives on Stone, Andesite, Tuff, Gravel, Coarse Dirt, Dirt, Grass, Podzol, Snow Block,
 *       Packed Ice, Blue Ice, and native Fulgurite/Aegis/Zephyr ridge substrates.</li>
 *   <li>When stepped inside or neighbor-changed, sets {@link #PULSED} ({@code powered=true}) for
 *       {@code 20} ticks, emitting {@code Redstone 5} and crackling {@code ELECTRIC_SPARK}s.</li>
 *   <li>Pricks moving uninsulated entities for {@code 1.0F} lightning damage unless sneaking,
 *       native storm fauna, blessed with {@code Tempest Ward}, or wearing insulated crampons/boots.</li>
 * </ul>
 */
public class FulguriteBrambleBlock extends VegetationBlock implements BonemealableBlock {
    public static final MapCodec<FulguriteBrambleBlock> CODEC = simpleCodec(FulguriteBrambleBlock::new);
    public static final BooleanProperty PULSED = BlockStateProperties.POWERED;
    public static final int PULSE_TICKS = 20;
    public static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 13.0D, 14.0D);

    private static final Set<String> VALID_MOD_GROUND_PATHS = Set.of(
            "aegis_plated_stone",
            "fulgurite_block",
            "wind_sheared_fulgurite",
            "charged_fulgurite",
            "zephyr_ice",
            "fulgurite_ice",
            "coarse_gravel"
    );

    private static final Set<String> EXEMPT_STORM_FAUNA_PATHS = Set.of(
            "grot",
            "zephyr_simurgh",
            "storm_kite",
            "cryo_static_hedgehog",
            "patina_ovis",
            "rime_back_ovis",
            "aegis_tortoise",
            "patina_galvanic_ovis"
    );

    public FulguriteBrambleBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(PULSED, false));
    }

    @Override
    protected MapCodec<? extends VegetationBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PULSED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState floor, BlockGetter level, BlockPos pos) {
        if (floor == null || floor.isAir()) {
            return false;
        }
        if (floor.is(Blocks.STONE)
                || floor.is(Blocks.ANDESITE)
                || floor.is(Blocks.TUFF)
                || floor.is(Blocks.GRAVEL)
                || floor.is(Blocks.COARSE_DIRT)
                || floor.is(Blocks.DIRT)
                || floor.is(Blocks.GRASS_BLOCK)
                || floor.is(Blocks.PODZOL)
                || floor.is(Blocks.SNOW_BLOCK)
                || floor.is(Blocks.PACKED_ICE)
                || floor.is(Blocks.BLUE_ICE)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(floor.getBlock());
        if (Entropica.MODID.equals(key.getNamespace()) && VALID_MOD_GROUND_PATHS.contains(key.getPath())) {
            return true;
        }
        try {
            return floor.is(BlockTags.DIRT);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return this.mayPlaceOn(level.getBlockState(below), level, below);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(PULSED) ? 5 : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return state.getValue(PULSED) ? 5 : 0;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
        if (!level.isClientSide()
                && level instanceof ServerLevel serverLevel
                && neighborBlock != this
                && !state.getValue(PULSED)
                && serverLevel.getBlockState(pos).is(this)
                && state.canSurvive(serverLevel, pos)) {
            triggerStaticPulse(serverLevel, pos, state);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.is(this)) {
            return;
        }
        if (state.getValue(PULSED)) {
            level.setBlock(pos, state.setValue(PULSED, false), 3);
            level.updateNeighborsAt(pos, this);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
        if (state.getValue(PULSED)) {
            level.updateNeighborsAt(pos, this);
        }
    }

    public void triggerStaticPulse(ServerLevel level, BlockPos pos, BlockState state) {
        if (!state.getValue(PULSED)) {
            level.setBlock(pos, state.setValue(PULSED, true), 3);
            level.updateNeighborsAt(pos, this);
        }
        level.scheduleTick(pos, this, PULSE_TICKS);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                pos.getX() + 0.5D, pos.getY() + 0.45D, pos.getZ() + 0.5D,
                5, 0.25D, 0.20D, 0.25D, 0.03D);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier applier, boolean isInside) {
        super.entityInside(state, level, pos, entity, applier, isInside);

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel && !state.getValue(PULSED)) {
            triggerStaticPulse(serverLevel, pos, state);
        }

        if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }

        if (isExemptFromBramblePrickle(living)) {
            return;
        }

        entity.makeStuckInBlock(state, new Vec3(0.82D, 0.85D, 0.82D));

        if (level instanceof ServerLevel serverLevel) {
            Vec3 movement = entity.isClientAuthoritative()
                    ? entity.getKnownMovement()
                    : entity.oldPosition().subtract(entity.position());
            if (Math.abs(movement.x()) >= 0.003D || Math.abs(movement.z()) >= 0.003D) {
                living.hurtServer(serverLevel, serverLevel.damageSources().lightningBolt(), 1.0F);
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        living.getX(), living.getY() + 0.35D, living.getZ(),
                        3, 0.18D, 0.12D, 0.18D, 0.02D);
            }
        }
    }

    public static boolean isExemptFromBramblePrickle(LivingEntity living) {
        if (living == null) {
            return true;
        }
        if (living.isSteppingCarefully() || living.isShiftKeyDown()) {
            return true;
        }
        if (living instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return true;
        }
        if (TempestWardEffect.hasTempestWard(living) || GaleAnchorCramponsItem.hasGaleAnchorCrampons(living)) {
            return true;
        }

        ItemStack feet = living.getItemBySlot(EquipmentSlot.FEET);
        if (!feet.isEmpty()) {
            ResourceLocation itemKey = BuiltInRegistries.ITEM.getKey(feet.getItem());
            if (Entropica.MODID.equals(itemKey.getNamespace())
                    && ("cryo_insulated_boots".equals(itemKey.getPath())
                        || "gale_anchor_crampons".equals(itemKey.getPath()))) {
                return true;
            }
        }

        String entityPath = BuiltInRegistries.ENTITY_TYPE.getKey(living.getType()).getPath();
        return EXEMPT_STORM_FAUNA_PATHS.contains(entityPath);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        boolean spread = false;
        for (int i = 0; i < 6; i++) {
            BlockPos target = pos.offset(
                    random.nextInt(5) - 2,
                    random.nextInt(3) - 1,
                    random.nextInt(5) - 2
            );
            if (!target.equals(pos) && level.isEmptyBlock(target) && this.defaultBlockState().canSurvive(level, target)) {
                level.setBlock(target, this.defaultBlockState(), 2);
                spread = true;
                break;
            }
        }
        if (!spread) {
            popResource(level, pos, new ItemStack(this.asItem()));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int chance = state.getValue(PULSED) ? 3 : 10;
        if (random.nextInt(chance) == 0) {
            double x = pos.getX() + 0.22D + random.nextDouble() * 0.56D;
            double y = pos.getY() + 0.22D + random.nextDouble() * 0.52D;
            double z = pos.getZ() + 0.22D + random.nextDouble() * 0.56D;
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, 0.0D, 0.015D, 0.0D);
        }
    }
}
