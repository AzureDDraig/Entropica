package ddraig.net.entropica.client.renderer;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.client.model.SylvanBarkBoarModel;
import ddraig.net.entropica.entity.sylvan_bark_boar.SylvanBarkBoarEntity;
import ddraig.net.entropica.entity.sylvan_bark_boar.SylvanBarkBoarRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer for M3 Sylvan Bark-Boar ({@code entropica:sylvan_bark_boar}, Canonical Fauna 27).
 */
public class SylvanBarkBoarRenderer extends MobRenderer<
        SylvanBarkBoarEntity,
        SylvanBarkBoarRenderState,
        SylvanBarkBoarModel
> {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/sylvan_bark_boar/sylvan_bark_boar.png"
    );

    public SylvanBarkBoarRenderer(EntityRendererProvider.Context context) {
        super(context, new SylvanBarkBoarModel(context.bakeLayer(SylvanBarkBoarModel.LAYER_LOCATION)), 0.70F);
    }

    @Override
    public SylvanBarkBoarRenderState createRenderState() {
        return new SylvanBarkBoarRenderState();
    }

    @Override
    public void extractRenderState(SylvanBarkBoarEntity entity, SylvanBarkBoarRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.hasSaplings = entity.hasSaplings();
        state.isCharging = entity.isCharging();
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.chargeAnimationState.copyFrom(entity.chargeAnimationState);
        state.grazeAnimationState.copyFrom(entity.grazeAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
    }

    @Override
    public ResourceLocation getTextureLocation(SylvanBarkBoarRenderState state) {
        return TEXTURE;
    }
}
