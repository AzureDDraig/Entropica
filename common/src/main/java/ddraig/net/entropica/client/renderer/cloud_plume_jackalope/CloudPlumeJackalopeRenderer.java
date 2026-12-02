package ddraig.net.entropica.client.renderer.cloud_plume_jackalope;

import com.mojang.blaze3d.vertex.PoseStack;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.cloud_plume_jackalope.CloudPlumeJackalopeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CloudPlumeJackalopeRenderer extends MobRenderer<
        CloudPlumeJackalopeEntity,
        CloudPlumeJackalopeRenderState,
        CloudPlumeJackalopeModel
> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/cloud_plume_jackalope/cloud_plume_jackalope.png"
    );

    public CloudPlumeJackalopeRenderer(EntityRendererProvider.Context context) {
        super(context, new CloudPlumeJackalopeModel(context.bakeLayer(CloudPlumeJackalopeModel.LAYER_LOCATION)), 0.38F);
    }

    @Override
    public CloudPlumeJackalopeRenderState createRenderState() {
        return new CloudPlumeJackalopeRenderState();
    }

    @Override
    public void extractRenderState(CloudPlumeJackalopeEntity entity, CloudPlumeJackalopeRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.sprintBoundAnimationState.copyFrom(entity.sprintBoundAnimationState);
        state.cloudLeapAnimationState.copyFrom(entity.cloudLeapAnimationState);
        state.alertSniffAnimationState.copyFrom(entity.alertSniffAnimationState);
        state.shedPinionAnimationState.copyFrom(entity.shedPinionAnimationState);
        state.deathAnimationState.copyFrom(entity.deathAnimationState);
        state.sprintBounding = entity.isSprintBounding();
    }

    @Override
    protected void scale(CloudPlumeJackalopeRenderState state, PoseStack poseStack) {
        if (state.isBaby) {
            poseStack.scale(0.55F, 0.55F, 0.55F);
        }
    }

    @Override
    protected float getFlipDegrees() {
        // Custom DEATH keyframe animation handles the 90-degree side topple on root_grp cleanly
        return 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(CloudPlumeJackalopeRenderState state) {
        return TEXTURE;
    }
}
