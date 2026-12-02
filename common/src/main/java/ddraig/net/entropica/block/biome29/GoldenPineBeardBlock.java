package ddraig.net.entropica.block.biome29;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Golden Pine-Beard ({@code entropica:golden_pine_beard}) — hanging {@code 1–4} block golden
 * Spore &amp; Taiga beard lichen draping from Silver-Pine &amp; Spore-Wood canopies in
 * 3.29 Spore-Wood Alpine.
 * <ul>
 *   <li>Hangs beneath leaves, logs, {@code golden_spore_polypore}, {@code glaze_cap_mushroom_block},
 *       sturdy ceilings, or another {@link GoldenPineBeardBlock}.</li>
 *   <li>Gently slows descent like a soft woodland veil and grants {@code Invisibility} ({@code 30} ticks,
 *       ambient/icon-free) while sneaking inside for Taiga spore-mist stealth!</li>
 * </ul>
 */
public class GoldenPineBeardBlock extends Block {
    public static final MapCodec<GoldenPineBeardBlock> CODEC = simpleCodec(GoldenPineBeardBlock::new);
    public static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    public static final int MAX_HANG_LENGTH = 4;
    public static final int STEALTH_INVISIBILITY_TICKS = 30;

    public GoldenPineBeardBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos above = pos.above();
        BlockState up = level.getBlockState(above);
        if (up.isAir()) {
            return false;
        }
        Block upBlock = up.getBlock();
        if (upBlock instanceof GoldenPineBeardBlock
                || upBlock instanceof GoldenSporePolyporeBlock
                || upBlock instanceof LeavesBlock) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(upBlock);
        if (key != null) {
            String path = key.getPath();
            if ("golden_spore_polypore".equals(path)
                    || "glaze_cap_mushroom_block".equals(path)
                    || path.contains("leaves")
                    || path.contains("log")
                    || path.contains("wood")) {
                return true;
            }
        }
        if (up.isFaceSturdy(level, above, Direction.DOWN) || up.isCollisionShapeFullBlock(level, above)) {
            return true;
        }
        try {
            return up.is(BlockTags.LEAVES) || up.is(BlockTags.LOGS);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess tickAccess,
                                     BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighborState, RandomSource random) {
        if (direction == Direction.UP && !state.canSurvive(level, pos)) {
            tickAccess.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(12) != 0) {
            return;
        }
        BlockPos below = pos.below();
        if (below.getY() < level.getMinY() || !level.isEmptyBlock(below)) {
            return;
        }
        int length = 1;
        while (length < MAX_HANG_LENGTH && level.getBlockState(pos.above(length)).getBlock() instanceof GoldenPineBeardBlock) {
            length++;
        }
        if (length < MAX_HANG_LENGTH) {
            level.setBlock(below, this.defaultBlockState(), 2);
        }
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier applier, boolean isInside) {
        super.entityInside(state, level, pos, entity, applier, isInside);

        Vec3 dm = entity.getDeltaMovement();
        if (dm.y < -0.14D) {
            entity.setDeltaMovement(dm.x * 0.88D, -0.14D, dm.z * 0.88D);
        }
        entity.resetFallDistance();

        if (!level.isClientSide()
                && entity instanceof LivingEntity living
                && living.isAlive()
                && living.isShiftKeyDown()) {
            living.addEffect(new MobEffectInstance(
                    MobEffects.INVISIBILITY, STEALTH_INVISIBILITY_TICKS, 0, true, false, false));
        }
    }
}
