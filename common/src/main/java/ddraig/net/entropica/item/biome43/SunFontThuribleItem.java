package ddraig.net.entropica.item.biome43;

import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.block.entity.VitaeCoreBlockEntity;
import ddraig.net.entropica.effect.SunGraceMobEffect;
import ddraig.net.entropica.item.EssenceAmpouleItem;
import ddraig.net.entropica.item.EssenceItem;
import ddraig.net.entropica.item.VisFumeAmpouleItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Consumer;

/**
 * Sun-Font Thurible ({@code entropica:sun_font_thurible}) — Gilded {@code Aureate Calcite}
 * &amp; bronze-gold censer of {@code 4.43 Radiant Fields}.
 * <ul>
 *   <li><b>Strictly Requires {@code Vitae} Materia to Ward!</b> Stores {@code 0–100 Vitae Materia}
 *       in its internal reservoir (shown on its golden charge bar).</li>
 *   <li><b>Sneak + Right-Click (or Right-Click on a fueled {@code Vitae Core})</b>: Draws {@code Vitae}
 *       Materia from {@code Vitae} Ampoules, {@code Vitae} Essences, or {@code Solar/Golden Pollen Ampoules}
 *       in offhand/inventory (returning empty ampoules!).</li>
 *   <li><b>Right-Click ({@code -10 Vitae Materia}, {@code 6.0s} cooldown)</b>: Emits a {@code 6.0m}
 *       golden {@code Vitae} wave that cleanses {@code Poison}, {@code Wither}, {@code Nausea}, &amp;
 *       {@code Weakness}, grants {@code 15s} {@code Absorption I} ({@code Sun-Ward}), outlines nearby
 *       hostiles, and mends {@code +3} gear durability when cast in direct sunlight!</li>
 * </ul>
 */
public class SunFontThuribleItem extends Item {

    public static final String NBT_STORED_MATERIA = "StoredVitaeMateria";
    public static final int MAX_MATERIA = 100;
    public static final int COST_PER_WARD = 10;
    public static final int WARD_COOLDOWN_TICKS = 120; // 6.0s
    public static final double WARD_RADIUS = 6.0D;
    public static final int BAR_COLOR = 0xFFD64A;

