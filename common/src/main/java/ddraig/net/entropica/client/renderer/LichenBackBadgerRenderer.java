package ddraig.net.entropica.client.renderer;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.client.model.LichenBackBadgerModel;
import ddraig.net.entropica.entity.lichen_back_badger.LichenBackBadgerEntity;
import ddraig.net.entropica.entity.lichen_back_badger.LichenBackBadgerRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer for M3 — Lichen-Back Badger ({@code entropica:lichen_back_badger}, Canonical Fauna 28).
 */
public class LichenBackBadgerRenderer extends MobRenderer<
        LichenBackBadgerEntity,
        LichenBackBadgerRenderState,
        LichenBackBadgerModel
> {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/lichen_back_badger/lichen_back_badger.png"
    );

    public LichenBackBadgerRenderer(EntityRendererProvider.Context context) {
        super(context, new LichenBackBadgerModel(context.bakeLayer(LichenBackBadgerModel.LAYER_LOCATION)), 0.52F);
    }

    @Override
    public LichenBackBadgerRenderState createRenderState() {
        return new LichenBackBadgerRenderState();
    }

    @Override
    public void extractRenderState(LichenBackBadgerEntity entity, LichenBackBadgerRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.digInAnimationState.copyFrom(entity.digInAnimationState);
        state.digHoldAnimationState.copyFrom(entity.digHoldAnimationState);
        state.digOutAnimationState.copyFrom(entity.digOutAnimationState);
    }

    @Override
    public ResourceLocation getTextureLocation(LichenBackBadgerRenderState state) {
        return TEXTURE;
    }
}
