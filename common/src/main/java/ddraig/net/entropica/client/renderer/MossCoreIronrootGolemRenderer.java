package ddraig.net.entropica.client.renderer;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.client.model.MossCoreIronrootGolemModel;
import ddraig.net.entropica.entity.moss_core_ironroot_golem.MossCoreIronrootGolemEntity;
import ddraig.net.entropica.entity.moss_core_ironroot_golem.MossCoreIronrootGolemRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer for M2 — Moss-Core Ironroot Golem ({@code entropica:moss_core_ironroot_golem}, Canonical Fauna 24),
 * featuring the Crimson-Sap Recolored Back coat in {@code 4.49 Crimson Orchard} / Blood biomes and
 * the Emerald Moss-Core coat elsewhere.
 */
public class MossCoreIronrootGolemRenderer extends MobRenderer<
        MossCoreIronrootGolemEntity,
        MossCoreIronrootGolemRenderState,
        MossCoreIronrootGolemModel
> {

    public static final ResourceLocation TEXTURE_CRIMSON = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/moss_core_ironroot_golem/moss_core_ironroot_golem_crimson.png"
    );
    public static final ResourceLocation TEXTURE_EMERALD = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/moss_core_ironroot_golem/moss_core_ironroot_golem.png"
    );

    public MossCoreIronrootGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new MossCoreIronrootGolemModel(context.bakeLayer(MossCoreIronrootGolemModel.LAYER_LOCATION)), 0.85F);
    }

    @Override
    public MossCoreIronrootGolemRenderState createRenderState() {
        return new MossCoreIronrootGolemRenderState();
    }

    @Override
    public void extractRenderState(MossCoreIronrootGolemEntity entity, MossCoreIronrootGolemRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.coatVariant = entity.getCoatVariant();
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.corePulseAnimationState.copyFrom(entity.corePulseAnimationState);
        state.stompSlamAnimationState.copyFrom(entity.stompSlamAnimationState);
    }

    @Override
    public ResourceLocation getTextureLocation(MossCoreIronrootGolemRenderState state) {
        return state.coatVariant == MossCoreIronrootGolemEntity.COAT_EMERALD_MOSS
                ? TEXTURE_EMERALD
                : TEXTURE_CRIMSON;
    }
}
