package ddraig.net.entropica.item.biome33;

import ddraig.net.entropica.entity.projectile.HematiteRidgeSpikeEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Hematite Ridge-Spike ({@code entropica:hematite_ridge_spike}) — disposable thrown barbed
 * quartz-hematite spike crafted from Sanguine Hematite Shards in {@code 3.33 Blood-Stone Ridges}.
 */
public class HematiteRidgeSpikeItem extends Item implements ProjectileItem {

    public static final int THROW_COOLDOWN_TICKS = 8;

    public HematiteRidgeSpikeItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.getCooldowns().addCooldown(stack, THROW_COOLDOWN_TICKS);

        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ARROW_SHOOT,
                SoundSource.PLAYERS,
                0.70F,
                1.15F
        );

        if (level instanceof ServerLevel serverLevel) {
            HematiteRidgeSpikeEntity spike = new HematiteRidgeSpikeEntity(serverLevel, player, stack.copyWithCount(1));
            spike.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.65F, 0.65F);
            serverLevel.addFreshEntity(spike);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new HematiteRidgeSpikeEntity(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Disposable barbed quartz-hematite throwing spike (consumed on throw).")
                .withStyle(ChatFormatting.RED));
        tooltipComponents.accept(Component.literal("Direct hit: 2 damage (1 heart) and 6s Bleeding I.")
                .withStyle(ChatFormatting.GRAY));
    }
}
