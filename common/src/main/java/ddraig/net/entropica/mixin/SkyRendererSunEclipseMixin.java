package ddraig.net.entropica.mixin;

import ddraig.net.entropica.client.worldgen.BiomeAtmosphereClientManager;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Non-destructive, shaderpack-safe clear-sky sun-hiding and horizon-glare attenuation Mixin
 * for {@link SkyRenderer}.
 *
 * <p>Uses {@code require = 0} and argument-only {@link ModifyVariable} hooks without cancelling
 * any {@code SkyRenderer} render pass so Sodium, Embeddium, Rubidium, Iris, Oculus, and custom
 * sky-shader packs never crash or lose their celestial uniform/pass callbacks.</p>
 */
@Mixin(SkyRenderer.class)
public abstract class SkyRendererSunEclipseMixin {

    @ModifyVariable(
            method = "renderSun(FLcom/mojang/blaze3d/vertex/PoseStack;)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0,
            require = 0
    )
    private float entropica$attenuateSunQuadAlpha(float originalAlpha) {
        if (originalAlpha <= 0.0F) {
            return originalAlpha;
        }
        float partialTick = BiomeAtmosphereClientManager.resolvePartialTick();
        float hideAlpha = BiomeAtmosphereClientManager.getEffectiveSunHideAlpha(partialTick);
        if (hideAlpha <= 0.001F) {
            return originalAlpha;
        }
        return Math.max(0.0F, originalAlpha * (1.0F - Mth.clamp(hideAlpha, 0.0F, 1.0F)));
    }

    @ModifyVariable(
            method = "renderSunriseAndSunset(Lcom/mojang/blaze3d/vertex/PoseStack;FI)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0,
            require = 0
    )
    private int entropica$attenuateSunriseSunsetGlare(int originalColorArgb) {
        int baseAlpha = ARGB.alpha(originalColorArgb);
        if (baseAlpha <= 0) {
            return originalColorArgb;
        }
        float partialTick = BiomeAtmosphereClientManager.resolvePartialTick();
        float suppress = BiomeAtmosphereClientManager.getEffectiveSunriseGlareSuppression(partialTick);
        if (suppress <= 0.001F) {
            return originalColorArgb;
        }
        int scaledAlpha = Mth.clamp(Math.round(baseAlpha * (1.0F - Mth.clamp(suppress, 0.0F, 1.0F))), 0, 255);
        return ARGB.color(
                scaledAlpha,
                ARGB.red(originalColorArgb),
                ARGB.green(originalColorArgb),
                ARGB.blue(originalColorArgb)
        );
    }
}
