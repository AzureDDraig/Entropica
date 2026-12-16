package ddraig.net.entropica.client.renderer;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.client.model.PeatCompostBeastModel;
import ddraig.net.entropica.entity.peat_compost_beast.PeatCompostBeastEntity;
import ddraig.net.entropica.entity.peat_compost_beast.PeatCompostBeastRenderState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer for M2 Peat Compost-Beast ({@code entropica:peat_compost_beast}, Canonical Fauna 36).
 * Renders {@link PeatCompostBeastModel} with {@code peat_compost_beast.png} and a subtle golden
 * shelf-mushroom emissive layer ({@code peat_compost_beast_glow.png}).
 */
public class PeatCompostBeastRenderer extends MobRenderer<PeatCompostBeastEntity, PeatCompostBeastRenderState, PeatCompostBeastModel> {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/peat_compost_beast/peat_compost_beast.png"
    );
    public static final ResourceLocation GLOW_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/peat_compost_beast/peat_compost_beast_glow.png"
    );

    public PeatCompostBeastRenderer(EntityRendererProvider.Context context) {
        super(context, new PeatCompostBeastModel(context.bakeLayer(PeatCompostBeastModel.LAYER_LOCATION)), 0.75F);
        this.addLayer(new GoldenShelfMushroomGlowLayer(this));
    }

    @Override
    public PeatCompostBeastRenderState createRenderState() {
        return new PeatCompostBeastRenderState();
    }

    @Override
    public void extractRenderState(PeatCompostBeastEntity entity, PeatCompostBeastRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.fertilizeAnimationState.copyFrom(entity.fertilizeAnimationState);
        state.tauntAnimationState.copyFrom(entity.tauntAnimationState);
        state.beatChestAnimationState.copyFrom(entity.beatChestAnimationState);
    }

    @Override
    public ResourceLocation getTextureLocation(PeatCompostBeastRenderState state) {
        return TEXTURE;
    }

    static final class GoldenShelfMushroomGlowLayer extends EyesLayer<PeatCompostBeastRenderState, PeatCompostBeastModel> {
        private static final RenderType GLOW_TYPE = RenderType.eyes(GLOW_TEXTURE);

        GoldenShelfMushroomGlowLayer(RenderLayerParent<PeatCompostBeastRenderState, PeatCompostBeastModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return GLOW_TYPE;
        }
    }
}
