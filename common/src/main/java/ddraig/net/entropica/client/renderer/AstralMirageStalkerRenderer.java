package ddraig.net.entropica.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.client.model.AstralMirageStalkerModel;
import ddraig.net.entropica.entity.astral_mirage_stalker.AstralMirageStalkerEntity;
import ddraig.net.entropica.entity.astral_mirage_stalker.AstralMirageStalkerRenderState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * Renderer for M1 — Astral Mirage Stalker ({@code entropica:astral_mirage_stalker}, Canonical 4.50 Fauna 6).
 * <ul>
 *   <li>Supports all 3 coats: {@code Midnight Indigo} ({@code 75%}), {@code Eclipse Black} ({@code 20%}),
 *       and rare {@code Nova Gold} ({@code 5%}, emitting minimum block light {@code 8}).</li>
 *   <li>Renders with {@link RenderType#entityTranslucent} and {@link #getModelTint} fading smoothly down to
 *       {@code 0.20F} ({@code 80%} translucent) in twilight mist &amp; forest shade while its glowing feline eyes,
 *       constellation stars, and twin tail-lantern tips gleam softly on an emissive layer.</li>
 * </ul>
 */
public class AstralMirageStalkerRenderer extends MobRenderer<
        AstralMirageStalkerEntity,
        AstralMirageStalkerRenderState,
        AstralMirageStalkerModel
> {

    public static final ResourceLocation TEXTURE_INDIGO = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/astral_mirage_stalker/astral_mirage_stalker_indigo.png");
    public static final ResourceLocation TEXTURE_ECLIPSE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/astral_mirage_stalker/astral_mirage_stalker_eclipse.png");
    public static final ResourceLocation TEXTURE_NOVA = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/astral_mirage_stalker/astral_mirage_stalker_nova.png");

    public static final ResourceLocation EYES_INDIGO = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/astral_mirage_stalker/astral_mirage_stalker_indigo_eyes.png");
    public static final ResourceLocation EYES_ECLIPSE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/astral_mirage_stalker/astral_mirage_stalker_eclipse_eyes.png");
    public static final ResourceLocation EYES_NOVA = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/astral_mirage_stalker/astral_mirage_stalker_nova_eyes.png");

    public AstralMirageStalkerRenderer(EntityRendererProvider.Context context) {
        super(context, new AstralMirageStalkerModel(context.bakeLayer(AstralMirageStalkerModel.LAYER_LOCATION)), 0.62F);
        this.addLayer(new StalkerConstellationEyesLayer(this));
    }

    @Override
    public AstralMirageStalkerRenderState createRenderState() {
        return new AstralMirageStalkerRenderState();
    }

    @Override
    public void extractRenderState(AstralMirageStalkerEntity entity, AstralMirageStalkerRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.coatVariant = entity.getCoatVariant();
        state.mirageAlpha = entity.getSmoothedMirageAlpha(partialTick);
        state.revealed = entity.isCurrentlyGlowing();
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.pounceAnimationState.copyFrom(entity.pounceAnimationState);
        state.tailSpinAnimationState.copyFrom(entity.tailSpinAnimationState);
    }

    @Override
    public ResourceLocation getTextureLocation(AstralMirageStalkerRenderState state) {
        return switch (state.coatVariant) {
            case AstralMirageStalkerEntity.COAT_ECLIPSE -> TEXTURE_ECLIPSE;
            case AstralMirageStalkerEntity.COAT_NOVA_GOLD -> TEXTURE_NOVA;
            default -> TEXTURE_INDIGO;
        };
    }

    @Override
    protected @Nullable RenderType getRenderType(AstralMirageStalkerRenderState state,
                                                 boolean bodyVisible, boolean translucent, boolean glowing) {
        if (!bodyVisible && !translucent) {
            return glowing ? RenderType.outline(getTextureLocation(state)) : null;
        }
        return RenderType.entityTranslucent(getTextureLocation(state));
    }

    @Override
    protected int getModelTint(AstralMirageStalkerRenderState state) {
        float alpha = Mth.clamp(state.mirageAlpha, AstralMirageStalkerEntity.MIST_CLOAK_ALPHA, 1.0F);
        return ARGB.colorFromFloat(alpha, 1.0F, 1.0F, 1.0F);
    }

    @Override
    protected int getBlockLightLevel(AstralMirageStalkerEntity entity, BlockPos pos) {
        if (entity.getCoatVariant() == AstralMirageStalkerEntity.COAT_NOVA_GOLD) {
            return Math.max(8, super.getBlockLightLevel(entity, pos));
        }
        return super.getBlockLightLevel(entity, pos);
    }

    @Override
    protected float getShadowRadius(AstralMirageStalkerRenderState state) {
        return super.getShadowRadius(state) * Mth.clamp(state.mirageAlpha, 0.25F, 1.0F);
    }

    static final class StalkerConstellationEyesLayer extends RenderLayer<AstralMirageStalkerRenderState, AstralMirageStalkerModel> {
        private static final RenderType TYPE_INDIGO = RenderType.eyes(EYES_INDIGO);
        private static final RenderType TYPE_ECLIPSE = RenderType.eyes(EYES_ECLIPSE);
        private static final RenderType TYPE_NOVA = RenderType.eyes(EYES_NOVA);

        StalkerConstellationEyesLayer(RenderLayerParent<AstralMirageStalkerRenderState, AstralMirageStalkerModel> parent) {
            super(parent);
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight,
                           AstralMirageStalkerRenderState state, float yRot, float xRot) {
            RenderType type = switch (state.coatVariant) {
                case AstralMirageStalkerEntity.COAT_ECLIPSE -> TYPE_ECLIPSE;
                case AstralMirageStalkerEntity.COAT_NOVA_GOLD -> TYPE_NOVA;
                default -> TYPE_INDIGO;
            };
            collector.order(1).submitModel(
                    this.getParentModel(),
                    state,
                    poseStack,
                    type,
                    15728640,
                    OverlayTexture.NO_OVERLAY,
                    -1,
                    null,
                    state.outlineColor,
                    null
            );
        }
    }
}
