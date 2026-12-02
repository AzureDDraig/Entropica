package ddraig.net.entropica.item.biome35;

import ddraig.net.entropica.entity.projectile.ZephyrGaleDiscEntity;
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
 * Zephyr Gale-Disc ({@code entropica:zephyr_gale_disc}) — disposable thrown Aegis-Quartz and
 * wind-fiber disc crafted in {@code 3.35 Aura Alpine}.
 */
public class ZephyrGaleDiscItem extends Item implements ProjectileItem {

    public static final int THROW_COOLDOWN_TICKS = 12;

    public ZephyrGaleDiscItem(Properties properties) {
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
                SoundEvents.BREEZE_SHOOT,
                SoundSource.PLAYERS,
                0.70F,
                1.35F
        );
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS,
                0.55F,
                1.40F
        );

        if (level instanceof ServerLevel serverLevel) {
            ZephyrGaleDiscEntity disc = new ZephyrGaleDiscEntity(serverLevel, player, stack.copyWithCount(1));
            disc.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.75F, 0.45F);
            serverLevel.addFreshEntity(disc);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new ZephyrGaleDiscEntity(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Lightweight Aegis-Quartz wind disc (consumed on throw).")
                .withStyle(ChatFormatting.AQUA));
        tooltipComponents.accept(Component.literal("Direct hit: 2 damage (1 heart), crisp wind-gust knockback & 3s Slow Falling.")
                .withStyle(ChatFormatting.GRAY));
    }
}
