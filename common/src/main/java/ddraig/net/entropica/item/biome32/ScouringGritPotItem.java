package ddraig.net.entropica.item.biome32;

import ddraig.net.entropica.entity.projectile.ScouringGritPotEntity;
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
 * Scouring Grit-Pot ({@code entropica:scouring_grit_pot}) — disposable ceramic grit canister
 * crafted from Scoured Grit-Shards in 3.32 Dust-Scoured Alpine.
 */
public class ScouringGritPotItem extends Item implements ProjectileItem {

    public static final int THROW_COOLDOWN_TICKS = 10;

    public ScouringGritPotItem(Properties properties) {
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
                0.80F
        );
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.SAND_PLACE,
                SoundSource.PLAYERS,
                0.45F,
                1.10F
        );

        if (level instanceof ServerLevel serverLevel) {
            ScouringGritPotEntity pot = new ScouringGritPotEntity(serverLevel, player, stack.copyWithCount(1));
            pot.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.45F, 0.85F);
            serverLevel.addFreshEntity(pot);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new ScouringGritPotEntity(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Disposable ceramic grit canister (consumed on throw).")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Shatters on impact: 2 damage (1 heart), 12s Armor Erosion II, and 3s Blindness.")
                .withStyle(ChatFormatting.AQUA));
    }
}