    private static final DustParticleOptions VITAE_WAVE_DUST = new DustParticleOptions(0xFFD85E, 0.85F);
    private static final EquipmentSlot[] MEND_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.OFFHAND
    };

    public SunFontThuribleItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static int getStoredMateria(ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return Mth.clamp(data.copyTag().getInt(NBT_STORED_MATERIA).orElse(0), 0, MAX_MATERIA);
    }

    public static void setStoredMateria(ItemStack stack, int value) {
        int clamped = Mth.clamp(value, 0, MAX_MATERIA);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(NBT_STORED_MATERIA, clamped));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getStoredMateria(stack) / (float) MAX_MATERIA);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return getStoredMateria(stack) >= COST_PER_WARD ? BAR_COLOR : 0x8A7648;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }

        int current = getStoredMateria(stack);

        // Sneak + Right-Click manually refills Vitae Materia from offhand/inventory
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                int added = tryDrawVitaeFromInventory(player, stack);
                if (added > 0) {
                    serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.35F);
                    player.displayClientMessage(Component.literal("Infused +" + added + " Vitae Materia ("
                            + getStoredMateria(stack) + "/" + MAX_MATERIA + ").").withStyle(ChatFormatting.GOLD), true);
                } else if (current >= MAX_MATERIA) {
                    player.displayClientMessage(Component.literal("Sun-Font Thurible is already full (100/100 Vitae Materia).")
                            .withStyle(ChatFormatting.YELLOW), true);
                } else {
                    player.displayClientMessage(Component.literal("Carry Vitae Ampoules, Vitae Essence, or Pollen Ampoules (or tap a Vitae Core) to charge!")
                            .withStyle(ChatFormatting.RED), true);
                }
            }
            return InteractionResult.SUCCESS;
        }

        // If < 10 Vitae Materia, try auto-drawing from inventory first (unless Creative)
        if (current < COST_PER_WARD && !player.getAbilities().instabuild) {
            if (!level.isClientSide()) {
                int added = tryDrawVitaeFromInventory(player, stack);
                current = getStoredMateria(stack);
                if (added <= 0 || current < COST_PER_WARD) {
                    player.displayClientMessage(Component.literal("Sun-Font Thurible requires at least 10 Vitae Materia to ward! (Sneak-Use with Vitae Ampoules/Essence)")
                            .withStyle(ChatFormatting.RED), true);
                    level.playSound(null, player.blockPosition(), SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.7F, 1.2F);
                    return InteractionResult.FAIL;
                }
            } else {
                return InteractionResult.SUCCESS;
            }
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (!player.getAbilities().instabuild) {
                setStoredMateria(stack, current - COST_PER_WARD);
            }
            player.getCooldowns().addCooldown(stack, WARD_COOLDOWN_TICKS);
            player.awardStat(Stats.ITEM_USED.get(this));

            emitSunFontWardWave(serverLevel, player);
        }

        return InteractionResult.SUCCESS;
    }

    private static void emitSunFontWardWave(ServerLevel level, Player player) {
        boolean sunlit = level.isBrightOutside() && level.canSeeSky(player.blockPosition().above());

        // Expanding golden Vitae ring particles
        for (int i = 0; i < 28; i++) {
            double ang = (i / 28.0D) * Math.PI * 2.0D;
            double rx = player.getX() + Math.cos(ang) * 2.6D;
            double rz = player.getZ() + Math.sin(ang) * 2.6D;
            level.sendParticles(VITAE_WAVE_DUST, rx, player.getY() + 0.9D, rz, 2, 0.25D, 0.2D, 0.25D, 0.02D);
            if (i % 2 == 0) {
                level.sendParticles(ParticleTypes.END_ROD, rx, player.getY() + 1.05D, rz, 1, 0.1D, 0.1D, 0.1D, 0.02D);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 0.75F, 1.35F);
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.2F);

        // Cleanse & ward caster
        SunGraceMobEffect.purgeToxins(player);
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, 0, false, true, true));
        if (sunlit) {
            for (EquipmentSlot slot : MEND_SLOTS) {
                ItemStack gear = player.getItemBySlot(slot);
                if (!gear.isEmpty() && gear.isDamaged()) {
                    gear.setDamageValue(Math.max(0, gear.getDamageValue() - 3));
                }
            }
        }

        // Cleanse & ward nearby allies / dazzle nearby enemies within 6m
        double maxDistSq = WARD_RADIUS * WARD_RADIUS;
        List<LivingEntity> entities = level.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(WARD_RADIUS),
                e -> e != player && e.isAlive() && !e.isSpectator() && e.distanceToSqr(player) <= maxDistSq
        );
        for (LivingEntity target : entities) {
            if (target instanceof Enemy) {
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0), player);
                double dx = player.getX() - target.getX();
                double dz = player.getZ() - target.getZ();
                target.knockback(0.45D, dx, dz);
            } else if (target instanceof Player || target instanceof Animal) {
                SunGraceMobEffect.purgeToxins(target);
                target.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, 0, false, true, true));
                target.heal(2.0F);
            }
        }
    }

    public static int tryDrawVitaeFromInventory(Player player, ItemStack thurible) {
        int current = getStoredMateria(thurible);
        if (current >= MAX_MATERIA) {
            return 0;
        }
        // Check offhand first, then main inventory slots
        ItemStack offhand = player.getOffhandItem();
        int added = tryConsumeFuelStack(player, offhand, MAX_MATERIA - current);
        if (added > 0) {
            setStoredMateria(thurible, current + added);
            return added;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack invStack = player.getInventory().getItem(i);
            if (invStack == thurible || invStack.isEmpty()) {
                continue;
            }
            added = tryConsumeFuelStack(player, invStack, MAX_MATERIA - current);
            if (added > 0) {
                setStoredMateria(thurible, current + added);
                return added;
            }
        }
        return 0;
    }

    private static int tryConsumeFuelStack(Player player, ItemStack candidate, int spaceNeeded) {
        if (candidate.isEmpty() || spaceNeeded <= 0) {
            return 0;
        }
        int fuelValue = 0;
        Item remainder = null;

        if (candidate.getItem() instanceof VisFumeAmpouleItem fume) {
            EssenceType t = VisFumeAmpouleItem.getEssenceType(candidate);
            if (t == EssenceType.VITAE || t == EssenceType.RADIANT) {
                fuelValue = Math.max(25, fume.getCapacity());
                remainder = fume.getBaseItem();
            }
        } else if (candidate.getItem() instanceof EssenceAmpouleItem essAmp) {
            EssenceType t = EssenceAmpouleItem.getEssenceType(candidate);
            if (t == EssenceType.VITAE || t == EssenceType.RADIANT) {
                fuelValue = essAmp.getTier() == 1 ? 25 : (essAmp.getTier() == 2 ? 50 : 100);
                remainder = VitaeCoreBlockEntity.resolveAmpouleForTier(essAmp.getTier());
            }
        } else if (candidate.getItem() instanceof EssenceItem essItem) {
            EssenceType t = EssenceItem.getEssenceType(candidate);
            if (t == EssenceType.VITAE || t == EssenceType.RADIANT) {
                fuelValue = essItem.getTier() <= 0 ? 15 : (essItem.getTier() == 1 ? 25 : (essItem.getTier() == 2 ? 50 : 90));
            }
        } else if (candidate.getItem() instanceof SolarPollenAmpouleItem) {
            fuelValue = 50;
            remainder = VitaeCoreBlockEntity.resolveAmpouleForTier(2);
        } else if (candidate.getItem() instanceof GoldenPollenAmpouleItem) {
            fuelValue = 25;
            remainder = VitaeCoreBlockEntity.resolveAmpouleForTier(1);
        }

        if (fuelValue <= 0) {
            return 0;
        }
        candidate.shrink(1);
        if (remainder != null) {
            ItemStack empty = new ItemStack(remainder);
            if (!player.getInventory().add(empty)) {
                player.drop(empty, false);
            }
        }
        return Math.min(spaceNeeded, fuelValue);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        int stored = getStoredMateria(stack);
        tooltipComponents.accept(Component.literal("Stored Vitae Materia: " + stored + " / " + MAX_MATERIA)
                .withStyle(stored >= COST_PER_WARD ? ChatFormatting.GOLD : ChatFormatting.RED));
        tooltipComponents.accept(Component.literal("Right-Click (-10 Vitae Materia): 6m toxin cleanse, 15s Sun-Ward Absorption & +3 sunlit gear mend.")
                .withStyle(ChatFormatting.YELLOW));
        tooltipComponents.accept(Component.literal("Sneak + Right-Click (or tap Vitae Core): Refill from Vitae Ampoules, Essence, or Pollen Ampoules.")
                .withStyle(ChatFormatting.GRAY));
    }
}
