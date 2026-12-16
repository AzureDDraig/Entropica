package ddraig.net.entropica.client.renderer;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.client.model.SylvanBrambleFoxModel;
import ddraig.net.entropica.entity.sylvan_bramble_fox.SylvanBrambleFoxEntity;
import ddraig.net.entropica.entity.sylvan_bramble_fox.SylvanBrambleFoxRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer for M1 — Sylvan Bramble-Fox ({@code entropica:sylvan_bramble_fox}, Canonical Fauna 29).
 */
public class SylvanBrambleFoxRenderer extends MobRenderer<
        SylvanBrambleFoxEntity,
        SylvanBrambleFoxRenderState,
        SylvanBrambleFoxModel
> {

    public static final ResourceLocation TEXTURE_LEAFY = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/sylvan_bramble_fox/sylvan_bramble_fox_leafy.png"
    );
    public static final ResourceLocation TEXTURE_BIRCH = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/sylvan_bramble_fox/sylvan_bramble_fox.png"
    );

    public SylvanBrambleFoxRenderer(EntityRendererProvider.Context context) {
        super(context, new SylvanBrambleFoxModel(context.bakeLayer(SylvanBrambleFoxModel.LAYER_LOCATION)), 0.45F);
    }

    @Override
    public SylvanBrambleFoxRenderState createRenderState() {
        return new SylvanBrambleFoxRenderState();
    }

    @Override
    public void extractRenderState(SylvanBrambleFoxEntity entity, SylvanBrambleFoxRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.coatVariant = entity.getCoatVariant();
        state.isRunning = entity.isRunning();
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.runAnimationState.copyFrom(entity.runAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.dodgeAnimationState.copyFrom(entity.dodgeAnimationState);
    }

    @Override
    public ResourceLocation getTextureLocation(SylvanBrambleFoxRenderState state) {
        return state.coatVariant == SylvanBrambleFoxEntity.COAT_BIRCH ? TEXTURE_BIRCH : TEXTURE_LEAFY;
    }
}
