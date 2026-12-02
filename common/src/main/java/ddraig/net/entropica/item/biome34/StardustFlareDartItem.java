package ddraig.net.entropica.item.biome34;

import ddraig.net.entropica.entity.projectile.StardustFlareDartEntity;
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
 * Stardust Flare-Dart ({@code entropica:stardust_flare_dart}) — disposable thrown starlight
 * crystal dart crafted from Stardust Fragments &amp; Stardust Bell Petals in {@code 3.34 Astral Valleys}.
 */
public class StardustFlareDartItem extends Item implements ProjectileItem {

    public static final int THROW_COOLDOWN_TICKS = 8;

    public StardustFlareDartItem(Properties properties) {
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
                0.65F,
                1.30F
        );
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS,
                0.55F,
                1.45F
        );

        if (level instanceof ServerLevel serverLevel) {
            StardustFlareDartEntity dart = new StardustFlareDartEntity(serverLevel, player, stack.copyWithCount(1));
            dart.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.75F, 0.50F);
            serverLevel.addFreshEntity(dart);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new StardustFlareDartEntity(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Disposable starlight crystal flare-dart (consumed on throw).")
                .withStyle(ChatFormatting.AQUA));
        tooltipComponents.accept(Component.literal("Direct hit: 2 damage (1 heart), 10s Glowing & 3s Slowness I.")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
