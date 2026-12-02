package ddraig.net.entropica.block.biome21;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.effect.UmbralAegisEffect;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Eclipse Ridge Lantern (entropica:eclipse_ridge_lantern) — standing & hanging ridge-warden
 * lantern framed in dark basalt and ghostly-silver Eidolite corona pillars around a violet-cyan
 * Eclipse/Aegis core (parent model crypt_siphon_lantern, Light 15, waterloggable).
 * Grants nearby players brief Umbral Aegis (6s), clears Blindness & Darkness, and outlines
 * shadow-prowling hostile monsters (<= 5 blockLight) within 14 blocks with Glowing without a BlockEntity.
 */
public class EclipseRidgeLanternBlock extends LanternBlock {
    public static final MapCodec<EclipseRidgeLanternBlock> CODEC = simpleCodec(EclipseRidgeLanternBlock::new);
    public static final BooleanProperty HANGING = BlockStateProperties.HANGING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public static final double DEFAULT_WARD_RADIUS = 16.0D;
    public static final double SHADOW_OUTLINE_RADIUS = 14.0D;
    public static final int SHADOW_BLOCK_LIGHT_MAX = 5;

    protected static final VoxelShape STANDING_SHAPE = Block.box(4.25D, 0.0D, 4.25D, 11.75D, 11.25D, 11.75D);
    protected static final VoxelShape HANGING_SHAPE = Block.box(4.25D, 1.0D, 4.25D, 11.75D, 16.0D, 11.75D);

    private static final Map<ResourceKey<Level>, Set<BlockPos>> ACTIVE_LANTERNS = new ConcurrentHashMap<>();

