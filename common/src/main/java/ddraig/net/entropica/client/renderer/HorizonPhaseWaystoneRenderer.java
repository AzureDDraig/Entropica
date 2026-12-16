package ddraig.net.entropica.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.entity.HorizonPhaseWaystoneBlockEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * Custom {@link BlockEntityRenderer} for {@code entropica:horizon_phase_waystone}
 * (Model B — {@code Open-Crown Sanctuary Pedestal}):
 * <ul>
 *   <li>Renders a jewel-faceted inner Singularity Crystal Cube ({@code horizon_phase_waystone_core.png})
 *       spinning clockwise on {@code +X / +Y}.</li>
 *   <li>Renders a counter-spinning translucent jade-violet Tesseract Phase-Glass Shell
 *       ({@code horizon_phase_waystone_shell.png}) on {@code -Y / +Z} so the inner gem shines cleanly through!</li>
 *   <li>Dormant dungeon Waystones ({@code !activated}) rest lower &amp; dimmer with slowed drift until
 *       reached and right-clicked to awaken into full bright spinning resonance!</li>
 * </ul>
 */
public class HorizonPhaseWaystoneRenderer implements BlockEntityRenderer<HorizonPhaseWaystoneBlockEntity, HorizonPhaseWaystoneRenderer.WaystoneRenderState> {

