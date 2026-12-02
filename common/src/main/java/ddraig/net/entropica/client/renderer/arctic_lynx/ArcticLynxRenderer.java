package ddraig.net.entropica.client.renderer.arctic_lynx;

import com.mojang.blaze3d.vertex.PoseStack;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.arctic_lynx.ArcticLynxEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ArcticLynxRenderer extends MobRenderer<
        ArcticLynxEntity,
        ArcticLynxRenderState,
        ArcticLynxModel
> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/arctic_lynx/arctic_lynx.png"
    );

    public ArcticLynxRenderer(EntityRendererProvider.Context context) {
        super(context, new ArcticLynxModel(context.bakeLayer(ArcticLynxModel.LAYER_LOCATION)), 0.46F);
    }

    @Override
    public ArcticLynxRenderState createRenderState() {
        return new ArcticLynxRenderState();
    }

    @Override
    public void extractRenderState(ArcticLynxEntity entity, ArcticLynxRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.sprintAnimationState.copyFrom(entity.sprintAnimationState);
        state.groomShakeAnimationState.copyFrom(entity.groomShakeAnimationState);
        state.pounceSwipeAnimationState.copyFrom(entity.pounceSwipeAnimationState);
        state.alertHissAnimationState.copyFrom(entity.alertHissAnimationState);
        state.deathAnimationState.copyFrom(entity.deathAnimationState);
        state.sprintingBound = entity.isSprintingBound();
    }

    @Override
    protected void scale(ArcticLynxRenderState state, PoseStack poseStack) {
        if (state.isBaby) {
            poseStack.scale(0.55F, 0.55F, 0.55F);
        }
    }

    @Override
    protected float getFlipDegrees() {
        // Grounded Y = 0 DEATH keyframe animation handles the 90-degree flank collapse on root_grp cleanly
        return 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(ArcticLynxRenderState state) {
        return TEXTURE;
    }
}
