package ddraig.net.entropica.block.biome26;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.item.biome26.RiftStepBootsItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Set;

/**
 * Null-Field Bramble ({@code entropica:null_field_bramble}) — obsidian-sharp black thorn shrub
 * tipped with violet spatial-nullifying barbs.
 * <ul>
 *   <li>Survives on dirt, Stone, Deepslate, Obsidian, Crying Obsidian, Void Stone, Fissured Void-Rock,
 *       Void Sand, Void-Sand Turf, and Aegis-Plated Stone.</li>
 *   <li>Stepping inside immediately cancels {@code Levitation}, anchoring falling/flung explorers,
 *       while pricking non-sneaking un-booted entities for {@code 1.0F} thorn damage on horizontal motion.</li>
 * </ul>
 */
public class NullFieldBrambleBlock extends VegetationBlock implements BonemealableBlock {
    public static final MapCodec<NullFieldBrambleBlock> CODEC = simpleCodec(NullFieldBrambleBlock::new);
    public static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 13.0D, 14.0D);

    private static final Set<String> VALID_GROUND_PATHS = Set.of(
            "void_stone",
            "fissured_void_rock",
            "void_sand",
            "void_sand_turf",
            "aegis_plated_stone",
            "obsidian_bricks"
    );

    public NullFieldBrambleBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends VegetationBlock> codec() {
        return CODEC;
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
        if (floor.is(Blocks.DIRT)
                || floor.is(Blocks.GRASS_BLOCK)
                || floor.is(Blocks.COARSE_DIRT)
                || floor.is(Blocks.PODZOL)
                || floor.is(Blocks.ROOTED_DIRT)
                || floor.is(Blocks.MYCELIUM)
                || floor.is(Blocks.MOSS_BLOCK)
                || floor.is(Blocks.STONE)
                || floor.is(Blocks.DEEPSLATE)
                || floor.is(Blocks.OBSIDIAN)
                || floor.is(Blocks.CRYING_OBSIDIAN)
                || floor.is(Blocks.END_STONE)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(floor.getBlock()).getPath();
        if (VALID_GROUND_PATHS.contains(path)) {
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
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier applier, boolean isInside) {
        super.entityInside(state, level, pos, entity, applier, isInside);
        if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }

        // Immediately cancel Levitation & cushion gravity-shear drop
        if (!level.isClientSide() && living.hasEffect(MobEffects.LEVITATION)) {
            living.removeEffect(MobEffects.LEVITATION);
            living.resetFallDistance();
        }

        if (living.isSteppingCarefully()
                || RiftStepBootsItem.hasRiftBoots(living)
                || VoidGravityTrapBlock.isVoidOrAegisFauna(living)) {
            return;
        }

        entity.makeStuckInBlock(state, new Vec3(0.80D, 0.85D, 0.80D));

        if (level instanceof ServerLevel serverLevel) {
            Vec3 movement = entity.isClientAuthoritative()
                    ? entity.getKnownMovement()
                    : entity.oldPosition().subtract(entity.position());
            if (Math.abs(movement.x()) >= 0.003D || Math.abs(movement.z()) >= 0.003D) {
                living.hurtServer(serverLevel, serverLevel.damageSources().sweetBerryBush(), 1.0F);
            }
        }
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
        if (random.nextInt(12) == 0) {
            double x = pos.getX() + 0.25D + random.nextDouble() * 0.50D;
            double y = pos.getY() + 0.25D + random.nextDouble() * 0.45D;
            double z = pos.getZ() + 0.25D + random.nextDouble() * 0.50D;
            level.addParticle(ParticleTypes.PORTAL, x, y, z, 0.0D, 0.02D, 0.0D);
        }
    }
}
