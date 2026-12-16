package ddraig.net.entropica.client.renderer;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.client.model.AuroraWingedZephyrModel;
import ddraig.net.entropica.entity.aurora_winged_zephyr.AuroraWingedZephyrEntity;
import ddraig.net.entropica.entity.aurora_winged_zephyr.AuroraWingedZephyrRenderState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer for M2 {@code entropica:aurora_winged_zephyr} (Fauna 11):
 * <ul>
 *   <li>Renders the refined multi-panel rectangular wing-plates, fluffy cloud-slate body blocks,
 *       and comb-feather antenna planes via {@link RenderType#entityCutoutNoCull}.</li>
 *   <li>Adds selective emissive {@link EyesLayer} ({@code aurora_winged_zephyr_glow.png}) lighting up
 *       the emerald, sky-cyan, and violet-magenta aurora ribbons across all four wing panels.</li>
 * </ul>
 */
public class AuroraWingedZephyrRenderer extends MobRenderer<AuroraWingedZephyrEntity, AuroraWingedZephyrRenderState, AuroraWingedZephyrModel> {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/aurora_winged_zephyr/aurora_winged_zephyr.png"
    );
    public static final ResourceLocation GLOW_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/aurora_winged_zephyr/aurora_winged_zephyr_glow.png"
    );

    public AuroraWingedZephyrRenderer(EntityRendererProvider.Context context) {
        super(context, new AuroraWingedZephyrModel(context.bakeLayer(AuroraWingedZephyrModel.LAYER_LOCATION)), 0.44F);
        this.addLayer(new AuroraZephyrGlowLayer(this));
    }

    @Override
    public AuroraWingedZephyrRenderState createRenderState() {
        return new AuroraWingedZephyrRenderState();
    }

    @Override
    public void extractRenderState(AuroraWingedZephyrEntity entity, AuroraWingedZephyrRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.isGlidingThermal = entity.isGlidingThermal();
        state.isPerched = entity.isPerched();
        state.isShearedCooldown = entity.isShearedCooldown();
        state.bankRoll = entity.getBankRoll(partialTick);
        state.soarAnimationState.copyFrom(entity.soarAnimationState);
        state.glideAnimationState.copyFrom(entity.glideAnimationState);
        state.perchAnimationState.copyFrom(entity.perchAnimationState);
        state.wingGustAttackAnimationState.copyFrom(entity.wingGustAttackAnimationState);
        state.shearFlutterAnimationState.copyFrom(entity.shearFlutterAnimationState);
    }

    @Override
    protected int getBlockLightLevel(AuroraWingedZephyrEntity entity, BlockPos pos) {
        int minLight = entity.isGlidingThermal() ? 12 : 10;
        return Math.max(minLight, super.getBlockLightLevel(entity, pos));
    }

    @Override
    public ResourceLocation getTextureLocation(AuroraWingedZephyrRenderState state) {
        return TEXTURE;
    }

    static final class AuroraZephyrGlowLayer extends EyesLayer<AuroraWingedZephyrRenderState, AuroraWingedZephyrModel> {
        private static final RenderType GLOW_TYPE = RenderType.eyes(GLOW_TEXTURE);

        AuroraZephyrGlowLayer(RenderLayerParent<AuroraWingedZephyrRenderState, AuroraWingedZephyrModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return GLOW_TYPE;
        }
    }
}
