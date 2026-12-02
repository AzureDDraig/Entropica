package ddraig.net.entropica.client.renderer.aegis_tortoise;

import com.mojang.blaze3d.vertex.PoseStack;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.aegis_tortoise.AegisTortoiseEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class AegisTortoiseRenderer extends MobRenderer<
        AegisTortoiseEntity,
        AegisTortoiseRenderState,
        AegisTortoiseModel
> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/aegis_tortoise/aegis_tortoise.png"
    );
    private static final ResourceLocation GLOW_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/aegis_tortoise/aegis_tortoise_glow.png"
    );

    public AegisTortoiseRenderer(EntityRendererProvider.Context context) {
        super(context, new AegisTortoiseModel(context.bakeLayer(AegisTortoiseModel.LAYER_LOCATION)), 0.82F);
        this.addLayer(new AegisTortoiseRunesLayer(this));
    }

    @Override
    public AegisTortoiseRenderState createRenderState() {
        return new AegisTortoiseRenderState();
    }

    @Override
    public void extractRenderState(AegisTortoiseEntity entity, AegisTortoiseRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.climbMarchAnimationState.copyFrom(entity.climbMarchAnimationState);
        state.shellRetractAnimationState.copyFrom(entity.shellRetractAnimationState);
        state.seismicStompAnimationState.copyFrom(entity.seismicStompAnimationState);
        state.hurtAnimationState.copyFrom(entity.hurtAnimationState);
        state.deathAnimationState.copyFrom(entity.deathAnimationState);
        state.climbingScree = entity.isClimbingScree();
        state.shellRetracted = entity.isShellRetracted();
    }

    @Override
    protected void scale(AegisTortoiseRenderState state, PoseStack poseStack) {
        if (state.isBaby) {
            poseStack.scale(0.58F, 0.58F, 0.58F);
        } else {
            poseStack.scale(1.22F, 1.22F, 1.22F);
        }
    }

    @Override
    protected float getFlipDegrees() {
        // Grounded Y = 0 DEATH keyframe animation handles the plastron settle cleanly without vanilla 90-deg flip
        return 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(AegisTortoiseRenderState state) {
        return TEXTURE;
    }

    static class AegisTortoiseRunesLayer extends EyesLayer<AegisTortoiseRenderState, AegisTortoiseModel> {
        private static final RenderType RUNES_GLOW = RenderType.eyes(GLOW_TEXTURE);

        AegisTortoiseRunesLayer(RenderLayerParent<AegisTortoiseRenderState, AegisTortoiseModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return RUNES_GLOW;
        }
    }
}
