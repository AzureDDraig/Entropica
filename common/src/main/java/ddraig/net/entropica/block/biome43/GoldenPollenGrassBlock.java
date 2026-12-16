package ddraig.net.entropica.block.biome43;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Golden Pollen-Plume Grass ({@code entropica:golden_pollen_grass}) — {@code 2}-block-tall
 * swaying chartreuse-to-gold meadow plume grass of {@code 4.43 Radiant Fields} ({@code Light 3}).
 * <ul>
 *   <li>Drifts sunlit golden pollen motes upward in bright daylight.</li>
 *   <li>Right-clicking with an empty {@code Small Ampoule} bottles a {@code Golden Pollen Ampoule}.</li>
 *   <li>Shears drop itself cleanly ({@code 0} seed clutter).</li>
 * </ul>
 */
public class GoldenPollenGrassBlock extends DoublePlantBlock {

    protected static final VoxelShape SHAPE_LOWER = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    protected static final VoxelShape SHAPE_UPPER = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 15.0D, 14.0D);
    private static final DustParticleOptions GOLDEN_POLLEN_DUST = new DustParticleOptions(0xFFE066, 0.60F);
    private static final ResourceLocation SMALL_AMPOULE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "small_ampoule");
    private static final ResourceLocation GOLDEN_POLLEN_AMPOULE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "golden_pollen_ampoule");

    public GoldenPollenGrassBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape base = state.getValue(HALF) == DoubleBlockHalf.UPPER ? SHAPE_UPPER : SHAPE_LOWER;
        return base.move(state.getOffset(pos));
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        if (state == null || state.isAir()) {
            return false;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("gilded_vitae_turf".equals(path)
                || "overgrown_aureate_calcite".equals(path)
                || path.startsWith("overgrown_")
                || "vitae_moss".equals(path)
                || "aureate_calcite".equals(path)
                || "vitae_spring_stone".equals(path)
                || "overgrown_stone".equals(path)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.ROOTED_DIRT)) {
            return true;
        }
        try {
            if (state.is(BlockTags.DIRT)) {
                return true;
            }
        } catch (IllegalStateException ignored) {
        }
        return super.mayPlaceOn(state, level, pos);
    }

    public static boolean isEmptySmallAmpoule(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (ModItems.SMALL_AMPOULE.isBound() && stack.is(ModItems.SMALL_AMPOULE.get())) {
            return true;
        }
        return SMALL_AMPOULE_ID.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public static boolean tryBottlePollen(Level level, BlockPos pos, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!isEmptySmallAmpoule(held)) {
            return false;
        }
        Item filledItem = ModItems.GOLDEN_POLLEN_AMPOULE.isBound()
                ? ModItems.GOLDEN_POLLEN_AMPOULE.get()
                : BuiltInRegistries.ITEM.getOptional(GOLDEN_POLLEN_AMPOULE_ID).orElse(null);
        if (filledItem == null) {
            return false;
        }
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            ItemStack filled = new ItemStack(filledItem);
            if (held.isEmpty()) {
                player.setItemInHand(hand, filled);
            } else if (!player.getInventory().add(filled)) {
                player.drop(filled, false);
            }
            serverLevel.sendParticles(GOLDEN_POLLEN_DUST,
                    pos.getX() + 0.5D, pos.getY() + 0.65D, pos.getZ() + 0.5D,
                    10, 0.3D, 0.35D, 0.3D, 0.02D);
            serverLevel.playSound(null, pos, SoundEvents.BOTTLE_FILL_DRAGONBREATH, SoundSource.BLOCKS, 0.65F, 1.35F);
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.55F, 1.4F);
        }
        return true;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (tryBottlePollen(level, pos, player, hand)) {
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(9) == 0 && level.getMaxLocalRawBrightness(pos) >= 11) {
            double px = pos.getX() + 0.2D + random.nextDouble() * 0.6D;
            double py = pos.getY() + 0.45D + random.nextDouble() * 0.5D;
            double pz = pos.getZ() + 0.2D + random.nextDouble() * 0.6D;
            level.addParticle(
                    random.nextInt(4) == 0 ? ParticleTypes.WAX_ON : GOLDEN_POLLEN_DUST,
                    px, py, pz,
                    0.0D, 0.015D, 0.0D
            );
        }
    }
}
