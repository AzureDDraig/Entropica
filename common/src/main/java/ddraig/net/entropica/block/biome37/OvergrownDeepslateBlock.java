package ddraig.net.entropica.block.biome37;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.item.biome37.ScraperItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Overgrown Deepslate ({@code entropica:overgrown_deepslate}) — single unified block listed as
 * {@code "Overgrown Deepslate"} whose {@link #MOSS_TYPE} state and item lore track whether it bears
 * {@link DeepMossType#NORMAL} overgrowth, one of the {@code 5} Deep Moss colors ({@code Teal, Yellow,
 * Red, Blue, Purple}), or one of the {@code 5} Glowing Deep Moss variants ({@code Orange, Lime, Blue,
 * Neon [Red-Crimson], Argon [Violet-Purple]}).
 * <ul>
 *   <li>Right-clicking with a {@link ScraperItem} scrapes the moss cleanly off into {@code 1-2x Deep Moss Scrap},
 *       leaving bare {@link Blocks#DEEPSLATE} behind so new moss can spread back onto it.</li>
 *   <li>Spreads like Grass across neighboring bare stones, rolling random Deep Moss strains on {@code Deepslate}.</li>
 * </ul>
 */
public class OvergrownDeepslateBlock extends Block implements BonemealableBlock {

    public static final MapCodec<OvergrownDeepslateBlock> CODEC = simpleCodec(OvergrownDeepslateBlock::new);
    public static final EnumProperty<DeepMossType> MOSS_TYPE = EnumProperty.create("moss_type", DeepMossType.class);

    private static final String[] CAVE_FLORA_IDS = {
            "sun_dew_clover",
            "hush_bell_lily",
            "vitae_orchid"
    };

    public OvergrownDeepslateBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(MOSS_TYPE, DeepMossType.NORMAL));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MOSS_TYPE);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, 0.80F, level.damageSources().fall());
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return state.getValue(MOSS_TYPE).applyToStack(new ItemStack(this), MOSS_TYPE);
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hitResult
    ) {
        if (ScraperItem.isScraper(stack)) {
            DeepMossType mossType = state.getValue(MOSS_TYPE);
            level.playSound(player, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 0.9F, 1.08F);
            level.playSound(player, pos, SoundEvents.MOSS_BREAK, SoundSource.BLOCKS, 0.75F, 1.05F);
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                int dropCount = mossType == DeepMossType.NORMAL
                        ? 1
                        : (ScraperItem.isDedicatedScraper(stack) ? 2 : (1 + serverLevel.random.nextInt(2)));
                Block.popResourceFromFace(serverLevel, pos, hitResult.getDirection(), new ItemStack(mossType.resolveScrapItem(), dropCount));
                serverLevel.setBlockAndUpdate(pos, Blocks.DEEPSLATE.defaultBlockState());
                serverLevel.sendParticles(
                        ParticleTypes.SCRAPE,
                        pos.getX() + 0.5D, pos.getY() + 1.02D, pos.getZ() + 0.5D,
                        8, 0.32D, 0.08D, 0.32D, 0.01D
                );
                stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        DeepMossType currentMoss = state.getValue(MOSS_TYPE);
        int minLight = currentMoss.isGlowing() ? 5 : 9;
        OvergrownSpreadHelper.randomTickOvergrown(state, level, pos, random, Blocks.DEEPSLATE.defaultBlockState(), minLight, currentMoss);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        DeepMossType mossType = state.getValue(MOSS_TYPE);
        DustParticleOptions mote = mossType.getParticleOptions();
        if (mote != null && random.nextInt(14) == 0 && level.getBlockState(pos.above()).isAir()) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() + 1.04D + random.nextDouble() * 0.22D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            level.addParticle(mote, x, y, z, 0.0D, 0.007D, 0.0D);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return level.getBlockState(pos.above()).isAir();
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        DeepMossType sourceStrain = state.getValue(MOSS_TYPE);
        int brightness = level.getMaxLocalRawBrightness(pos.above());
        for (int i = 0; i < 8; i++) {
            BlockPos target = pos.offset(random.nextInt(5) - 2, random.nextInt(3) - 1, random.nextInt(5) - 2);
            BlockState st = level.getBlockState(target);
            BlockPos above = target.above();
            if (!level.getBlockState(above).isAir()) {
                continue;
            }
            BlockState overgrownTarget = OvergrownSpreadHelper.getOvergrownStateForRock(st, random, target, brightness, sourceStrain);
            if (overgrownTarget != null) {
                level.setBlock(target, overgrownTarget, 3);
            } else if ((OvergrownSpreadHelper.isOvergrownTurfBlock(st) || st.getBlock() instanceof DeepMossBlock) && random.nextInt(3) == 0) {
                DeepMossType localStrain = DeepMossMushroomPlantBlock.detectSubstrateStrain(st);
                if (random.nextBoolean()) {
                    BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "deep_moss_mushroom"))
                            .ifPresent(mush -> {
                                BlockState mushState = mush.defaultBlockState();
                                if (mushState.hasProperty(MOSS_TYPE)) {
                                    mushState = mushState.setValue(MOSS_TYPE, localStrain);
                                }
                                if (mushState.canSurvive(level, above)) {
                                    level.setBlock(above, mushState, 3);
                                }
                            });
                } else {
                    String flId = CAVE_FLORA_IDS[random.nextInt(CAVE_FLORA_IDS.length)];
                    BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, flId))
                            .ifPresent(fl -> {
                                BlockState flState = fl.defaultBlockState();
                                if (flState.canSurvive(level, above)) {
                                    level.setBlock(above, flState, 3);
                                }
                            });
                }
            }
        }
    }
}
