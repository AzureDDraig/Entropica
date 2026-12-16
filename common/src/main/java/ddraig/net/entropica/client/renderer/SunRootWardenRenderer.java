package ddraig.net.entropica.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.client.model.BarrowWightGolemModel;
import ddraig.net.entropica.entity.sun_root_warden.SunRootWardenEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer for H2 {@code entropica:sun_root_warden}:
 * <ul>
 *   <li>Reuses the {@code 37}-cube / {@code 19}-bone {@link BarrowWightGolemModel} &amp; {@code 9}-clip
 *       animation rig with custom {@code 128x128} {@code sun_root_warden.png} + selective emissive
 *       {@link EyesLayer} ({@code sun_root_warden_glow.png}).</li>
 *   <li>Automatically hides the glowing golden eyes &amp; ribcage sun-heart while slumbering in
 *       {@link SunRootWardenEntity#STATE_DORMANT} so its mossy cistern idol disguise blends seamlessly!</li>
 * </ul>
 */
public class SunRootWardenRenderer extends MobRenderer<SunRootWardenEntity, BarrowWightGolemRenderState, BarrowWightGolemModel> {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/sun_root_warden/sun_root_warden.png"
    );
    public static final ResourceLocation GLOW_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/sun_root_warden/sun_root_warden_glow.png"
    );

    public SunRootWardenRenderer(EntityRendererProvider.Context context) {
        super(context, new BarrowWightGolemModel(context.bakeLayer(BarrowWightGolemModel.LAYER_LOCATION)), 0.85F);
        this.addLayer(new SunRootWardenGlowLayer(this));
    }

    @Override
    public BarrowWightGolemRenderState createRenderState() {
        return new BarrowWightGolemRenderState();
    }

    @Override
    public void extractRenderState(SunRootWardenEntity entity, BarrowWightGolemRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.soulfireBurstAnimationState.copyFrom(entity.soulfireBurstAnimationState);
        state.dormantEnterAnimationState.copyFrom(entity.dormantEnterAnimationState);
        state.dormantAnimationState.copyFrom(entity.dormantAnimationState);
        state.awakenAnimationState.copyFrom(entity.awakenAnimationState);
        state.hurtAnimationState.copyFrom(entity.hurtAnimationState);
        state.deathAnimationState.copyFrom(entity.deathAnimationState);
        state.sentinelState = entity.getSentinelState();
        state.isBurstingSoulfire = entity.isBurstingPollen();
    }

    @Override
    protected float getFlipDegrees() {
        return 0.0F;
    }

    @Override
    protected int getBlockLightLevel(SunRootWardenEntity entity, BlockPos pos) {
        int coreLight;
        if (entity.isDeadOrDying()) {
            coreLight = 2;
        } else if (entity.isBurstingPollen()) {
            coreLight = 15;
        } else if (entity.getSentinelState() == SunRootWardenEntity.STATE_DORMANT) {
            coreLight = 4;
        } else {
            coreLight = 12;
        }
        return Math.max(coreLight, super.getBlockLightLevel(entity, pos));
    }

    @Override
    public ResourceLocation getTextureLocation(BarrowWightGolemRenderState state) {
        return TEXTURE;
    }

    static class SunRootWardenGlowLayer extends EyesLayer<BarrowWightGolemRenderState, BarrowWightGolemModel> {
        private static final RenderType GLOW_TYPE = RenderType.eyes(GLOW_TEXTURE);

        SunRootWardenGlowLayer(RenderLayerParent<BarrowWightGolemRenderState, BarrowWightGolemModel> parent) {
            super(parent);
        }

        @Override
        public void submit(
                PoseStack poseStack,
                SubmitNodeCollector collector,
                int packedLight,
                BarrowWightGolemRenderState state,
                float yRot,
                float xRot
        ) {
            if (state.sentinelState == SunRootWardenEntity.STATE_DORMANT || state.deathTime > 0.0F) {
                return;
            }
            super.submit(poseStack, collector, packedLight, state, yRot, xRot);
        }

        @Override
        public RenderType renderType() {
            return GLOW_TYPE;
        }
    }
}
