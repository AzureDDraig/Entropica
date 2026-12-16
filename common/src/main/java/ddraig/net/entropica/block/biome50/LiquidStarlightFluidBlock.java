package ddraig.net.entropica.block.biome50;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.item.biome50.StarMossAstrolabeCharmItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Liquid Starlight ({@code entropica:liquid_starlight_block}) — Dense, luminous celestial spring fluid
 * native to Biome #50 ({@code 4.50 Astral Grove}).
 * <ul>
 *   <li>Emits {@code Light 10} and always renders the 3D {@code STARLIGHT_PARALLAX} sub-surface cosmos.</li>
 *   <li>Weighty lunar-gravity viscosity: cushions {@code 100%} of fall damage, slows horizontal drift,
 *       extinguishes fire, and grants non-hostile bathers {@code Starlight Grace} + {@code Night Vision}.</li>
 *   <li>Reveals invisible or mist-cloaked stalkers in glowing cyan ({@code Glowing}) on contact and
 *       passively recharges a carried {@link StarMossAstrolabeCharmItem}.</li>
 *   <li>Crystallizes adjacent Lava into {@code Astral Impactite} (source lava) or {@code Astral Marble} (flowing lava).</li>
 * </ul>
 */
public class LiquidStarlightFluidBlock extends LiquidBlock {

    public static final ResourceLocation BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "liquid_starlight_block");
    private static final ResourceLocation ASTRAL_MARBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "astral_marble");
    private static final ResourceLocation ASTRAL_IMPACTITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "astral_impactite");
    private static final ResourceLocation STARLIGHT_GRACE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "starlight_grace");

    private static final DustParticleOptions STARLIGHT_CYAN_DUST = new DustParticleOptions(0x67E8F9, 0.62F);
    private static final DustParticleOptions STARLIGHT_VIOLET_DUST = new DustParticleOptions(0xA855F7, 0.58F);

    public LiquidStarlightFluidBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties.lightLevel(s -> 10));
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier effectApplier, boolean isInside) {
        super.entityInside(state, level, pos, entity, effectApplier, isInside);

        // 1. 100% fall damage cushioning + extinguished fire + dense viscous lunar-gravity drag
        entity.resetFallDistance();
        if (entity.isOnFire()) {
            entity.clearFire();
        }
        Vec3 motion = entity.getDeltaMovement();
        double dampedY = motion.y < -0.10D ? motion.y * 0.68D : motion.y * 0.88D;
        entity.setDeltaMovement(motion.x * 0.78D, dampedY, motion.z * 0.78D);

        if (level.isClientSide() || !(entity instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }

        // 2. Reveal invisible or cloaked hostile stalkers touching Liquid Starlight!
        if (living.isInvisible() || living instanceof Enemy) {
            if (living.isInvisible() || BuiltInRegistries.ENTITY_TYPE.getKey(living.getType()).getPath().contains("stalker")) {
                living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0, true, true, true));
            }
        }

        // 3. Grant bathers Starlight Grace + Night Vision and clear Darkness (every 20 ticks)
        if (!(living instanceof Enemy) && level.getGameTime() % 20L == 0L) {
            living.removeEffect(MobEffects.DARKNESS);
            living.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, true));
            Holder<MobEffect> starlightGrace = BuiltInRegistries.MOB_EFFECT.get(STARLIGHT_GRACE_ID).orElse(null);
            if (starlightGrace != null) {
                living.addEffect(new MobEffectInstance(starlightGrace, 160, 0, true, false, true));
            } else {
                living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 120, 0, true, false, true));
            }
        }

        // 4. Slowly recharge a carried I1 Star-Moss Astrolabe Charm while bathing in Liquid Starlight!
        if (living instanceof Player player && level.getGameTime() % 30L == 0L) {
            rechargePlayerAstrolabeCharm(player, 1);
        }
    }

    public static boolean rechargePlayerAstrolabeCharm(Player player, int amount) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof StarMossAstrolabeCharmItem) {
                int cur = StarMossAstrolabeCharmItem.getStoredMateria(stack);
                if (cur < StarMossAstrolabeCharmItem.MAX_MATERIA) {
                    StarMossAstrolabeCharmItem.setStoredMateria(stack, cur + amount);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!tryCrystallizeAdjacentLava(level, pos)) {
            super.onPlace(state, level, pos, oldState, isMoving);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   @Nullable Orientation orientation, boolean movedByPiston) {
        if (!tryCrystallizeAdjacentLava(level, pos)) {
            super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
        }
    }

    public static boolean tryCrystallizeAdjacentLava(Level level, BlockPos pos) {
        boolean crystallized = false;
        for (Direction dir : Direction.values()) {
            if (dir == Direction.DOWN) {
                continue;
            }
            BlockPos adj = pos.relative(dir);
            FluidState adjFluid = level.getFluidState(adj);
            if (adjFluid.is(FluidTags.LAVA)) {
                Block resultBlock = adjFluid.isSource()
                        ? BuiltInRegistries.BLOCK.getOptional(ASTRAL_IMPACTITE_ID).orElse(Blocks.OBSIDIAN)
                        : BuiltInRegistries.BLOCK.getOptional(ASTRAL_MARBLE_ID).orElse(Blocks.CALCITE);
                level.setBlockAndUpdate(adj, resultBlock.defaultBlockState());
                level.playSound(null, adj, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.9F, 1.15F);
                level.levelEvent(1501, adj, 0);
                crystallized = true;
            }
        }
        return crystallized;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(10) != 0) {
            return;
        }
        if (!level.getFluidState(pos.above()).isEmpty()) {
            return;
        }
        double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
        double y = pos.getY() + 0.92D;
        double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
        if (random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0D, 0.012D, 0.0D);
        } else {
            level.addParticle(random.nextBoolean() ? STARLIGHT_CYAN_DUST : STARLIGHT_VIOLET_DUST,
                    x, y, z, 0.0D, 0.010D, 0.0D);
        }
    }
}
