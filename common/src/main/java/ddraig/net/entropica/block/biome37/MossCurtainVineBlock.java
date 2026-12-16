package ddraig.net.entropica.block.biome37;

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
 * Moss-Curtain Vine ({@code entropica:moss_curtain_vine}) — End-Tip block of the 2-block
 * Glow-Berry-style hanging oak &amp; parasol moss curtain of {@code 4.37 Mossy Meadow},
 * {@code 4.38 Whispering Grove}, and {@code 4.45 Spore Orchard}
 * ({@code berries=false/true}, {@code Light 2 / 6}).
 * <ul>
 *   <li>Pairs seamlessly with {@link MossCurtainVinePlantBlock}.</li>
 *   <li>Natural growth rolls {@code ~35%} golden-nectar-lit ({@code berries=true}, {@code Light 6})
 *       and {@code ~65%} bare Viridian Clover moss ({@code berries=false}, {@code Light 2}).</li>
 *   <li>Right-clicking a golden-lit droplet picks {@code 1x entropica:vitae_nectar} and resets to bare.</li>
 * </ul>
 */
public class MossCurtainVineBlock extends GrowingPlantHeadBlock {

    public static final MapCodec<MossCurtainVineBlock> CODEC = simpleCodec(MossCurtainVineBlock::new);
    public static final BooleanProperty BERRIES = BlockStateProperties.BERRIES;
    protected static final VoxelShape SHAPE = Block.box(2.0D, 2.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    private static final float MIXED_DROPLET_CHANCE = 0.35F;

    private static final DustParticleOptions GOLDEN_POLLEN_DROP =
            new DustParticleOptions(0xF6CC44, 0.56F);

    public MossCurtainVineBlock(Properties properties) {
        super(properties, Direction.DOWN, SHAPE, false, 0.10D);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(AGE, 0)
                .setValue(BERRIES, false));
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
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "moss_curtain_vine_plant"));
    }

    @Override
    protected BlockState updateBodyAfterConvertedFromHead(BlockState headState, BlockState bodyState) {
        return bodyState.setValue(BERRIES, headState.getValue(BERRIES));
    }

    @Override
    protected BlockState getGrowIntoState(BlockState state, RandomSource random) {
        return super.getGrowIntoState(state, random)
                .setValue(BERRIES, random.nextFloat() < MIXED_DROPLET_CHANCE);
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
                    || path.endsWith("_log")
                    || path.endsWith("_wood")
                    || "vitae_moss".equals(path)
                    || "overgrown_stone".equals(path)
                    || "verdant_parasol_cap_block".equals(path)
                    || "verdant_parasol_gill_block".equals(path)) {
                return true;
            }
        }
        try {
            return aboveState.is(BlockTags.LEAVES) || aboveState.is(BlockTags.LOGS);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (state.getValue(BERRIES)) {
            if (!level.isClientSide() && ModItems.VITAE_NECTAR.isBound()) {
                popResource(level, pos, new ItemStack(ModItems.VITAE_NECTAR.get()));
                level.playSound(null, pos, SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 1.12F);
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
            BlockPos belowPos = pos.below();
            if (level.getBlockState(belowPos).isAir()) {
                int age = Math.min(25, state.getValue(AGE) + 1);
                level.setBlock(pos, this.updateBodyAfterConvertedFromHead(state, this.getBodyBlock().defaultBlockState()), 2);
                level.setBlock(belowPos, this.defaultBlockState()
                        .setValue(AGE, age)
                        .setValue(BERRIES, random.nextFloat() < MIXED_DROPLET_CHANCE), 2);
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (state.getValue(BERRIES) && random.nextInt(9) == 0) {
            double x = pos.getX() + 0.30D + random.nextDouble() * 0.40D;
            double y = pos.getY() + 0.20D + random.nextDouble() * 0.55D;
            double z = pos.getZ() + 0.30D + random.nextDouble() * 0.40D;
            level.addParticle(GOLDEN_POLLEN_DROP, x, y, z, 0.0D, -0.008D, 0.0D);
        }
    }
}
