package ddraig.net.entropica.block.biome35;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Zephyr Ribbon-Vine ({@code entropica:zephyr_ribbon_vine}) — End-Tip block of the 2-block
 * Glow-Berry-style hanging alpine ribbon-vine of {@code 3.35 Aura Alpine} ({@code berries=false/true}).
 * <ul>
 *   <li>Pairs seamlessly at {@code y=15} with {@link ZephyrRibbonVinePlantBlock} ({@code y=0}).</li>
 *   <li>Natural downward growth rolls {@code ~35%} pearl-lit ({@code berries=true}, {@code Light 6})
 *       and {@code ~65%} bare ({@code berries=false}, {@code Light 2}).</li>
 *   <li>Right-clicking a pearl-lit segment harvests {@code 1x entropica:gale_nectar} and resets to bare.</li>
 * </ul>
 */
public class ZephyrRibbonVineBlock extends GrowingPlantHeadBlock {

    public static final MapCodec<ZephyrRibbonVineBlock> CODEC = simpleCodec(ZephyrRibbonVineBlock::new);
    public static final BooleanProperty BERRIES = BlockStateProperties.BERRIES;
    protected static final VoxelShape SHAPE = Block.box(2.0D, 2.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    private static final float MIXED_PEARL_CHANCE = 0.35F;

    private static final DustParticleOptions ZEPHYR_PEARL_SPARK =
            new DustParticleOptions(0x6CD8F8, 0.60F);

    public ZephyrRibbonVineBlock(Properties properties) {
        super(properties, Direction.DOWN, SHAPE, false, 0.10D);
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(BERRIES, false));
    }

    @Override
    protected MapCodec<? extends GrowingPlantHeadBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BERRIES);
    }

    @Override
    protected int getBlocksToGrowWhenBonemealed(RandomSource random) {
        return 1;
    }

    @Override
    protected boolean canGrowInto(BlockState state) {
        return state.isAir();
    }

    @Override
    protected Block getBodyBlock() {
        return BuiltInRegistries.BLOCK.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_ribbon_vine_plant"));
    }

    @Override
    protected BlockState updateBodyAfterConvertedFromHead(BlockState headState, BlockState bodyState) {
        return bodyState.setValue(BERRIES, headState.getValue(BERRIES));
    }

    @Override
    protected BlockState getGrowIntoState(BlockState state, RandomSource random) {
        return super.getGrowIntoState(state, random)
                .setValue(BERRIES, random.nextFloat() < MIXED_PEARL_CHANCE);
    }

    @Override
    protected boolean canAttachTo(BlockState state) {
        return !state.isAir();
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos abovePos = pos.above();
        BlockState aboveState = level.getBlockState(abovePos);
        if (aboveState.is(this) || aboveState.is(this.getBodyBlock())) {
            return true;
        }
        return canHangBeneath(aboveState, level, abovePos);
    }

    static boolean canHangBeneath(BlockState aboveState, LevelReader level, BlockPos abovePos) {
        if (aboveState == null || aboveState.isAir()) {
            return false;
        }
        if (aboveState.isFaceSturdy(level, abovePos, Direction.DOWN)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(aboveState.getBlock());
        if (key != null) {
            String path = key.getPath();
            if (path.endsWith("_leaves")
                    || "zephyr_ice".equals(path)
                    || "cloud_bank_block".equals(path)
                    || "aegis_plated_stone".equals(path)
                    || "aegis_quartz_block".equals(path)) {
                return true;
            }
        }
        try {
            return aboveState.is(BlockTags.LEAVES) || aboveState.is(BlockTags.ICE);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (state.getValue(BERRIES)) {
            if (!level.isClientSide() && ModItems.GALE_NECTAR.isBound()) {
                popResource(level, pos, new ItemStack(ModItems.GALE_NECTAR.get()));
                level.playSound(null, pos, SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 1.20F);
                level.setBlock(pos, state.setValue(BERRIES, false), 2);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        if (!state.getValue(BERRIES) && random.nextBoolean()) {
            level.setBlock(pos, state.setValue(BERRIES, true), 2);
        } else {
            super.performBonemeal(level, random, pos, state);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (state.getValue(BERRIES) && random.nextInt(6) == 0) {
            double x = pos.getX() + 0.30D + random.nextDouble() * 0.40D;
            double y = pos.getY() + 0.20D + random.nextDouble() * 0.55D;
            double z = pos.getZ() + 0.30D + random.nextDouble() * 0.40D;
            level.addParticle(ZEPHYR_PEARL_SPARK, x, y, z, 0.006D, -0.004D, 0.004D);
        }
    }
}
