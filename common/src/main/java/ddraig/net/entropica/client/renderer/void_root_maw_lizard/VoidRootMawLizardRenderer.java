package ddraig.net.entropica.client.renderer.void_root_maw_lizard;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.void_root_maw_lizard.VoidRootMawLizardEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class VoidRootMawLizardRenderer extends MobRenderer<
        VoidRootMawLizardEntity,
        VoidRootMawLizardRenderState,
        VoidRootMawLizardModel
> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/void_root_maw_lizard/void_root_maw_lizard.png"
    );
    private static final ResourceLocation EMISSIVE_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/void_root_maw_lizard/void_root_maw_lizard_emissive.png"
    );

    public VoidRootMawLizardRenderer(EntityRendererProvider.Context context) {
        super(context, new VoidRootMawLizardModel(context.bakeLayer(VoidRootMawLizardModel.MODEL_LAYER)), 0.52F);
        this.addLayer(new VoidRootMawLizardEmissiveLayer(this));
    }

    @Override
    public VoidRootMawLizardRenderState createRenderState() {
        return new VoidRootMawLizardRenderState();
    }

    @Override
    public void extractRenderState(VoidRootMawLizardEntity entity, VoidRootMawLizardRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.isClimbingWall = entity.isClimbing();
        state.climbMoveSpeed = entity.getClimbMoveSpeed(partialTick);
        state.climbVerticalDir = entity.getClimbVerticalDir(partialTick);

        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.climbIdleAnimationState.copyFrom(entity.climbIdleAnimationState);
        state.climbAnimationState.copyFrom(entity.climbAnimationState);
        state.climbDownAnimationState.copyFrom(entity.climbDownAnimationState);
        state.climbLedgeAnimationState.copyFrom(entity.climbLedgeAnimationState);

        state.riftJawSnapAnimationState.copyFrom(entity.riftJawSnapAnimationState);
        state.petalFlareAnimationState.copyFrom(entity.petalFlareAnimationState);
        state.blinkOutAnimationState.copyFrom(entity.blinkOutAnimationState);
        state.blinkInAnimationState.copyFrom(entity.blinkInAnimationState);
    }

    @Override
    public ResourceLocation getTextureLocation(VoidRootMawLizardRenderState state) {
        return TEXTURE;
    }

    public static class VoidRootMawLizardEmissiveLayer extends EyesLayer<VoidRootMawLizardRenderState, VoidRootMawLizardModel> {
        private static final RenderType EMISSIVE_GLOW = RenderType.eyes(EMISSIVE_TEXTURE);

        public VoidRootMawLizardEmissiveLayer(RenderLayerParent<VoidRootMawLizardRenderState, VoidRootMawLizardModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return EMISSIVE_GLOW;
        }
    }
}
