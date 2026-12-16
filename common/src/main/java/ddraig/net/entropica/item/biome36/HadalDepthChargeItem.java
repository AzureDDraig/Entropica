package ddraig.net.entropica.item.biome36;

import ddraig.net.entropica.entity.projectile.HadalDepthChargeEntity;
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
 * Hadal Depth-Charge ({@code entropica:hadal_depth_charge}) — disposable thrown Deep-Sea Slate
 * hydro-pressure sphere crafted in {@code 3.36 Cold Abyssal Chasm}.
 */
public class HadalDepthChargeItem extends Item implements ProjectileItem {

    public static final int THROW_COOLDOWN_TICKS = 14;

    public HadalDepthChargeItem(Properties properties) {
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
                SoundEvents.TRIDENT_RIPTIDE_1.value(),
                SoundSource.PLAYERS,
                0.65F,
                1.35F
        );

        if (level instanceof ServerLevel serverLevel) {
            HadalDepthChargeEntity charge = new HadalDepthChargeEntity(serverLevel, player, stack.copyWithCount(1));
            charge.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.55F, 0.50F);
            serverLevel.addFreshEntity(charge);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new HadalDepthChargeEntity(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Pressurized Deep-Sea Slate hydro-sphere (0 block griefing, consumed on throw).")
                .withStyle(ChatFormatting.DARK_AQUA));
        tooltipComponents.accept(Component.literal("Impact: 2 damage (1 heart), 3.5m water-shockwave push & 5s Slowness II.")
                .withStyle(ChatFormatting.GRAY));
    }
}
