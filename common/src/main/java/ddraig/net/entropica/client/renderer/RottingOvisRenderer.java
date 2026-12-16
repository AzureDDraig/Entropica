package ddraig.net.entropica.client.renderer;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.ovis.RottingOvisEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class RottingOvisRenderer extends MobRenderer<RottingOvisEntity, RimeBackOvisRenderState, RimeBackOvisModel> {
    private static final ResourceLocation ROTTING_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/ovis/rotting_back_ovis.png");

    public RottingOvisRenderer(EntityRendererProvider.Context context) {
        super(context, new RimeBackOvisModel(context.bakeLayer(RimeBackOvisModel.LAYER_LOCATION)), 0.6F);
    }

    @Override
    public RimeBackOvisRenderState createRenderState() {
        return new RimeBackOvisRenderState();
    }

    @Override
    public void extractRenderState(RottingOvisEntity entity, RimeBackOvisRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.isSheared = entity.isSheared();
        state.isBraced = entity.isBraced();
        state.isStunned = entity.isStunned();
        state.isCharging = entity.isCharging();
        state.variant = 0;

        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.runAnimationState.copyFrom(entity.runAnimationState);
        state.grazeAnimationState.copyFrom(entity.grazeAnimationState);
        state.restAnimationState.copyFrom(entity.restAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.headbuttAnimationState.copyFrom(entity.headbuttAnimationState);
    }

    @Override
    public ResourceLocation getTextureLocation(RimeBackOvisRenderState state) {
        return ROTTING_TEXTURE;
    }
}
