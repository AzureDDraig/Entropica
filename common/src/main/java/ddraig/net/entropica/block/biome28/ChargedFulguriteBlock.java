package ddraig.net.entropica.block.biome28;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.TempestWardEffect;
import ddraig.net.entropica.item.biome28.GaleAnchorCramponsItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;

/**
 * Charged Fulgurite ({@code entropica:charged_fulgurite}) — Galvanic Aegis Geode &amp; high-voltage
 * lightning-charged storm glass of 3.28 Storm-Swept Ridges ({@code Redstone 8}, {@code Light 10}).
 * <ul>
 *   <li>Emits steady Redstone &amp; comparator level {@code 8} with crackling cyan sparks.</li>
 *   <li>Stepping on it without sneaking or insulated boots ({@code gale_anchor_crampons},
 *       {@code cryo_insulated_boots}, {@code leather_boots}, or {@code Tempest Ward}) gives
 *       non-allied/uninsulated entities a tiny static spark.</li>
 * </ul>
 */
public class ChargedFulguriteBlock extends Block {
    public static final MapCodec<ChargedFulguriteBlock> CODEC = simpleCodec(ChargedFulguriteBlock::new);
    public static final int CYAN_SPARK_COLOR = 0x44D8FF;

    private static final Set<String> INSULATED_MOD_BOOTS = Set.of(
            "gale_anchor_crampons",
            "cryo_insulated_boots",
            "cloud_step_crampons"
    );

    private static final Set<String> STORM_FAUNA_IDS = Set.of(
            "grot",
            "zephyr_simurgh",
            "storm_kite",
            "cryo_static_hedgehog",
            "patina_galvanic_ovis"
    );

    public ChargedFulguriteBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 8;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return 8;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }
        if (isInsulatedOrExempt(living)) {
            return;
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (living.tickCount % 20 == 0) {
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        living.getX(), pos.getY() + 1.03D, living.getZ(),
                        5, 0.22D, 0.08D, 0.22D, 0.03D);
                serverLevel.playSound(null, pos, SoundEvents.AMETHYST_CLUSTER_HIT,
                        SoundSource.BLOCKS, 0.30F, 1.55F);
                if (living instanceof Enemy) {
                    living.hurtServer(serverLevel, serverLevel.damageSources().lightningBolt(), 1.0F);
                } else if (living instanceof Player) {
                    // Gentle harmless static tingle (0 HP grief on players, purely visual/audio cue unless hostile)
                    if (living.getTicksFrozen() > 0) {
                        living.setTicksFrozen(Math.max(0, living.getTicksFrozen() - 10));
                    }
                }
            }
        }
    }

    public static boolean isInsulatedOrExempt(LivingEntity living) {
        if (living == null) {
            return true;
        }
        if (living.isSteppingCarefully() || living.isShiftKeyDown()) {
            return true;
        }
        if (living instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return true;
        }
        if (living instanceof net.minecraft.world.entity.TamableAnimal tamable && tamable.isTame()) {
            return true;
        }
        if (living instanceof OwnableEntity ownable && ownable.getOwner() != null) {
            return true;
        }
        if (TempestWardEffect.hasTempestWard(living) || GaleAnchorCramponsItem.hasGaleAnchorCrampons(living)) {
            return true;
        }

        ItemStack feet = living.getItemBySlot(EquipmentSlot.FEET);
        if (!feet.isEmpty()) {
            if (feet.is(Items.LEATHER_BOOTS)) {
                return true;
            }
            ResourceLocation itemKey = BuiltInRegistries.ITEM.getKey(feet.getItem());
            if (Entropica.MODID.equals(itemKey.getNamespace()) && INSULATED_MOD_BOOTS.contains(itemKey.getPath())) {
                return true;
            }
        }

        String entityPath = BuiltInRegistries.ENTITY_TYPE.getKey(living.getType()).getPath();
        return STORM_FAUNA_IDS.contains(entityPath);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(4) != 0) {
            return;
        }
        BlockPos above = pos.above();
        if (level.getBlockState(above).isCollisionShapeFullBlock(level, above)) {
            return;
        }

        double x = pos.getX() + 0.14D + random.nextDouble() * 0.72D;
        double y = pos.getY() + 1.03D + random.nextDouble() * 0.12D;
        double z = pos.getZ() + 0.14D + random.nextDouble() * 0.72D;

        if (random.nextBoolean()) {
            double vx = (random.nextDouble() - 0.5D) * 0.04D;
            double vy = 0.015D + random.nextDouble() * 0.03D;
            double vz = (random.nextDouble() - 0.5D) * 0.04D;
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, vx, vy, vz);
        } else {
            level.addParticle(new DustParticleOptions(CYAN_SPARK_COLOR, 0.65F),
                    x, y, z, 0.0D, 0.012D, 0.0D);
        }
    }
}
