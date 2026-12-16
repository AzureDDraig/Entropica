package ddraig.net.entropica.client.renderer;

import ddraig.net.entropica.Entropica;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer for {@code entropica:red_void_shade} — reuses the 80-cube {@code VoidRiftShadeModel}
 * and animation state machine with the charred blood-obsidian &amp; glowing ruby
 * {@code textures/entity/void_rift_shade/red_void_shade.png} skin.
 */
public class RedVoidShadeRenderer extends VoidRiftShadeRenderer {

    private static final ResourceLocation RED_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "textures/entity/void_rift_shade/red_void_shade.png"
    );

    public RedVoidShadeRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(VoidRiftShadeRenderState state) {
        return RED_TEXTURE;
    }
}
