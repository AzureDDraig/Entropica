package ddraig.net.entropica.client.renderer;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.client.model.NighthauntFelineModel;
import ddraig.net.entropica.entity.nighthaunt_feline.NighthauntFelineEntity;
import ddraig.net.entropica.entity.nighthaunt_feline.NighthauntFelineRenderState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer for M1 — Nighthaunt Feline ({@code entropica:nighthaunt_feline}, Canonical Fauna 35)
 * with pixel-aligned {@code 64x64} emissive neon-purple spots, glowing magenta eyes, and tail-tip {@link EyesLayer}.
 */
public class NighthauntFelineRenderer extends MobRenderer<
        NighthauntFelineEntity,
        NighthauntFelineRenderState,
        NighthauntFelineModel
> {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/nighthaunt_feline/nighthaunt_feline.png"
    );
    public static final ResourceLocation EYES_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/nighthaunt_feline/nighthaunt_feline_eyes.png"
    );

    public NighthauntFelineRenderer(EntityRendererProvider.Context context) {
        super(context, new NighthauntFelineModel(context.bakeLayer(NighthauntFelineModel.LAYER_LOCATION)), 0.56F);
        this.addLayer(new NighthauntFelineEyesLayer(this));
    }

    @Override
    public NighthauntFelineRenderState createRenderState() {
        return new NighthauntFelineRenderState();
    }

    @Override
    public void extractRenderState(NighthauntFelineEntity entity, NighthauntFelineRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.blinkInAnimationState.copyFrom(entity.blinkInAnimationState);
    }

    @Override
    public ResourceLocation getTextureLocation(NighthauntFelineRenderState state) {
        return TEXTURE;
    }

    static final class NighthauntFelineEyesLayer extends EyesLayer<NighthauntFelineRenderState, NighthauntFelineModel> {
        private static final RenderType EYES_TYPE = RenderType.eyes(EYES_TEXTURE);

        NighthauntFelineEyesLayer(RenderLayerParent<NighthauntFelineRenderState, NighthauntFelineModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return EYES_TYPE;
        }
    }
}
