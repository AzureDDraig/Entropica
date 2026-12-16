package ddraig.net.entropica.client.renderer.blighted_groundskeeper;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.blighted_groundskeeper.BlightedGroundskeeperEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class BlightedGroundskeeperRenderer extends MobRenderer<
        BlightedGroundskeeperEntity,
        BlightedGroundskeeperRenderState,
        BlightedGroundskeeperModel
> {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/blighted_groundskeeper/blighted_groundskeeper.png"
    );
    public static final ResourceLocation GLOW_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/blighted_groundskeeper/blighted_groundskeeper_glow.png"
    );

    public BlightedGroundskeeperRenderer(EntityRendererProvider.Context context) {
        super(context, new BlightedGroundskeeperModel(context.bakeLayer(BlightedGroundskeeperModel.LAYER_LOCATION)), 0.52F);
        this.addLayer(new BlightedGroundskeeperGlowLayer(this));
    }

    @Override
    public BlightedGroundskeeperRenderState createRenderState() {
        return new BlightedGroundskeeperRenderState();
    }

    @Override
    public void extractRenderState(BlightedGroundskeeperEntity entity, BlightedGroundskeeperRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.isPruning = entity.isPruning();
        state.isAngry = entity.isAngry();
        int atk = entity.getAttackTicks();
        state.attackTicks = atk > 0 ? Math.max(0.0F, atk - partialTick) : 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(BlightedGroundskeeperRenderState state) {
        return TEXTURE;
    }

    static class BlightedGroundskeeperGlowLayer extends EyesLayer<BlightedGroundskeeperRenderState, BlightedGroundskeeperModel> {
        private static final RenderType GLOW_TYPE = RenderType.eyes(GLOW_TEXTURE);

        BlightedGroundskeeperGlowLayer(RenderLayerParent<BlightedGroundskeeperRenderState, BlightedGroundskeeperModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return GLOW_TYPE;
        }
    }
}
