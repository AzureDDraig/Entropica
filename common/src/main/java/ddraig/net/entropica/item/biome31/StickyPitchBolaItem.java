package ddraig.net.entropica.item.biome31;

import ddraig.net.entropica.entity.projectile.StickyPitchBolaEntity;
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
 * Sticky Pitch Bola ({@code entropica:sticky_pitch_bola}) — disposable stackable sap-weighted
 * hunting bola crafted from Pine-Rosin Beads and cordage in 3.31 Amber Pine-Vale.
 */
public class StickyPitchBolaItem extends Item implements ProjectileItem {

    public static final int THROW_COOLDOWN_TICKS = 10;

    public StickyPitchBolaItem(Properties properties) {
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
                SoundEvents.SNOWBALL_THROW,
                SoundSource.PLAYERS,
                0.65F,
                0.78F
        );
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.HONEY_BLOCK_SLIDE,
                SoundSource.PLAYERS,
                0.50F,
                1.15F
        );

        if (level instanceof ServerLevel serverLevel) {
            StickyPitchBolaEntity bola = new StickyPitchBolaEntity(serverLevel, player, stack.copyWithCount(1));
            bola.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.55F, 0.8F);
            serverLevel.addFreshEntity(bola);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new StickyPitchBolaEntity(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Disposable sap-weighted hunting bola (consumed on throw).")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Hit: Deals 2 damage (1 heart), pins upward leaps, and inflicts 6s of Slowness III.")
                .withStyle(ChatFormatting.AQUA));
    }
}
