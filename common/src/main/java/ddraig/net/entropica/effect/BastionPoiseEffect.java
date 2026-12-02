package ddraig.net.entropica.effect;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.item.biome20.RunicScreeMattockItem;
import ddraig.net.entropica.registry.ModEffects;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.EntityEvent;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Bastion Poise — runic cyan-slate Aegis & Arid Materia mountain bastion blessing of 3.20 Cragged Scree,
 * uncorked from Bastion Draught Ampoules, radiated by Aegis Scree Lanterns, and brewed from Runic Aegis Shell Shards.
 * Grants +4 Armor, +50% Knockback Resistance, +0.5 Step Height up steep scree slopes, -25% incoming projectile
 * and explosion damage, immunity to Shielding Bramble pricks, and 100% sure-footed traversal across Loose Scree Slabs.
 */
public class BastionPoiseEffect extends MobEffect {

    public static final ResourceLocation MOD_ARMOR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bastion_poise_armor");
    public static final ResourceLocation MOD_KNOCKBACK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bastion_poise_knockback_resistance");
    public static final ResourceLocation MOD_STEP_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bastion_poise_step_height");

    private static final AtomicBoolean COMBAT_HOOK_REGISTERED = new AtomicBoolean(false);
    private static final ThreadLocal<Boolean> REENTRANT_BASTION_HURT = ThreadLocal.withInitial(() -> false);

    public BastionPoiseEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x26C6E4);
        this.addAttributeModifier(
                Attributes.ARMOR,
                MOD_ARMOR_ID,
                4.0D,
                AttributeModifier.Operation.ADD_VALUE
        );
        this.addAttributeModifier(
                Attributes.KNOCKBACK_RESISTANCE,
                MOD_KNOCKBACK_ID,
                0.50D,
                AttributeModifier.Operation.ADD_VALUE
        );
        this.addAttributeModifier(
                Attributes.STEP_HEIGHT,
                MOD_STEP_ID,
                0.50D,
                AttributeModifier.Operation.ADD_VALUE
        );
        registerCombatWardHookOnce();
    }

    public static void registerCombatWardHookOnce() {
        if (!COMBAT_HOOK_REGISTERED.compareAndSet(false, true)) {
            return;
        }
        EntityEvent.LIVING_HURT.register((entity, source, amount) -> {
            if (entity == null
                    || entity.level().isClientSide()
                    || !(entity.level() instanceof ServerLevel serverLevel)
                    || amount <= 0.0F
                    || REENTRANT_BASTION_HURT.get()) {
                return EventResult.pass();
            }

            // 1. Runic Scree Mattock active 1.5s Runic Bastion Guard: 100% projectile deflection with 0 durability loss
            if (source.is(DamageTypeTags.IS_PROJECTILE)
                    && RunicScreeMattockItem.isActivelyGuarding(entity, serverLevel.getGameTime())) {
                serverLevel.playSound(null, entity.blockPosition(),
                        SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 0.95F, 1.15F);
                serverLevel.sendParticles(new DustParticleOptions(0x26C6E4, 1.0F),
                        entity.getX(), entity.getY() + entity.getBbHeight() * 0.55D, entity.getZ(),
                        10, 0.35D, 0.35D, 0.35D, 0.03D);
                return EventResult.interruptFalse();
            }

            // 2. Bastion Poise: -25% incoming projectile & explosion damage
            if ((source.is(DamageTypeTags.IS_PROJECTILE) || source.is(DamageTypeTags.IS_EXPLOSION))
                    && hasBastionPoise(entity)) {
                float reducedAmount = amount * 0.75F;
                try {
                    REENTRANT_BASTION_HURT.set(true);
                    entity.hurtServer(serverLevel, source, reducedAmount);
                } finally {
                    REENTRANT_BASTION_HURT.set(false);
                }
                return EventResult.interruptFalse();
            }

            return EventResult.pass();
        });
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 10 == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.hasEffect(MobEffects.LEVITATION)) {
            entity.removeEffect(MobEffects.LEVITATION);
        }
        return true;
    }

    public static boolean hasBastionPoise(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        MobEffect target = ModEffects.BASTION_POISE.isBound()
                ? ModEffects.BASTION_POISE.get()
                : BuiltInRegistries.MOB_EFFECT
                        .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bastion_poise"))
                        .orElse(null);
        if (target == null) {
            return false;
        }
        for (MobEffectInstance inst : entity.getActiveEffects()) {
            if (inst.getEffect().value() == target) {
                return true;
            }
        }
        return false;
    }
}
