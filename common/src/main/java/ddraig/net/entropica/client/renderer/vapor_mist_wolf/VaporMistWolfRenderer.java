package ddraig.net.entropica.client.renderer.vapor_mist_wolf;

import com.mojang.blaze3d.vertex.PoseStack;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.vapor_mist_wolf.VaporMistWolfEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * Renderer for Vapor-Mist Wolf (entropica:vapor_mist_wolf):
 * - Renders the 128x128 (2x HD) full-square UV coat + emissive EyesLayer (eyes & fumarole throats).
 * - Smoothly transitions to 0.22F Mist-Camouflage translucency when standing in rain, water,
 *   near Steam Vents / Geyser Spouts, or in Volumetric Fog while !isAngry().
 * - getFlipDegrees() == 0.0F so Event 97's grounded Y = 0 death animation plays cleanly.
 */
public class VaporMistWolfRenderer extends MobRenderer<
        VaporMistWolfEntity,
        VaporMistWolfRenderState,
        VaporMistWolfModel
> {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/vapor_mist_wolf/vapor_mist_wolf.png"
    );
    public static final ResourceLocation GLOW_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/vapor_mist_wolf/vapor_mist_wolf_glow.png"
    );

    public VaporMistWolfRenderer(EntityRendererProvider.Context context) {
        super(context, new VaporMistWolfModel(context.bakeLayer(VaporMistWolfModel.LAYER_LOCATION)), 0.52F);
        this.addLayer(new VaporMistWolfEmberGlowLayer(this));
    }

    @Override
    public VaporMistWolfRenderState createRenderState() {
        return new VaporMistWolfRenderState();
    }

    @Override
    public void extractRenderState(VaporMistWolfEntity entity, VaporMistWolfRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.mistBoundAnimationState.copyFrom(entity.mistBoundAnimationState);
        state.vaporPuffBarkAnimationState.copyFrom(entity.vaporPuffBarkAnimationState);
        state.chimneyVentShakeAnimationState.copyFrom(entity.chimneyVentShakeAnimationState);
        state.hurtAnimationState.copyFrom(entity.hurtAnimationState);
        state.deathAnimationState.copyFrom(entity.deathAnimationState);
        state.isAngry = entity.isAngry();
        state.isMistCamouflaged = entity.isMistCamouflaged();
        state.mistCamoAlpha = entity.isAngry() ? 1.0F : entity.getMistCamoAlpha(partialTick);
        state.isSitting = entity.isInSittingPose();
        state.isSleeping = entity.isSleeping();
        state.isTame = entity.isTame();
        state.isDetecting = entity.getDetectingTargetId() != -1;
        state.socialPose = entity.getSocialPose();
        state.socialPoseProgress = entity.getSocialPoseProgress(partialTick);

        boolean suppressIk = state.isSitting
                || state.isSleeping
                || state.socialPose == VaporMistWolfEntity.POSE_ROLLOVER;
        if (entity.deathTime == 0 && !entity.isDeadOrDying() && !suppressIk) {
            float blend = entity.getSmoothedIkBlend(partialTick);
            state.ikBlend = blend;
            state.ikActive = blend > 1.0E-3F;
            state.ikFootFL = VaporMistWolfLegIK.clampFootDeltaBlocks(entity.getSmoothedIkFootDelta(VaporMistWolfEntity.LEG_FL, partialTick));
            state.ikFootFR = VaporMistWolfLegIK.clampFootDeltaBlocks(entity.getSmoothedIkFootDelta(VaporMistWolfEntity.LEG_FR, partialTick));
            state.ikFootBL = VaporMistWolfLegIK.clampFootDeltaBlocks(entity.getSmoothedIkFootDelta(VaporMistWolfEntity.LEG_BL, partialTick));
            state.ikFootBR = VaporMistWolfLegIK.clampFootDeltaBlocks(entity.getSmoothedIkFootDelta(VaporMistWolfEntity.LEG_BR, partialTick));
        } else {
            state.ikActive = false;
            state.ikBlend = 0.0F;
            state.ikFootFL = 0.0F;
            state.ikFootFR = 0.0F;
            state.ikFootBL = 0.0F;
            state.ikFootBR = 0.0F;
        }
    }

    @Override
    protected void scale(VaporMistWolfRenderState state, PoseStack poseStack) {
        if (state.isBaby) {
            poseStack.scale(0.55F, 0.55F, 0.55F);
        } else {
            poseStack.scale(1.02F, 1.02F, 1.02F);
        }
    }

    @Override
    protected float getFlipDegrees() {
        return 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(VaporMistWolfRenderState state) {
        return TEXTURE;
    }

    @Override
    protected @Nullable RenderType getRenderType(VaporMistWolfRenderState state, boolean bodyVisible, boolean translucent, boolean glowing) {
        if (!bodyVisible && !translucent) {
            return glowing ? RenderType.outline(getTextureLocation(state)) : null;
        }
        if ((!state.isAngry && (state.isMistCamouflaged || state.mistCamoAlpha < 0.995F)) || translucent) {
            return RenderType.entityTranslucent(getTextureLocation(state));
        }
        return super.getRenderType(state, bodyVisible, false, glowing);
    }

    @Override
    protected int getModelTint(VaporMistWolfRenderState state) {
        if (!state.isAngry && (state.isMistCamouflaged || state.mistCamoAlpha < 0.995F)) {
            float alpha = Mth.clamp(state.mistCamoAlpha, VaporMistWolfEntity.MIST_CAMO_ALPHA, 1.0F);
            float camoBlend = 1.0F - Mth.clamp(
                    (alpha - VaporMistWolfEntity.MIST_CAMO_ALPHA) / (1.0F - VaporMistWolfEntity.MIST_CAMO_ALPHA),
                    0.0F, 1.0F
            );
            float r = Mth.lerp(camoBlend, 1.0F, 0.94F);
            float g = Mth.lerp(camoBlend, 1.0F, 0.98F);
            float b = 1.0F;
            return ARGB.colorFromFloat(alpha, r, g, b);
        }
        return 0xFFFFFFFF;
    }

    @Override
    protected float getShadowRadius(VaporMistWolfRenderState state) {
        float base = super.getShadowRadius(state);
        if (!state.isAngry && state.mistCamoAlpha < 0.995F) {
            return base * Mth.lerp(Mth.clamp(state.mistCamoAlpha, 0.0F, 1.0F), 0.18F, 1.0F);
        }
        return base;
    }

    static class VaporMistWolfEmberGlowLayer extends EyesLayer<VaporMistWolfRenderState, VaporMistWolfModel> {
        private static final RenderType EMBER_GLOW = RenderType.eyes(GLOW_TEXTURE);

        VaporMistWolfEmberGlowLayer(RenderLayerParent<VaporMistWolfRenderState, VaporMistWolfModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return EMBER_GLOW;
        }
    }
}
