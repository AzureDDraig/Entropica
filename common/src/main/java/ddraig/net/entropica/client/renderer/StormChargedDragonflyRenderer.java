package ddraig.net.entropica.client.renderer;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.client.model.StormChargedDragonflyModel;
import ddraig.net.entropica.entity.storm_charged_dragonfly.StormChargedDragonflyEntity;
import ddraig.net.entropica.entity.storm_charged_dragonfly.StormChargedDragonflyRenderState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Renderer for M1 {@code entropica:storm_charged_dragonfly} (Fauna 12):
 * <ul>
 *   <li>Renders the main body &amp; semi-transparent blue-quartz wing blades via
 *       {@link RenderType#entityTranslucent}.</li>
 *   <li>Adds selective emissive {@link EyesLayer} ({@code storm_charged_dragonfly_glow.png})
 *       illuminating the electric-cyan compound eyes, quartz wing rims, and copper lightning-rod tail spike.</li>
 * </ul>
 */
public class StormChargedDragonflyRenderer extends MobRenderer<StormChargedDragonflyEntity, StormChargedDragonflyRenderState, StormChargedDragonflyModel> {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/storm_charged_dragonfly/storm_charged_dragonfly.png"
    );
    public static final ResourceLocation GLOW_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/storm_charged_dragonfly/storm_charged_dragonfly_glow.png"
    );

    public StormChargedDragonflyRenderer(EntityRendererProvider.Context context) {
        super(context, new StormChargedDragonflyModel(context.bakeLayer(StormChargedDragonflyModel.LAYER_LOCATION)), 0.36F);
        this.addLayer(new DragonflyGlowLayer(this));
    }

    @Override
    public StormChargedDragonflyRenderState createRenderState() {
        return new StormChargedDragonflyRenderState();
    }

    @Override
    public void extractRenderState(StormChargedDragonflyEntity entity, StormChargedDragonflyRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.isSupercharged = entity.isSupercharged();
        state.isFlying = entity.isFlying();
        state.lateralBankRoll = entity.getLateralBankRoll(partialTick);
        state.hoverAnimationState.copyFrom(entity.hoverAnimationState);
        state.dartAnimationState.copyFrom(entity.dartAnimationState);
        state.stingAttackAnimationState.copyFrom(entity.stingAttackAnimationState);
        state.superchargeAnimationState.copyFrom(entity.superchargeAnimationState);
    }

    @Override
    protected @Nullable RenderType getRenderType(StormChargedDragonflyRenderState state, boolean bodyVisible, boolean translucent, boolean glowing) {
        if (!bodyVisible && !translucent) {
            return glowing ? RenderType.outline(getTextureLocation(state)) : null;
        }
        return RenderType.entityTranslucent(getTextureLocation(state));
    }

    @Override
    protected int getBlockLightLevel(StormChargedDragonflyEntity entity, BlockPos pos) {
        int minLight = entity.isSupercharged() ? 15 : 8;
        return Math.max(minLight, super.getBlockLightLevel(entity, pos));
    }

    @Override
    public ResourceLocation getTextureLocation(StormChargedDragonflyRenderState state) {
        return TEXTURE;
    }

    static final class DragonflyGlowLayer extends EyesLayer<StormChargedDragonflyRenderState, StormChargedDragonflyModel> {
        private static final RenderType GLOW_TYPE = RenderType.eyes(GLOW_TEXTURE);

        DragonflyGlowLayer(RenderLayerParent<StormChargedDragonflyRenderState, StormChargedDragonflyModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return GLOW_TYPE;
        }
    }
}