    private static final ResourceLocation CORE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "textures/entity/horizon_phase_waystone_core.png");
    private static final ResourceLocation SHELL_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "textures/entity/horizon_phase_waystone_shell.png");
    private static final ResourceLocation WHITE_TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    public HorizonPhaseWaystoneRenderer(BlockEntityRendererProvider.Context context) {
    }

    public AABB getRenderBoundingBox(HorizonPhaseWaystoneBlockEntity blockEntity) {
        return new AABB(blockEntity.getBlockPos()).inflate(1.5D, 2.0D, 1.5D);
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public WaystoneRenderState createRenderState() {
        return new WaystoneRenderState();
    }

    @Override
    public void extractRenderState(
            HorizonPhaseWaystoneBlockEntity be,
            WaystoneRenderState state,
            float partialTick,
            Vec3 cameraPos,
            @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay
    ) {
        BlockEntityRenderState.extractBase(be, state, crumblingOverlay);
        state.activated = be.isActivated();
        state.linkedPartners = be.getLinkedPartnerCount();
        state.selectedTarget = be.getSelectedTargetIndex();
        state.spinBoostTicks = be.getSpinBoostTicks();
        state.posSeed = (be.getBlockPos().asLong() & 0xFFL) * 0.17F;
    }

    @Override
    public void submit(
            WaystoneRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            CameraRenderState cameraRenderState
    ) {
        int light = state.activated ? 15728880 : 7864440;
        int overlay = OverlayTexture.NO_OVERLAY;
        float timeSec = (float) ((System.nanoTime() / 1_000_000_000.0) % 100000.0) + state.posSeed;
        float speedMul = state.activated
                ? (state.spinBoostTicks > 0 ? (1.0F + state.spinBoostTicks * 0.06F) : 1.0F)
                : 0.20F;
        float brightness = state.activated ? 1.0F : 0.52F;

        float cx = 0.5F;
        float cy = (state.activated ? 1.12F : 0.98F) + (state.activated ? 0.035F : 0.012F) * (float) Math.sin(timeSec * 2.1F);
        float cz = 0.5F;

        // 1. Inner Jewel-Faceted Singularity Crystal Cube (+X / +Y clockwise spin)
        collector.submitCustomGeometry(poseStack, RenderType.entityCutoutNoCull(CORE_TEXTURE), (pose, consumer) -> {
            Matrix4f coreMat = new Matrix4f(pose.pose())
                    .translate(cx, cy, cz)
                    .rotateY((float) Math.toRadians(timeSec * 42.0F * speedMul))
                    .rotateX((float) Math.toRadians(35.0F + timeSec * 28.0F * speedMul))
                    .rotateZ((float) Math.toRadians(45.0F));
            renderTexturedCube(coreMat, consumer, 0.165F, brightness, brightness, brightness, 1.0F, light, overlay);
        });

        // 2. Outer Counter-Spinning Translucent Phase-Glass & Jade Tesseract Shell (-Y / +Z counter-spin)
        collector.submitCustomGeometry(poseStack, RenderType.entityTranslucentEmissive(SHELL_TEXTURE), (pose, consumer) -> {
            Matrix4f shellMat = new Matrix4f(pose.pose())
                    .translate(cx, cy, cz)
                    .rotateY((float) Math.toRadians(-timeSec * 31.0F * speedMul + 38.0F))
                    .rotateX((float) Math.toRadians(-28.0F - timeSec * 19.0F * speedMul))
                    .rotateZ((float) Math.toRadians(32.0F));
            renderTexturedCube(shellMat, consumer, 0.255F, brightness, brightness, brightness, state.activated ? 0.92F : 0.45F, light, overlay);
        });

        // 3. Crossed Armillary Gimbal Rings (awaken once activated and resonate brighter with up to 4 linked Waystones!)
        if (state.activated) {
            collector.submitCustomGeometry(poseStack, RenderType.entityTranslucentEmissive(WHITE_TEXTURE), (pose, consumer) -> {
                Matrix4f base = pose.pose();
                float ringAlpha = state.linkedPartners > 0 ? 0.85F : 0.52F;

                Matrix4f ring1 = new Matrix4f(base)
                        .translate(cx, cy, cz)
                        .rotateX((float) Math.toRadians(62.0F))
                        .rotateY((float) Math.toRadians(timeSec * 36.0F * speedMul))
                        .rotateZ((float) Math.toRadians(-24.0F));
                renderFlatRing(ring1, consumer, 0.34F, 0.015F, 0.46F, 0.93F, 0.66F, ringAlpha, light, overlay);

                Matrix4f ring2 = new Matrix4f(base)
                        .translate(cx, cy, cz)
                        .rotateX((float) Math.toRadians(-54.0F))
                        .rotateY((float) Math.toRadians(-timeSec * 29.0F * speedMul))
                        .rotateZ((float) Math.toRadians(32.0F));
                renderFlatRing(ring2, consumer, 0.39F, 0.013F, 0.82F, 0.58F, 1.0F, ringAlpha * 0.9F, light, overlay);

                // Extra equatorial resonance halo when 3 or 4 Waystones are linked in a Void Dungeon network!
                if (state.linkedPartners >= 2) {
                    Matrix4f ring3 = new Matrix4f(base)
                            .translate(cx, cy, cz)
                            .rotateY((float) Math.toRadians(timeSec * 48.0F * speedMul))
                            .rotateX((float) Math.toRadians(14.0F * (float) Math.sin(timeSec * 1.3F)));
                    renderFlatRing(ring3, consumer, 0.43F, 0.011F, 0.58F, 0.96F, 0.78F, 0.70F, light, overlay);
                }
            });
        }
    }

    private static void renderTexturedCube(
            Matrix4f mat,
            VertexConsumer consumer,
            float h,
            float r, float g, float b, float a,
            int light,
            int overlay
    ) {
        // +Y
        quad(mat, consumer, -h,  h, -h,  h,  h, -h,  h,  h,  h, -h,  h,  h, 0, 1, 0, r, g, b, a, light, overlay);
        // -Y
        quad(mat, consumer, -h, -h,  h,  h, -h,  h,  h, -h, -h, -h, -h, -h, 0, -1, 0, r, g, b, a, light, overlay);
        // -Z
        quad(mat, consumer,  h,  h, -h, -h,  h, -h, -h, -h, -h,  h, -h, -h, 0, 0, -1, r, g, b, a, light, overlay);
        // +Z
        quad(mat, consumer, -h,  h,  h,  h,  h,  h,  h, -h,  h, -h, -h,  h, 0, 0, 1, r, g, b, a, light, overlay);
        // -X
        quad(mat, consumer, -h,  h, -h, -h,  h,  h, -h, -h,  h, -h, -h, -h, -1, 0, 0, r, g, b, a, light, overlay);
        // +X
        quad(mat, consumer,  h,  h,  h,  h,  h, -h,  h, -h, -h,  h, -h,  h, 1, 0, 0, r, g, b, a, light, overlay);
    }

    private static void quad(
            Matrix4f mat,
            VertexConsumer consumer,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float nx, float ny, float nz,
            float r, float g, float b, float a,
            int light, int overlay
    ) {
        consumer.addVertex(mat, x0, y0, z0).setColor(r, g, b, a).setUv(0.0F, 0.0F).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
        consumer.addVertex(mat, x1, y1, z1).setColor(r, g, b, a).setUv(1.0F, 0.0F).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
        consumer.addVertex(mat, x2, y2, z2).setColor(r, g, b, a).setUv(1.0F, 1.0F).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
        consumer.addVertex(mat, x3, y3, z3).setColor(r, g, b, a).setUv(0.0F, 1.0F).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
    }

    private static void renderFlatRing(
            Matrix4f mat,
            VertexConsumer consumer,
            float radius,
            float halfWidth,
            float r, float g, float b, float a,
            int light,
            int overlay
    ) {
        int segs = 28;
        float rIn = radius - halfWidth;
        float rOut = radius + halfWidth;
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (2.0 * Math.PI * i / segs);
            float a1 = (float) (2.0 * Math.PI * (i + 1) / segs);
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            quad(mat, consumer,
                    c0 * rIn, 0, s0 * rIn,
                    c0 * rOut, 0, s0 * rOut,
                    c1 * rOut, 0, s1 * rOut,
                    c1 * rIn, 0, s1 * rIn,
                    0, 1, 0, r, g, b, a, light, overlay);
            quad(mat, consumer,
                    c1 * rIn, 0, s1 * rIn,
                    c1 * rOut, 0, s1 * rOut,
                    c0 * rOut, 0, s0 * rOut,
                    c0 * rIn, 0, s0 * rIn,
                    0, -1, 0, r, g, b, a, light, overlay);
        }
    }

    public static class WaystoneRenderState extends BlockEntityRenderState {
        public boolean activated = true;
        public int linkedPartners = 0;
        public int selectedTarget = 0;
        public int spinBoostTicks = 0;
        public float posSeed = 0.0F;
    }
}
