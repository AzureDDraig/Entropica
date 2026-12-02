package ddraig.net.entropica.client.renderer.boreal_mire_badger;

import com.mojang.blaze3d.vertex.PoseStack;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.boreal_mire_badger.BorealMireBadgerEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer for Boreal Mire-Badger (entropica:boreal_mire_badger):
 * - Renders the 128x128 (32x HD) full-square UV coat + emissive EyesLayer
 *   (glowing chartreuse-amber eyes & dorsal Soot-Veil spore-cap rims).
 * - getFlipDegrees() == 0.0F so Event 86's 5-phase grounded Y = 0 death animation plays cleanly.
 */
public class BorealMireBadgerRenderer extends MobRenderer<
        BorealMireBadgerEntity,
        BorealMireBadgerRenderState,
        BorealMireBadgerModel
> {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/boreal_mire_badger/boreal_mire_badger.png"
    );
    public static final ResourceLocation GLOW_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/boreal_mire_badger/boreal_mire_badger_glow.png"
    );

    public BorealMireBadgerRenderer(EntityRendererProvider.Context context) {
        super(context, new BorealMireBadgerModel(context.bakeLayer(BorealMireBadgerModel.LAYER_LOCATION)), 0.56F);
        this.addLayer(new BorealMireBadgerSporeGlowLayer(this));
    }

    @Override
    public BorealMireBadgerRenderState createRenderState() {
        return new BorealMireBadgerRenderState();
    }

    @Override
    public void extractRenderState(BorealMireBadgerEntity entity, BorealMireBadgerRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.peatDigForageAnimationState.copyFrom(entity.peatDigForageAnimationState);
        state.clawSwipeSnortAnimationState.copyFrom(entity.clawSwipeSnortAnimationState);
        state.sporeCoatShakeAnimationState.copyFrom(entity.sporeCoatShakeAnimationState);
        state.hurtAnimationState.copyFrom(entity.hurtAnimationState);
        state.deathAnimationState.copyFrom(entity.deathAnimationState);
        state.isAngry = entity.isAngry();

        if (entity.deathTime == 0 && !entity.isDeadOrDying()) {
            float blend = entity.getSmoothedIkBlend(partialTick);
            state.ikBlend = blend;
            state.ikActive = blend > 1.0E-3F;
            state.ikFootFL = BorealMireBadgerLegIK.clampFootDeltaBlocks(entity.getSmoothedIkFootDelta(BorealMireBadgerEntity.LEG_FL, partialTick));
            state.ikFootFR = BorealMireBadgerLegIK.clampFootDeltaBlocks(entity.getSmoothedIkFootDelta(BorealMireBadgerEntity.LEG_FR, partialTick));
            state.ikFootBL = BorealMireBadgerLegIK.clampFootDeltaBlocks(entity.getSmoothedIkFootDelta(BorealMireBadgerEntity.LEG_BL, partialTick));
            state.ikFootBR = BorealMireBadgerLegIK.clampFootDeltaBlocks(entity.getSmoothedIkFootDelta(BorealMireBadgerEntity.LEG_BR, partialTick));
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
    protected void scale(BorealMireBadgerRenderState state, PoseStack poseStack) {
        if (state.isBaby) {
            poseStack.scale(0.55F, 0.55F, 0.55F);
        } else {
            poseStack.scale(1.05F, 1.05F, 1.05F);
        }
    }

    @Override
    protected float getFlipDegrees() {
        return 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(BorealMireBadgerRenderState state) {
        return TEXTURE;
    }

    static class BorealMireBadgerSporeGlowLayer extends EyesLayer<BorealMireBadgerRenderState, BorealMireBadgerModel> {
        private static final RenderType SPORE_GLOW = RenderType.eyes(GLOW_TEXTURE);

        BorealMireBadgerSporeGlowLayer(RenderLayerParent<BorealMireBadgerRenderState, BorealMireBadgerModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return SPORE_GLOW;
        }
    }
}
