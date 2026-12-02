package ddraig.net.entropica.item.biome27;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.LuminousBastionEffect;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.biome.Biome;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Kintsugi Sapphire Toolset ({@code Sword}, {@code Pickaxe}, {@code Axe}, {@code Shovel}, {@code Hoe}) —
 * gold-mended cobalt Aegis sapphire tools of 3.27 Luminous Crags ({@code 1450} uses, {@code 8.5F}
 * speed, {@code 3.0F} attack damage bonus, {@code 22} enchantability).
 * Passively mends {@code 1} durability every {@code 160} ticks when carried in
 * {@code entropica:luminous_crags}, while blessed with {@code Luminous Bastion}, or under open daytime sky.
 */
public class KintsugiSapphireToolItem extends Item {

    public static final TagKey<Item> REPAIRS_KINTSUGI_SAPPHIRE = TagKey.create(
            Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "repairs_kintsugi_sapphire_armor")
    );

    public static final ResourceKey<Biome> LUMINOUS_CRAGS = ResourceKey.create(
            Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "luminous_crags")
    );

    public static final ToolMaterial MATERIAL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
            1450,
            8.5F,
            3.0F,
            22,
            REPAIRS_KINTSUGI_SAPPHIRE
    );

    public static final int SELF_MEND_INTERVAL_TICKS = 160;

    public KintsugiSapphireToolItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);

        if (!stack.isDamaged() || !(entity instanceof LivingEntity living)) {
            return;
        }

        if (level.getGameTime() % SELF_MEND_INTERVAL_TICKS != 0L) {
            return;
        }

        BlockPos pos = living.blockPosition();
        boolean inLuminousCrags = level.getBiome(pos).is(LUMINOUS_CRAGS);
        boolean hasLuminousBastion = LuminousBastionEffect.hasLuminousBastion(living);
        boolean underDaytimeSky = level.canSeeSky(pos.above()) && level.isBrightOutside();

        if (inLuminousCrags || hasLuminousBastion || underDaytimeSky) {
            stack.setDamageValue(Math.max(0, stack.getDamageValue() - 1));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Kintsugi Seam: Slowly mends 1 durability / 8s in Luminous Crags, under Luminous Bastion, or in open sunlight.")
                .withStyle(ChatFormatting.GOLD));
    }
}
