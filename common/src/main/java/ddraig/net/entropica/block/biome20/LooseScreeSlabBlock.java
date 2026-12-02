package ddraig.net.entropica.block.biome20;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.block.biome1.ShieldingBrambleBlock;
import ddraig.net.entropica.effect.BastionPoiseEffect;
import ddraig.net.entropica.item.biome20.RunicScreeMattockItem;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.jetbrains.annotations.Nullable;

/**
 * Loose Scree Slab — angular dusty-indigo slate & fractured quartz talus slab implementing
 * 3.20 Cragged Scree's signature "Gravel Slides: Slabs of gravel that fall when stepped on".
 * Collapses after a brief 6-tick pebble rattle unless reinforced by nearby Shielding Bramble (within 2 blocks),
 * stabilized by an Aegis Scree Lantern (within 16 blocks), placed while sneaking (REINFORCED = true),
 * or traversed with sneaking, Bastion Poise, Cloud-Step Crampons, or a held Runic Scree Mattock.
 */
public class LooseScreeSlabBlock extends SlabBlock {
    public static final MapCodec<LooseScreeSlabBlock> CODEC = simpleCodec(LooseScreeSlabBlock::new);
    public static final BooleanProperty REINFORCED = BooleanProperty.create("reinforced");
    public static final int SLIDE_DELAY_TICKS = 6;

    public LooseScreeSlabBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(REINFORCED, false));
    }

    @Override
    public MapCodec<? extends SlabBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(REINFORCED);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState placed = super.getStateForPlacement(context);
        if (placed != null && context.getPlayer() != null && context.getPlayer().isShiftKeyDown()) {
            placed = placed.setValue(REINFORCED, true);
        }
        return placed;
    }

    public static boolean isSureFootedOnScree(Entity entity) {
        if (entity == null || entity.isSteppingCarefully()) {
            return true;
        }
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return true;
        }
        String typePath = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
        if ("aegis_tortoise".equals(typePath)
                || "rime_back_ovis".equals(typePath)
                || "patina_ovis".equals(typePath)) {
            return true;
        }
        if (entity instanceof LivingEntity living) {
            if (BastionPoiseEffect.hasBastionPoise(living) || RunicScreeMattockItem.isHoldingMattock(living)) {
                return true;
            }
            if (ModItems.CLOUD_STEP_CRAMPONS.isBound()
                    && living.getItemBySlot(EquipmentSlot.FEET).is(ModItems.CLOUD_STEP_CRAMPONS.get())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isStabilized(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.hasProperty(REINFORCED) && state.getValue(REINFORCED)) {
            return true;
        }
        if (ShieldingBrambleBlock.reinforcesScreeAt(level, pos)) {
            return true;
        }
        return AegisScreeLanternBlock.isWithinStabilizeRadius(level, pos, AegisScreeLanternBlock.STABILIZE_RADIUS);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (level.isClientSide()
                || !(level instanceof ServerLevel serverLevel)
                || !(entity instanceof LivingEntity)
                || isSureFootedOnScree(entity)) {
            return;
        }
        if (isStabilized(serverLevel, pos, state)) {
            return;
        }
        if (canSlideOrFallFrom(serverLevel, pos) && !serverLevel.getBlockTicks().hasScheduledTick(pos, this)) {
            serverLevel.playSound(null, pos, SoundEvents.GRAVEL_HIT, SoundSource.BLOCKS, 0.75F, 0.85F);
            serverLevel.sendParticles(ParticleTypes.ASH,
                    pos.getX() + 0.5D, pos.getY() + 0.55D, pos.getZ() + 0.5D,
                    6, 0.28D, 0.08D, 0.28D, 0.02D);
            serverLevel.scheduleTick(pos, this, SLIDE_DELAY_TICKS);
        }
    }

    private static boolean canSlideOrFallFrom(ServerLevel level, BlockPos pos) {
        if (pos.getY() <= level.getMinY()) {
            return false;
        }
        if (FallingBlock.isFree(level.getBlockState(pos.below()))) {
            return true;
        }
        // Check 45-degree downhill talus drop-offs so scree slides down steep slopes!
        for (Direction horiz : Direction.Plane.HORIZONTAL) {
            BlockPos side = pos.relative(horiz);
            if (level.getBlockState(side).isAir() && FallingBlock.isFree(level.getBlockState(side.below()))) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.is(this) || isStabilized(level, pos, state)) {
            return;
        }
        BlockState fallState = state.getValue(TYPE) == SlabType.TOP
                ? state.setValue(TYPE, SlabType.BOTTOM)
                : state;

        boolean collapsed = false;
        if (pos.getY() > level.getMinY() && FallingBlock.isFree(level.getBlockState(pos.below()))) {
            FallingBlockEntity.fall(level, pos, fallState);
            collapsed = true;
        } else {
            for (Direction horiz : Direction.Plane.HORIZONTAL) {
                BlockPos side = pos.relative(horiz);
                if (level.getBlockState(side).isAir() && FallingBlock.isFree(level.getBlockState(side.below()))) {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    FallingBlockEntity.fall(level, side, fallState.setValue(WATERLOGGED, false));
                    collapsed = true;
                    break;
                }
            }
        }

        if (collapsed) {
            level.playSound(null, pos, SoundEvents.GRAVEL_BREAK, SoundSource.BLOCKS, 0.85F, 0.92F);
            // Cascade adjacent unstabilized Loose Scree Slabs within 1 block for authentic gravel slides!
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) {
                            continue;
                        }
                        BlockPos nb = pos.offset(dx, dy, dz);
                        BlockState nbState = level.getBlockState(nb);
                        if (nbState.is(this)
                                && !isStabilized(level, nb, nbState)
                                && !level.getBlockTicks().hasScheduledTick(nb, this)) {
                            level.scheduleTick(nb, this, SLIDE_DELAY_TICKS + random.nextInt(4));
                        }
                    }
                }
            }
        }
    }
}
