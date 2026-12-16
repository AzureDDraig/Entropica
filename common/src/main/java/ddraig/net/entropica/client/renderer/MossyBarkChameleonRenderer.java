package ddraig.net.entropica.client.renderer;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.client.model.MossyBarkChameleonModel;
import ddraig.net.entropica.entity.mossy_bark_chameleon.MossyBarkChameleonEntity;
import ddraig.net.entropica.entity.mossy_bark_chameleon.MossyBarkChameleonRenderState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * Translucent Mirage-camouflage &amp; adaptive substrate-tinting renderer for
 * M2 Mossy Bark-Chameleon ({@code entropica:mossy_bark_chameleon}, Canonical Fauna 10).
 * <ul>
 *   <li>Uses {@link RenderType#entityTranslucent(ResourceLocation)} and overrides
 *       {@link #getModelTint(MossyBarkChameleonRenderState)} returning
 *       {@code ARGB.colorFromFloat(state.cloakAlpha, state.tintR, state.tintG, state.tintB)}.</li>
 *   <li>Smoothly transitions between {@code 1.00F} opaque mossy bark while walking, {@code 0.22F} glassy
 *       camouflage while perched still, and {@code 0.15F} deep Mirage Cloak right after a startle pushback.</li>
 * </ul>
 */
public class MossyBarkChameleonRenderer extends MobRenderer<
        MossyBarkChameleonEntity,
        MossyBarkChameleonRenderState,
        MossyBarkChameleonModel
> {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/mossy_bark_chameleon/mossy_bark_chameleon.png"
    );

    public MossyBarkChameleonRenderer(EntityRendererProvider.Context context) {
        super(context, new MossyBarkChameleonModel(context.bakeLayer(MossyBarkChameleonModel.LAYER_LOCATION)), 0.44F);
    }

    @Override
    public MossyBarkChameleonRenderState createRenderState() {
        return new MossyBarkChameleonRenderState();
    }

    @Override
    public void extractRenderState(MossyBarkChameleonEntity entity, MossyBarkChameleonRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.cloakAlpha = entity.getSmoothedCloakAlpha(partialTick);
        state.tintR = entity.getSmoothedTintR(partialTick);
        state.tintG = entity.getSmoothedTintG(partialTick);
        state.tintB = entity.getSmoothedTintB(partialTick);
        state.substrateMode = entity.getSubstrateMode();

        state.leftEyeYaw = entity.getLeftEyeYaw(partialTick);
        state.leftEyePitch = entity.getLeftEyePitch(partialTick);
        state.rightEyeYaw = entity.getRightEyeYaw(partialTick);
        state.rightEyePitch = entity.getRightEyePitch(partialTick);

        state.tongueExtendProgress = entity.getTongueExtendProgress(partialTick);
    }

    @Override
    public ResourceLocation getTextureLocation(MossyBarkChameleonRenderState state) {
        return TEXTURE;
    }

    @Override
    protected @Nullable RenderType getRenderType(MossyBarkChameleonRenderState state, boolean bodyVisible, boolean translucent, boolean glowing) {
        if (!bodyVisible && !translucent) {
            return glowing ? RenderType.outline(getTextureLocation(state)) : null;
        }
        return RenderType.entityTranslucent(getTextureLocation(state));
    }

    @Override
    protected int getModelTint(MossyBarkChameleonRenderState state) {
        float alpha = Mth.clamp(state.cloakAlpha, MossyBarkChameleonEntity.STARTLE_CLOAK_ALPHA, 1.0F);
        float r = Mth.clamp(state.tintR, 0.25F, 1.0F);
        float g = Mth.clamp(state.tintG, 0.25F, 1.0F);
        float b = Mth.clamp(state.tintB, 0.25F, 1.0F);
        return ARGB.colorFromFloat(alpha, r, g, b);
    }

    @Override
    protected float getShadowRadius(MossyBarkChameleonRenderState state) {
        float base = super.getShadowRadius(state);
        if (state.cloakAlpha < 0.995F) {
            return base * Mth.lerp(Mth.clamp(state.cloakAlpha, 0.0F, 1.0F), 0.16F, 1.0F);
        }
        return base;
    }
}
