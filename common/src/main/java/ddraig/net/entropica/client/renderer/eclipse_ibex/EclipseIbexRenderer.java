package ddraig.net.entropica.client.renderer.eclipse_ibex;

import com.mojang.blaze3d.vertex.PoseStack;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.eclipse_ibex.EclipseIbexEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class EclipseIbexRenderer extends MobRenderer<
        EclipseIbexEntity,
        EclipseIbexRenderState,
        EclipseIbexModel
> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/eclipse_ibex/eclipse_ibex.png"
    );
    private static final ResourceLocation GLOW_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/eclipse_ibex/eclipse_ibex_glow.png"
    );

    public EclipseIbexRenderer(EntityRendererProvider.Context context) {
        super(context, new EclipseIbexModel(context.bakeLayer(EclipseIbexModel.LAYER_LOCATION)), 0.58F);
        this.addLayer(new EclipseIbexCoronaLayer(this));
    }

    @Override
    public EclipseIbexRenderState createRenderState() {
        return new EclipseIbexRenderState();
    }

    @Override
    public void extractRenderState(EclipseIbexEntity entity, EclipseIbexRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.cliffLeapAnimationState.copyFrom(entity.cliffLeapAnimationState);
        state.hornButtRamAnimationState.copyFrom(entity.hornButtRamAnimationState);
        state.coronaWardBleatAnimationState.copyFrom(entity.coronaWardBleatAnimationState);
        state.hurtAnimationState.copyFrom(entity.hurtAnimationState);
        state.deathAnimationState.copyFrom(entity.deathAnimationState);
    }

    @Override
    protected void scale(EclipseIbexRenderState state, PoseStack poseStack) {
        if (state.isBaby) {
            poseStack.scale(0.55F, 0.55F, 0.55F);
        } else {
            poseStack.scale(1.08F, 1.08F, 1.08F);
        }
    }

    @Override
    protected float getFlipDegrees() {
        // Grounded Y = 0 DEATH keyframe animation (Event 93) handles the collapse cleanly without vanilla 90-deg flip
        return 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(EclipseIbexRenderState state) {
        return TEXTURE;
    }

    static class EclipseIbexCoronaLayer extends EyesLayer<EclipseIbexRenderState, EclipseIbexModel> {
        private static final RenderType CORONA_GLOW = RenderType.eyes(GLOW_TEXTURE);

        EclipseIbexCoronaLayer(RenderLayerParent<EclipseIbexRenderState, EclipseIbexModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return CORONA_GLOW;
        }
    }
}
