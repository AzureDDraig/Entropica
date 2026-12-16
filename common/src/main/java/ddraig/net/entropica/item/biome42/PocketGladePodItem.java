package ddraig.net.entropica.item.biome42;

import ddraig.net.entropica.entity.projectile.PocketGladePodEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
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
 * Pocket-Glade Seed-Pod ({@code entropica:pocket_glade_pod}) — thrown {@code Null-U + Overgrowth}
 * seed-orb that blooms a temporary {@code 12s} {@code 3x3} hovering moss-and-void stepping-pad
 * in mid-air or on impact, dissolving cleanly afterward ({@code 0} permanent block griefing).
 */
public class PocketGladePodItem extends Item implements ProjectileItem {

    public PocketGladePodItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.SNOWBALL_THROW,
                SoundSource.NEUTRAL,
                0.55F,
                0.85F + level.getRandom().nextFloat() * 0.25F
        );
        player.getCooldowns().addCooldown(stack, 18);

        if (!level.isClientSide()) {
            PocketGladePodEntity pod = new PocketGladePodEntity(level, player, stack.copyWithCount(1));
            pod.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.05F, 0.6F);
            level.addFreshEntity(pod);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.isCreative()) {
            stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new PocketGladePodEntity(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Throw: Blooms a temporary 12s 3x3 hovering moss stepping-pad in mid-air or on impact.")
                .withStyle(ChatFormatting.GREEN));
        tooltipComponents.accept(Component.literal("Cushions all fall damage and dissolves cleanly back into air (0 griefing).")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
