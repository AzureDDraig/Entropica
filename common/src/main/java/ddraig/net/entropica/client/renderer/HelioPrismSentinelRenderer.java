package ddraig.net.entropica.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.client.model.MirageFataSpriteModel;
import ddraig.net.entropica.entity.helio_prism_sentinel.HelioPrismSentinelEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;

/**
 * Renderer for H1 {@code entropica:helio_prism_sentinel}:
 * <ul>
 *   <li>Reuses the {@code 31}-cube / {@code 15}-bone {@link MirageFataSpriteModel} &amp; {@code 6}-clip
 *       animation rig with custom {@code 64x64} {@code helio_prism_sentinel.png} + selective emissive
 *       {@link EyesLayer} ({@code helio_prism_sentinel_glow.png}).</li>
 *   <li>Renders a 3D Guardian-style spinning crossed-ribbon &amp; core solar lock-on beam
 *       ({@code solar_beam.png}) shifting smoothly from <b>Warm Amber -> Blazing 24k Gold -> White-Hot</b>
 *       over its {@code 3.0s} ({@code 60}-tick) parabolic dish charge!</li>
 * </ul>
 */
public class HelioPrismSentinelRenderer extends MobRenderer<HelioPrismSentinelEntity, MirageFataSpriteRenderState, MirageFataSpriteModel> {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/helio_prism_sentinel/helio_prism_sentinel.png"
    );
    public static final ResourceLocation GLOW_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/helio_prism_sentinel/helio_prism_sentinel_glow.png"
    );
    public static final ResourceLocation BEAM_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/helio_prism_sentinel/solar_beam.png"
    );

    private static final int FULL_LIGHT = 15728880;
    private static final float EYE_HEIGHT_OFFSET = 1.05F;

    public HelioPrismSentinelRenderer(EntityRendererProvider.Context context) {
        super(context, new MirageFataSpriteModel(context.bakeLayer(MirageFataSpriteModel.LAYER_LOCATION)), 0.48F);
        this.addLayer(new HelioPrismGlowLayer(this));
    }

    @Override
    public MirageFataSpriteRenderState createRenderState() {
        return new MirageFataSpriteRenderState();
    }

    @Override
    public void extractRenderState(HelioPrismSentinelEntity entity, MirageFataSpriteRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.mirageIllusionAnimationState.copyFrom(entity.mirageIllusionAnimationState);
        state.hurtAnimationState.copyFrom(entity.hurtAnimationState);
        state.deathAnimationState.copyFrom(entity.deathAnimationState);
        state.isIllusionActive = entity.isMirrorSpinning();
        state.isSolarFocusing = entity.isChargingBeam();

        LivingEntity beamTarget = entity.isChargingBeam() ? entity.getActiveBeamTarget() : null;
        if (beamTarget != null) {
            double sx = Mth.lerp(partialTick, entity.xo, entity.getX());
            double sy = Mth.lerp(partialTick, entity.yo, entity.getY()) + EYE_HEIGHT_OFFSET;
            double sz = Mth.lerp(partialTick, entity.zo, entity.getZ());

            double tx = Mth.lerp(partialTick, beamTarget.xo, beamTarget.getX());
            double ty = Mth.lerp(partialTick, beamTarget.yo, beamTarget.getY()) + beamTarget.getBbHeight() * 0.55D;
            double tz = Mth.lerp(partialTick, beamTarget.zo, beamTarget.getZ());

            state.hasActiveBeam = true;
            state.beamChargeProgress = entity.getBeamChargeProgress(partialTick);
            state.beamDeltaX = (float) (tx - sx);
            state.beamDeltaY = (float) (ty - sy);
            state.beamDeltaZ = (float) (tz - sz);
        } else {
            state.hasActiveBeam = false;
            state.beamChargeProgress = 0.0F;
        }
    }

    @Override
    public void submit(MirageFataSpriteRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraRenderState) {
        super.submit(state, poseStack, collector, cameraRenderState);

        if (!state.hasActiveBeam) {
            return;
        }

        final float progress = state.beamChargeProgress;
        final float dx = state.beamDeltaX;
        final float dy = state.beamDeltaY;
        final float dz = state.beamDeltaZ;
        final float age = state.ageInTicks;

        // Smooth Guardian-style color shift: Warm Amber (0.0) -> Blazing Gold (0.55) -> White-Hot Flash (1.0)
        final float outerR = 1.0F;
        final float outerG = progress < 0.55F
                ? Mth.lerp(progress / 0.55F, 0.58F, 0.84F)
                : Mth.lerp((progress - 0.55F) / 0.45F, 0.84F, 0.98F);
        final float outerB = progress < 0.55F
                ? Mth.lerp(progress / 0.55F, 0.14F, 0.30F)
                : Mth.lerp((progress - 0.55F) / 0.45F, 0.30F, 0.88F);

        final float pulse = 1.0F + 0.22F * Mth.sin(age * (0.45F + progress * 0.85F));
        final float outerThickness = Mth.lerp(progress, 0.08F, 0.19F) * pulse;
        final float coreThickness = outerThickness * 0.46F;
        final float scrollV = -(age * 0.18F);
        final float spinRad = age * (0.14F + 0.24F * progress);

        collector.submitCustomGeometry(poseStack, RenderType.entityTranslucentEmissive(BEAM_TEXTURE), (pose, consumer) -> {
            Matrix4f mat = pose.pose();
            renderSpinningBeam(mat, consumer, 0.0F, EYE_HEIGHT_OFFSET, 0.0F,
                    dx, EYE_HEIGHT_OFFSET + dy, dz,
                    outerR, outerG, outerB, 0.72F + 0.22F * progress, outerThickness, scrollV, spinRad);
            renderSpinningBeam(mat, consumer, 0.0F, EYE_HEIGHT_OFFSET, 0.0F,
                    dx, EYE_HEIGHT_OFFSET + dy, dz,
                    1.0F, 0.99F, 0.92F, 0.92F, coreThickness, scrollV * 1.4F, -spinRad * 1.2F);
        });
    }

    private static void renderSpinningBeam(
            Matrix4f pose,
            VertexConsumer consumer,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float r, float g, float b, float a,
            float thickness,
            float vOffset,
            float spinRad
    ) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dz = z2 - z1;
        float len = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-3F) {
            return;
        }

        float ux = dx / len;
        float uy = dy / len;
        float uz = dz / len;

        float bx, by, bz;
        if (Math.abs(uy) < 0.95F) {
            bx = -uz;
            by = 0.0F;
            bz = ux;
        } else {
            bx = 0.0F;
            by = -uz;
            bz = uy;
        }
        float bLen = Mth.sqrt(bx * bx + by * by + bz * bz);
        if (bLen > 1.0E-4F) {
            bx /= bLen;
            by /= bLen;
            bz /= bLen;
        }
        float cx = uy * bz - uz * by;
        float cy = uz * bx - ux * bz;
        float cz = ux * by - uy * bx;

        float cs = Mth.cos(spinRad);
        float sn = Mth.sin(spinRad);
        float px = (bx * cs + cx * sn) * thickness;
        float py = (by * cs + cy * sn) * thickness;
        float pz = (bz * cs + cz * sn) * thickness;

        float qx = (-bx * sn + cx * cs) * thickness;
        float qy = (-by * sn + cy * cs) * thickness;
        float qz = (-bz * sn + cz * cs) * thickness;

        float vEnd = vOffset + len * 0.85F;
        int ov = OverlayTexture.NO_OVERLAY;

        // Ribbon 1 (double-sided)
        emitRibbonQuad(pose, consumer, x1, y1, z1, x2, y2, z2, px, py, pz, r, g, b, a, vOffset, vEnd, ov);
        emitRibbonQuad(pose, consumer, x1, y1, z1, x2, y2, z2, -px, -py, -pz, r, g, b, a, vOffset, vEnd, ov);
        // Ribbon 2 orthogonal (double-sided)
        emitRibbonQuad(pose, consumer, x1, y1, z1, x2, y2, z2, qx, qy, qz, r, g, b, a, vOffset, vEnd, ov);
        emitRibbonQuad(pose, consumer, x1, y1, z1, x2, y2, z2, -qx, -qy, -qz, r, g, b, a, vOffset, vEnd, ov);
    }

    private static void emitRibbonQuad(
            Matrix4f pose,
            VertexConsumer consumer,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float ox, float oy, float oz,
            float r, float g, float b, float a,
            float v0, float v1,
            int ov
    ) {
        consumer.addVertex(pose, x1 - ox, y1 - oy, z1 - oz).setColor(r, g, b, a).setUv(0.0F, v0).setOverlay(ov).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(pose, x1 + ox, y1 + oy, z1 + oz).setColor(r, g, b, a).setUv(1.0F, v0).setOverlay(ov).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(pose, x2 + ox, y2 + oy, z2 + oz).setColor(r, g, b, a).setUv(1.0F, v1).setOverlay(ov).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(pose, x2 - ox, y2 - oy, z2 - oz).setColor(r, g, b, a).setUv(0.0F, v1).setOverlay(ov).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
    }

    @Override
    protected float getFlipDegrees() {
        return 0.0F;
    }

    @Override
    protected int getBlockLightLevel(HelioPrismSentinelEntity entity, BlockPos pos) {
        int minGlow = entity.isChargingBeam() ? 15 : 12;
        return Math.max(minGlow, super.getBlockLightLevel(entity, pos));
    }

    @Override
    public ResourceLocation getTextureLocation(MirageFataSpriteRenderState state) {
        return TEXTURE;
    }

    static class HelioPrismGlowLayer extends EyesLayer<MirageFataSpriteRenderState, MirageFataSpriteModel> {
        private static final RenderType GLOW_TYPE = RenderType.eyes(GLOW_TEXTURE);

        HelioPrismGlowLayer(RenderLayerParent<MirageFataSpriteRenderState, MirageFataSpriteModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return GLOW_TYPE;
        }
    }
}
