package ddraig.net.entropica.block.biome32;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.biome15.WindBaffleLanternBlock;
import ddraig.net.entropica.effect.BastionPoiseEffect;
import ddraig.net.entropica.effect.ZephyrWeightEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;
import java.util.Set;

/**
 * Abrasive Grit-Drift ({@code entropica:abrasive_grit_drift}) — Coarse Ochre-Slate Grit ({@code Light 2})
 * of 3.32 Dust-Scoured Alpine.
 * <p>
 * Loose wind-piled razor-silica and Aegis Materia micro-shard grit pockets:
 * <ul>
 *   <li>{@code fallOn}: cushions falls by {@code 35%} ({@code 0.65F} multiplier) with a falling-dust puff.</li>
 *   <li>{@code stepOn}: kicks up scouring grit onto unshielded non-sneaking walkers, applying {@code 5s}
 *       {@code Armor Erosion I} and {@code 3s} {@code Slowness I} unless native or protected by wind/scree wards.</li>
 * </ul>
 */
public class AbrasiveGritDriftBlock extends Block {

    public static final MapCodec<AbrasiveGritDriftBlock> CODEC = simpleCodec(AbrasiveGritDriftBlock::new);

    public static final int EROSION_TICKS = 100;
    public static final int EROSION_AMPLIFIER = 0;
    public static final int SLOWNESS_TICKS = 60;
    public static final int SLOWNESS_AMPLIFIER = 0;

    private static final ResourceLocation ARMOR_EROSION_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "armor_erosion");
    private static final ResourceLocation ZEPHYR_WEIGHT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_weight");
    private static final ResourceLocation BASTION_POISE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bastion_poise");

    private static final ResourceLocation SHIELDING_BRAMBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shielding_bramble");
    private static final ResourceLocation AEGIS_SCREE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_scree_lantern");
    private static final ResourceLocation WIND_BAFFLE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_baffle_lantern");

    private static final Set<ResourceLocation> NATIVE_IMMUNE_ENTITIES = Set.of(
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "dust_core_golem"),
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sandstone_golem"),
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_tortoise"),
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "patina_ovis"),
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "grot")
    );

    public AbrasiveGritDriftBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, 0.65F, level.damageSources().fall());
        if (level instanceof ServerLevel serverLevel) {
            double px = entity != null ? entity.getX() : pos.getX() + 0.5D;
            double pz = entity != null ? entity.getZ() : pos.getZ() + 0.5D;
            serverLevel.sendParticles(
                    new BlockParticleOption(ParticleTypes.FALLING_DUST, state),
                    px,
                    pos.getY() + 1.02D,
                    pz,
                    10,
                    0.28D,
                    0.08D,
                    0.28D,
                    0.02D
            );
        }
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!(level instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (!living.isAlive() || living.isSpectator()) {
            return;
        }
        if (living instanceof Player player && (player.isCreative() || player.getAbilities().invulnerable)) {
            return;
        }
        if (entity.isSteppingCarefully()) {
            return;
        }
        if (isNativeGritEntity(living)) {
            return;
        }
        if (isProtectedFromGrit(serverLevel, pos, living)) {
            return;
        }

        if (level.getGameTime() % 10L == 0L) {
            BuiltInRegistries.MOB_EFFECT.get(ARMOR_EROSION_ID).ifPresent(erosionHolder ->
                    living.addEffect(new MobEffectInstance(erosionHolder, EROSION_TICKS, EROSION_AMPLIFIER))
            );
            living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SLOWNESS_TICKS, SLOWNESS_AMPLIFIER));
            serverLevel.sendParticles(
                    ParticleTypes.ASH,
                    living.getX(),
                    pos.getY() + 1.05D,
                    living.getZ(),
                    5,
                    0.22D,
                    0.08D,
                    0.22D,
                    0.015D
            );
        }
    }

    public static boolean isNativeGritEntity(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return key != null && NATIVE_IMMUNE_ENTITIES.contains(key);
    }

    public static boolean isProtectedFromGrit(ServerLevel level, BlockPos pos, LivingEntity entity) {
        if (entity != null) {
            if (hasRegisteredEffect(entity, ZEPHYR_WEIGHT_ID) || ZephyrWeightEffect.hasZephyrWeight(entity)) {
                return true;
            }
            if (hasRegisteredEffect(entity, BASTION_POISE_ID) || BastionPoiseEffect.hasBastionPoise(entity)) {
                return true;
            }
            if (WindBaffleLanternBlock.isProtectedFromDust(level, entity)) {
                return true;
            }
        }

        if (level != null && pos != null) {
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                        BlockState checkState = level.getBlockState(cursor);
                        if (checkState.isAir()) {
                            continue;
                        }
                        ResourceLocation blockKey = BuiltInRegistries.BLOCK.getKey(checkState.getBlock());
                        if (SHIELDING_BRAMBLE_ID.equals(blockKey)
                                || AEGIS_SCREE_LANTERN_ID.equals(blockKey)
                                || WIND_BAFFLE_LANTERN_ID.equals(blockKey)) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    private static boolean hasRegisteredEffect(LivingEntity entity, ResourceLocation effectId) {
        Optional<Holder.Reference<MobEffect>> holderOpt = BuiltInRegistries.MOB_EFFECT.get(effectId);
        return holderOpt.isPresent() && entity.hasEffect(holderOpt.get());
    }
}
