package ddraig.net.entropica.block.biome30;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.PolarizedSightEffect;
import ddraig.net.entropica.entity.arctic_lynx.ArcticLynxEntity;
import ddraig.net.entropica.entity.grot.GrotEntity;
import ddraig.net.entropica.entity.mirage_fata_sprite.MirageFataSpriteEntity;
import ddraig.net.entropica.entity.veil_fox.VeilFoxAfterimageEntity;
import ddraig.net.entropica.entity.veil_fox.VeilFoxEntity;
import ddraig.net.entropica.item.biome13.MirageVeilGogglesItem;
import ddraig.net.entropica.item.biome30.MirageStepBootsItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Set;

/**
 * Shimmering Mirage Blossom ({@code entropica:shimmering_mirage_blossom}) — refractive alpine
 * wildflower of 3.30 Mirage Peaks that dusts passersby with dazzling Mirage &amp; Taiga Materia pollen.
 */
public class ShimmeringMirageBlossomBlock extends BushBlock {

    public static final MapCodec<ShimmeringMirageBlossomBlock> CODEC = simpleCodec(ShimmeringMirageBlossomBlock::new);
    public static final VoxelShape SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 12.0D, 13.0D);

    public static final int DOUBLE_VISION_TICKS = 120;
    public static final int CYAN_GLINT_COLOR = 0x38BDF8;
    public static final int SUNLIT_GOLD_COLOR = 0xFDE047;

    private static final DustParticleOptions CYAN_POLLEN_DUST =
            new DustParticleOptions(CYAN_GLINT_COLOR, 0.65F);
    private static final DustParticleOptions GOLD_POLLEN_DUST =
            new DustParticleOptions(SUNLIT_GOLD_COLOR, 0.65F);

    private static final ResourceLocation DOUBLE_VISION_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "double_vision");

    private static final Set<String> VALID_MOD_GROUND_PATHS = Set.of(
            "vitreous_stone",
            "mirage_strata_stone",
            "coarse_gravel"
    );

    public ShimmeringMirageBlossomBlock(Properties properties) {
        super(properties);
    }

    @SuppressWarnings("unchecked")
    @Override
    public MapCodec<BushBlock> codec() {
        return (MapCodec<BushBlock>) (MapCodec<?>) CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.STONE)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.MOSSY_COBBLESTONE)
                || state.getBlock() instanceof VitreousStoneBlock
                || state.getBlock() instanceof MirageStrataStoneBlock) {
            return true;
        }

        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (key != null && Entropica.MODID.equals(key.getNamespace()) && VALID_MOD_GROUND_PATHS.contains(key.getPath())) {
            return true;
        }

        try {
            return state.is(BlockTags.DIRT);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier applier, boolean isInside) {
        super.entityInside(state, level, pos, entity, applier, isInside);

        if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }
        if (living.isSpectator() || (living instanceof Player player && (player.isCreative() || player.isSpectator()))) {
            return;
        }
        if (living.isSteppingCarefully() || living.isShiftKeyDown()) {
            return;
        }
        if (isExemptNativeFauna(living)
                || MirageStepBootsItem.hasMirageStepBoots(living)
                || MirageVeilGogglesItem.hasMirageVeilGoggles(living)
                || PolarizedSightEffect.hasPolarizedSight(living)) {
            return;
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            BuiltInRegistries.MOB_EFFECT.get(DOUBLE_VISION_ID).ifPresent(holder ->
                    living.addEffect(new MobEffectInstance(holder, DOUBLE_VISION_TICKS, 0, false, true, true))
            );

            if (level.getGameTime() % 10L == 0L) {
                double cx = pos.getX() + 0.5D;
                double cy = pos.getY() + 0.45D;
                double cz = pos.getZ() + 0.5D;
                serverLevel.sendParticles(CYAN_POLLEN_DUST, cx, cy, cz, 2, 0.22D, 0.16D, 0.22D, 0.01D);
                serverLevel.sendParticles(GOLD_POLLEN_DUST, cx, cy, cz, 1, 0.20D, 0.15D, 0.20D, 0.01D);
            }
        }
    }

    public static boolean isExemptNativeFauna(LivingEntity living) {
        return living instanceof VeilFoxEntity
                || living instanceof VeilFoxAfterimageEntity
                || living instanceof MirageFataSpriteEntity
                || living instanceof ArcticLynxEntity
                || living instanceof GrotEntity;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(10) != 0) {
            return;
        }
        double x = pos.getX() + 0.25D + random.nextDouble() * 0.50D;
        double y = pos.getY() + 0.35D + random.nextDouble() * 0.45D;
        double z = pos.getZ() + 0.25D + random.nextDouble() * 0.50D;
        int choice = random.nextInt(3);
        if (choice == 0) {
            level.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0D, 0.008D, 0.0D);
        } else if (choice == 1) {
            level.addParticle(CYAN_POLLEN_DUST, x, y, z, 0.0D, 0.01D, 0.0D);
        } else {
            level.addParticle(GOLD_POLLEN_DUST, x, y, z, 0.0D, 0.01D, 0.0D);
        }
    }
}