    public EclipseRidgeLanternBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends LanternBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HANGING) ? HANGING_SHAPE : STANDING_SHAPE;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        boolean waterlogged = fluidState.getType() == Fluids.WATER;
        Direction clickedFace = context.getClickedFace();

        if (clickedFace == Direction.DOWN) {
            BlockState hangingState = this.defaultBlockState()
                    .setValue(HANGING, true)
                    .setValue(WATERLOGGED, waterlogged);
            if (hangingState.canSurvive(context.getLevel(), context.getClickedPos())) {
                return hangingState;
            }
        } else if (clickedFace == Direction.UP) {
            BlockState standingState = this.defaultBlockState()
                    .setValue(HANGING, false)
                    .setValue(WATERLOGGED, waterlogged);
            if (standingState.canSurvive(context.getLevel(), context.getClickedPos())) {
                return standingState;
            }
        }
        return super.getStateForPlacement(context);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            registerLantern(serverLevel.dimension(), pos);
            pulseEclipseRidgeAura(serverLevel, pos);
            serverLevel.scheduleTick(pos, this, 40);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
        unregisterLantern(level.dimension(), pos);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        registerLantern(level.dimension(), pos);
        pulseEclipseRidgeAura(level, pos);
        level.scheduleTick(pos, this, 40);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.is(this)) {
            return;
        }
        registerLantern(level.dimension(), pos);
        pulseEclipseRidgeAura(level, pos);
        level.scheduleTick(pos, this, 40);
    }

    private static void registerLantern(ResourceKey<Level> dimension, BlockPos pos) {
        ACTIVE_LANTERNS.computeIfAbsent(dimension, k -> ConcurrentHashMap.newKeySet()).add(pos.immutable());
    }

    private static void unregisterLantern(ResourceKey<Level> dimension, BlockPos pos) {
        Set<BlockPos> set = ACTIVE_LANTERNS.get(dimension);
        if (set != null) {
            set.remove(pos);
        }
    }

    public static void pulseEclipseRidgeAura(ServerLevel level, BlockPos pos) {
        AABB shelterBox = new AABB(pos).inflate(DEFAULT_WARD_RADIUS);
        List<Player> players = level.getEntitiesOfClass(Player.class, shelterBox,
                p -> p.isAlive() && !p.isSpectator());
        Holder<MobEffect> umbralAegisHolder = UmbralAegisEffect.resolveHolder();
        for (Player player : players) {
            if (player.hasEffect(MobEffects.BLINDNESS)) {
                player.removeEffect(MobEffects.BLINDNESS);
            }
            if (player.hasEffect(MobEffects.DARKNESS)) {
                player.removeEffect(MobEffects.DARKNESS);
            }
            if (umbralAegisHolder != null) {
                player.addEffect(new MobEffectInstance(umbralAegisHolder, 120, 0, true, false, true));
            }
        }

        AABB shadowBox = new AABB(pos).inflate(SHADOW_OUTLINE_RADIUS);
        List<LivingEntity> hostiles = level.getEntitiesOfClass(LivingEntity.class, shadowBox,
                e -> (e instanceof Monster || e instanceof Enemy) && e.isAlive() && !e.isSpectator());
        for (LivingEntity monster : hostiles) {
            BlockPos mobPos = monster.blockPosition();
            if (level.getBrightness(LightLayer.BLOCK, mobPos) <= SHADOW_BLOCK_LIGHT_MAX) {
                monster.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0, true, false, true));
            }
        }
    }

    /**
     * Checks whether {@code pos} lies within {@code radius} blocks of an active Eclipse Ridge Lantern,
     * backed by chunk-section palette verification so worldgen-placed lanterns ward gloom immediately.
     */
    public static boolean isWithinWardRadius(ServerLevel level, BlockPos pos, double radius) {
        if (level == null || pos == null || radius <= 0.0D || !ModBlocks.ECLIPSE_RIDGE_LANTERN.isBound()) {
            return false;
        }
        Block lanternBlock = ModBlocks.ECLIPSE_RIDGE_LANTERN.get();
        double maxDistSq = radius * radius;
        ResourceKey<Level> dim = level.dimension();

        Set<BlockPos> tracked = ACTIVE_LANTERNS.get(dim);
        if (tracked != null && !tracked.isEmpty()) {
            Iterator<BlockPos> it = tracked.iterator();
            while (it.hasNext()) {
                BlockPos p = it.next();
                if (p.distSqr(pos) <= maxDistSq) {
                    if (!level.isLoaded(p)) {
                        continue;
                    }
                    if (level.getBlockState(p).is(lanternBlock)) {
                        return true;
                    } else {
                        it.remove();
                    }
                }
            }
        }

        int r = Mth.ceil(radius);
        int minChunkX = (pos.getX() - r) >> 4;
        int maxChunkX = (pos.getX() + r) >> 4;
        int minChunkZ = (pos.getZ() - r) >> 4;
        int maxChunkZ = (pos.getZ() + r) >> 4;
        int minY = Math.max(level.getMinY(), pos.getY() - r);
        int maxY = Math.min(level.getMaxY() - 1, pos.getY() + r);
        if (minY > maxY) {
            return false;
        }
        int minSecIdx = level.getSectionIndex(minY);
        int maxSecIdx = level.getSectionIndex(maxY);

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                LevelChunk chunk = level.getChunk(cx, cz);
                LevelChunkSection[] sections = chunk.getSections();
                for (int secIdx = Math.max(0, minSecIdx); secIdx <= Math.min(sections.length - 1, maxSecIdx); secIdx++) {
                    LevelChunkSection section = sections[secIdx];
                    if (section == null || section.hasOnlyAir() || !section.maybeHas(s -> s.is(lanternBlock))) {
                        continue;
                    }
                    int baseX = cx << 4;
                    int baseY = level.getSectionYFromSectionIndex(secIdx) << 4;
                    int baseZ = cz << 4;
                    boolean foundInRadius = false;
                    for (int ly = 0; ly < 16; ly++) {
                        for (int lx = 0; lx < 16; lx++) {
                            for (int lz = 0; lz < 16; lz++) {
                                if (section.getBlockState(lx, ly, lz).is(lanternBlock)) {
                                    BlockPos foundPos = new BlockPos(baseX + lx, baseY + ly, baseZ + lz);
                                    registerLantern(dim, foundPos);
                                    if (foundPos.distSqr(pos) <= maxDistSq) {
                                        foundInRadius = true;
                                    }
                                }
                            }
                        }
                    }
                    if (foundInRadius) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            registerLantern(serverLevel.dimension(), pos);
            pulseEclipseRidgeAura(serverLevel, pos);
            if (!serverLevel.getBlockTicks().hasScheduledTick(pos, this)) {
                serverLevel.scheduleTick(pos, this, 40);
            }
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.85F, 1.22F);
            serverLevel.playSound(null, pos, SoundEvents.LANTERN_HIT, SoundSource.BLOCKS, 0.65F, 1.15F);
            serverLevel.sendParticles(new DustParticleOptions(0x7C3AED, 0.85F),
                    pos.getX() + 0.5D, pos.getY() + 0.45D, pos.getZ() + 0.5D,
                    6, 0.22D, 0.22D, 0.22D, 0.02D);
            serverLevel.sendParticles(new DustParticleOptions(0x67E8F9, 0.75F),
                    pos.getX() + 0.5D, pos.getY() + 0.45D, pos.getZ() + 0.5D,
                    4, 0.20D, 0.20D, 0.20D, 0.02D);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(5) == 0) {
            double yBase = state.getValue(HANGING) ? 0.36D : 0.30D;
            double x = pos.getX() + 0.35D + random.nextDouble() * 0.30D;
            double y = pos.getY() + yBase + random.nextDouble() * 0.28D;
            double z = pos.getZ() + 0.35D + random.nextDouble() * 0.30D;
            int roll = random.nextInt(3);
            if (roll == 0) {
                level.addParticle(new DustParticleOptions(0x8B5CF6, 0.70F), x, y, z, 0.0D, 0.012D, 0.0D);
            } else if (roll == 1) {
                level.addParticle(new DustParticleOptions(0x67E8F9, 0.65F), x, y, z, 0.0D, 0.012D, 0.0D);
            } else {
                level.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0D, 0.01D, 0.0D);
            }
        }
    }
}
