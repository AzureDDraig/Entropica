package ddraig.net.entropica.client.renderer;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.client.model.SilicaScarabModel;
import ddraig.net.entropica.entity.silica_scarab.SilicaScarabEntity;
import ddraig.net.entropica.entity.silica_scarab.SilicaScarabRenderState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Translucent-quartz wing-case renderer for M2 — Silica Scarab
 * ({@code entropica:silica_scarab}, Canonical Fauna 38).
 */
public class SilicaScarabRenderer extends MobRenderer<
        SilicaScarabEntity,
        SilicaScarabRenderState,
        SilicaScarabModel
> {

    public static final ResourceLocation TEXTURE_DUNE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/silica_scarab/silica_scarab.png"
    );
    public static final ResourceLocation TEXTURE_SLATE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/silica_scarab/silica_scarab_slate.png"
    );

    public SilicaScarabRenderer(EntityRendererProvider.Context context) {
        super(context, new SilicaScarabModel(context.bakeLayer(SilicaScarabModel.LAYER_LOCATION)), 0.42F);
    }

    @Override
    public SilicaScarabRenderState createRenderState() {
        return new SilicaScarabRenderState();
    }

    @Override
    public void extractRenderState(SilicaScarabEntity entity, SilicaScarabRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.coatVariant = entity.getCoatVariant();
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.baskAnimationState.copyFrom(entity.baskAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
    }

    @Override
    public ResourceLocation getTextureLocation(SilicaScarabRenderState state) {
        return state.coatVariant == SilicaScarabEntity.COAT_SOLAR_SLATE ? TEXTURE_SLATE : TEXTURE_DUNE;
    }

    @Override
    protected @Nullable RenderType getRenderType(SilicaScarabRenderState state, boolean bodyVisible, boolean translucent, boolean glowing) {
        if (!bodyVisible && !translucent) {
            return glowing ? RenderType.outline(getTextureLocation(state)) : null;
        }
        return RenderType.entityTranslucent(getTextureLocation(state));
    }
}
