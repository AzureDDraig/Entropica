package ddraig.net.entropica.block.biome33;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.EntropicaFlowerBlock;
import ddraig.net.entropica.client.particle.TimedTintableParticleOption;
import ddraig.net.entropica.registry.ModItems;
import ddraig.net.entropica.registry.ModParticles;
import ddraig.net.entropica.util.FloraHarvestHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sanguine Chalice-Bloom ({@code entropica:sanguine_chalice_bloom}) — shared Sanguine wildflower
 * for {@code 3.33 Blood-Stone Ridges}, {@code 4.49 Crimson Orchard}, and {@code 5.70 Crimson Mangrove}.
 * <ul>
 *   <li>Shears harvest {@code 1-2} {@code entropica:sanguine_petal}.</li>
 *   <li>Right-clicking with a {@link Items#GLASS_BOTTLE} collects {@code entropica:sanguine_nectar}
 *       on a {@code 5}-minute per-flower cooldown.</li>
 * </ul>
 */
public class SanguineChaliceBloomBlock extends EntropicaFlowerBlock {

    protected static final VoxelShape SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 12.0D, 13.0D);
    private static final long NECTAR_COOLDOWN_TICKS = 6000L;
    private static final Map<BlockPos, Long> NECTAR_COOLDOWNS = new ConcurrentHashMap<>();

    private static final ResourceLocation SANGUINE_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_stone");
    private static final ResourceLocation CRIMSON_RIDGE_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "crimson_ridge_moss");
    private static final ResourceLocation RED_CLAY_SAND_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "red_clay_sand");

    public SanguineChaliceBloomBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.move(state.getOffset(pos));
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(state, level, pos)
                || state.is(BlockTags.DIRT)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.RED_TERRACOTTA)
                || state.is(Blocks.TERRACOTTA)
                || state.is(Blocks.RED_SAND)
                || isModBlock(state, CRIMSON_RIDGE_MOSS_ID)
                || isModBlock(state, SANGUINE_STONE_ID)
                || isModBlock(state, RED_CLAY_SAND_ID);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (FloraHarvestHelper.tryShearHarvest(level, pos, state, player, hand)) {
            return InteractionResult.SUCCESS;
        }
        if (stack.is(Items.GLASS_BOTTLE)) {
            long now = level.getGameTime();
            Long last = NECTAR_COOLDOWNS.get(pos);
            if (last != null && (now - last) < NECTAR_COOLDOWN_TICKS) {
                return InteractionResult.PASS;
            }
            NECTAR_COOLDOWNS.put(pos.immutable(), now);
            if (!level.isClientSide() && ModItems.SANGUINE_NECTAR.isBound()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                ItemStack nectar = new ItemStack(ModItems.SANGUINE_NECTAR.get());
                if (!player.getInventory().add(nectar)) {
                    player.drop(nectar, false);
                }
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.05F);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(4) == 0 && ModParticles.TINTABLE_DRIP.isBound()) {
            double x = pos.getX() + 0.35D + random.nextDouble() * 0.30D;
            double y = pos.getY() + 0.38D + random.nextDouble() * 0.25D;
            double z = pos.getZ() + 0.35D + random.nextDouble() * 0.30D;
            level.addParticle(
                    new TimedTintableParticleOption(
                            ModParticles.TINTABLE_DRIP.get(),
                            0.90F, 0.14F, 0.22F,
                            32, 0.95F, 0.0F, 0.0F,
                            TimedTintableParticleOption.MODE_LINEAR, 0.0F, 0.0F, 0.0F
                    ),
                    x, y, z, 0.0D, -0.008D, 0.0D
            );
        }
    }

    private static boolean isModBlock(BlockState state, ResourceLocation id) {
        return BuiltInRegistries.BLOCK.getOptional(id).map(state::is).orElse(false);
    }
}
