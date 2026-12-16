package ddraig.net.entropica.client.renderer;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.client.model.MossyLogOwlModel;
import ddraig.net.entropica.entity.mossy_log_owl.MossyLogOwlEntity;
import ddraig.net.entropica.entity.mossy_log_owl.MossyLogOwlRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer for M1 Mossy-Log Owl ({@code entropica:mossy_log_owl}, Canonical Fauna 26).
 * Supports both {@code Birch-Bark & Moss} ({@code variant = 0}, default in {@code shimmering_glade})
 * and {@code Oak-Bark & Moss} ({@code variant = 1}, woodland coat) 64x64 textures.
 */
public class MossyLogOwlRenderer extends MobRenderer<MossyLogOwlEntity, MossyLogOwlRenderState, MossyLogOwlModel> {

    public static final ResourceLocation TEXTURE_BIRCH = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/mossy_log_owl/mossy_log_owl_birch.png"
    );
    public static final ResourceLocation TEXTURE_OAK = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/mossy_log_owl/mossy_log_owl.png"
    );
    public static final ResourceLocation TEXTURE_ASTRAL = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/mossy_log_owl/mossy_log_owl_astral.png"
    );

    public MossyLogOwlRenderer(EntityRendererProvider.Context context) {
        super(context, new MossyLogOwlModel(context.bakeLayer(MossyLogOwlModel.LAYER_LOCATION)), 0.42F);
    }

    @Override
    public MossyLogOwlRenderState createRenderState() {
        return new MossyLogOwlRenderState();
    }

    @Override
    public void extractRenderState(MossyLogOwlEntity entity, MossyLogOwlRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.variant = entity.getVariant();
        state.isFlying = entity.isFlying();
        state.readyForShearing = entity.readyForShearing();
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.flyAnimationState.copyFrom(entity.flyAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.ruffleAnimationState.copyFrom(entity.ruffleAnimationState);
        state.takeoffAnimationState.copyFrom(entity.takeoffAnimationState);
        state.landingAnimationState.copyFrom(entity.landingAnimationState);
    }

    @Override
    public ResourceLocation getTextureLocation(MossyLogOwlRenderState state) {
        if (state.variant == MossyLogOwlEntity.VARIANT_ASTRAL) {
            return TEXTURE_ASTRAL;
        }
        return state.variant == MossyLogOwlEntity.VARIANT_OAK ? TEXTURE_OAK : TEXTURE_BIRCH;
    }
}
