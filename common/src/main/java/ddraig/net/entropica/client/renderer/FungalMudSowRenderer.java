package ddraig.net.entropica.client.renderer;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.client.model.FungalMudSowModel;
import ddraig.net.entropica.entity.fungal_mud_sow.FungalMudSowEntity;
import ddraig.net.entropica.entity.fungal_mud_sow.FungalMudSowRenderState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer for M1 Fungal Mud-Sow ({@code entropica:fungal_mud_sow}, Canonical Fauna 16).
 * Uses {@code textures/entity/fungal_mud_sow/fungal_mud_sow.png} plus a subtle {@link EyesLayer}
 * ({@code textures/entity/fungal_mud_sow/fungal_mud_sow_glow.png}) for faint bioluminescent
 * spore-flecks under the dorsal mushroom caps.
 */
public class FungalMudSowRenderer extends MobRenderer<FungalMudSowEntity, FungalMudSowRenderState, FungalMudSowModel> {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/fungal_mud_sow/fungal_mud_sow.png"
    );
    public static final ResourceLocation GLOW_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/fungal_mud_sow/fungal_mud_sow_glow.png"
    );

    public FungalMudSowRenderer(EntityRendererProvider.Context context) {
        super(context, new FungalMudSowModel(context.bakeLayer(FungalMudSowModel.LAYER_LOCATION)), 0.60F);
        this.addLayer(new DorsalSporeFleckGlowLayer(this));
    }

    @Override
    public FungalMudSowRenderState createRenderState() {
        return new FungalMudSowRenderState();
    }

    @Override
    public void extractRenderState(FungalMudSowEntity entity, FungalMudSowRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.hasMushrooms = entity.hasMushrooms();
        state.wallowProgress = entity.getWallowProgress(partialTick);
        state.headbuttAnim = entity.getHeadbuttAnim(partialTick);
    }

    @Override
    public ResourceLocation getTextureLocation(FungalMudSowRenderState state) {
        return TEXTURE;
    }

    static final class DorsalSporeFleckGlowLayer extends EyesLayer<FungalMudSowRenderState, FungalMudSowModel> {
        private static final RenderType GLOW_TYPE = RenderType.eyes(GLOW_TEXTURE);

        DorsalSporeFleckGlowLayer(RenderLayerParent<FungalMudSowRenderState, FungalMudSowModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return GLOW_TYPE;
        }
    }
}
