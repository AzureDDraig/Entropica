package ddraig.net.entropica.item.biome43;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Consumer;

/**
 * Golden Pollen Ampoule ({@code entropica:golden_pollen_ampoule}) — {@code 32x32}
 * {@code Small Ampoule} corked phial bottled from {@code Golden Pollen-Plume Grass} or
 * blossoming {@code Aureate Pear Leaves} in {@code 4.43 Radiant Fields}.
 * <ul>
 *   <li><b>Right-Click</b>: Uncorks a {@code 4.5m} sunlit golden pollen burst that restores
 *       {@code 2 Hearts} ({@code 4.0F} HP) to you and nearby allies/animals, bone-meals up to
 *       {@code 5} nearby crops or saplings, pacifies nearby {@code Bees}, and returns an empty
 *       {@code Small Ampoule}!</li>
 * </ul>
 */
public class GoldenPollenAmpouleItem extends Item {

    public static final int COOLDOWN_TICKS = 25;
    public static final double CLOUD_RADIUS = 4.5D;
    public static final float HEAL_AMOUNT = 4.0F;

    private static final DustParticleOptions GOLDEN_POLLEN_DUST = new DustParticleOptions(0xFFE066, 0.72F);

    public GoldenPollenAmpouleItem(Properties properties) {
        super(applyProperties(properties));
    }

    private static Properties applyProperties(Properties properties) {
        Properties configured = properties.stacksTo(16);
        if (ModItems.SMALL_AMPOULE.isBound()) {
            configured = configured.craftRemainder(ModItems.SMALL_AMPOULE.get());
        }
        return configured;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }

        player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            player.heal(HEAL_AMOUNT);

            // 1. Swirl golden pollen cloud particles
            serverLevel.sendParticles(GOLDEN_POLLEN_DUST,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    32, 1.8D, 0.75D, 1.8D, 0.04D);
            serverLevel.sendParticles(ParticleTypes.WAX_ON,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    14, 1.6D, 0.65D, 1.6D, 0.03D);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.85F, 1.25F);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.35F);

            // 2. Heal nearby players, pets, & animals and pacify/nourish nearby Bees
            double maxDistSq = CLOUD_RADIUS * CLOUD_RADIUS;
            List<LivingEntity> nearby = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    player.getBoundingBox().inflate(CLOUD_RADIUS),
                    e -> e != player && e.isAlive() && !e.isSpectator() && e.distanceToSqr(player) <= maxDistSq
            );
            for (LivingEntity ent : nearby) {
                if (ent instanceof Bee bee) {
                    bee.stopBeingAngry();
                    bee.heal(HEAL_AMOUNT);
                    bee.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
                } else if (ent instanceof Player || ent instanceof Animal) {
                    ent.heal(HEAL_AMOUNT);
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            ent.getX(), ent.getY() + ent.getBbHeight() * 0.65D, ent.getZ(),
                            5, 0.25D, 0.25D, 0.25D, 0.02D);
                }
            }

            // 3. Bone-meal up to 5 nearby crops / saplings / turf within 4 blocks
            BlockPos center = player.blockPosition();
            int fertilized = 0;
            for (int attempt = 0; attempt < 18 && fertilized < 5; attempt++) {
                BlockPos target = center.offset(
                        serverLevel.random.nextInt(9) - 4,
                        serverLevel.random.nextInt(3) - 1,
                        serverLevel.random.nextInt(9) - 4
                );
                ItemStack dummyMeal = new ItemStack(Items.BONE_MEAL);
                if (BoneMealItem.growCrop(dummyMeal, serverLevel, target)) {
                    serverLevel.levelEvent(1505, target, 15);
                    fertilized++;
                }
            }

            player.awardStat(Stats.ITEM_USED.get(this));

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
                Item emptySmall = ModItems.SMALL_AMPOULE.isBound()
                        ? ModItems.SMALL_AMPOULE.get()
                        : BuiltInRegistries.ITEM
                                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "small_ampoule"))
                                .orElse(null);
                if (emptySmall != null) {
                    ItemStack emptyStack = new ItemStack(emptySmall);
                    if (stack.isEmpty()) {
                        player.setItemInHand(hand, emptyStack);
                    } else if (!player.getInventory().add(emptyStack)) {
                        player.drop(emptyStack, false);
                    }
                }
            }
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Uncork: Releases a 4.5m golden pollen cloud healing 2 Hearts,")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("nourishing crops & pacifying Bees; returns an empty Small Ampoule.")
                .withStyle(ChatFormatting.YELLOW));
    }
}
