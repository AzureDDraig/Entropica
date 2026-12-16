package ddraig.net.entropica.item.biome37;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.biome37.DeepMossType;
import ddraig.net.entropica.block.biome37.OvergrownDeepslateBlock;
import ddraig.net.entropica.block.biome37.OvergrownDeepslateSlabBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Consumer;

/**
 * Deep Moss Scrap ({@code 5} Deep Moss colors + {@code 5} Glowing Deep Moss variants) —
 * scraped off {@code Overgrown Deepslate} with a {@link ScraperItem}.
 * <ul>
 *   <li>{@code 4x Deep Moss Scrap} crafts {@code 1x Deep Moss Block} (and uncrafts {@code 1 -> 4}).</li>
 *   <li>Right-clicking bare {@link Blocks#DEEPSLATE} (or {@code Normal} Overgrown Deepslate / Slab)
 *       inoculates that Deepslate block with this exact {@link DeepMossType} strain!</li>
 *   <li>Foundational subterranean reagent prepared for upcoming Entropica Alchemy.</li>
 * </ul>
 */
public class DeepMossScrapItem extends Item {

    private static final ResourceLocation OVERGROWN_DEEPSLATE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_deepslate");

    private final DeepMossType mossType;

    public DeepMossScrapItem(DeepMossType mossType, Properties properties) {
        super(properties);
        this.mossType = mossType;
    }

    public DeepMossType getMossType() {
        return this.mossType;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);

        if (state.is(Blocks.DEEPSLATE)) {
            Block overgrown = BuiltInRegistries.BLOCK.getOptional(OVERGROWN_DEEPSLATE_ID).orElse(null);
            if (overgrown instanceof OvergrownDeepslateBlock) {
                level.playSound(context.getPlayer(), pos, SoundEvents.MOSS_PLACE, SoundSource.BLOCKS, 0.85F, 1.05F);
                if (!level.isClientSide()) {
                    level.setBlockAndUpdate(pos, overgrown.defaultBlockState()
                            .setValue(OvergrownDeepslateBlock.MOSS_TYPE, this.mossType));
                    if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                        context.getItemInHand().shrink(1);
                    }
                }
                return InteractionResult.SUCCESS;
            }
        } else if (state.getBlock() instanceof OvergrownDeepslateBlock
                && state.getValue(OvergrownDeepslateBlock.MOSS_TYPE) == DeepMossType.NORMAL) {
            level.playSound(context.getPlayer(), pos, SoundEvents.MOSS_PLACE, SoundSource.BLOCKS, 0.85F, 1.05F);
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, state.setValue(OvergrownDeepslateBlock.MOSS_TYPE, this.mossType));
                if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
            }
            return InteractionResult.SUCCESS;
        } else if (state.getBlock() instanceof OvergrownDeepslateSlabBlock
                && state.getValue(OvergrownDeepslateSlabBlock.MOSS_TYPE) == DeepMossType.NORMAL) {
            level.playSound(context.getPlayer(), pos, SoundEvents.MOSS_PLACE, SoundSource.BLOCKS, 0.85F, 1.05F);
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, state.setValue(OvergrownDeepslateSlabBlock.MOSS_TYPE, this.mossType));
                if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
            }
            return InteractionResult.SUCCESS;
        }

        return super.useOn(context);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> tooltipComponents,
            TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(
                Component.translatable("tooltip.entropica.deep_moss_scrap.desc")
                        .withStyle(ChatFormatting.GRAY)
        );
    }
}
