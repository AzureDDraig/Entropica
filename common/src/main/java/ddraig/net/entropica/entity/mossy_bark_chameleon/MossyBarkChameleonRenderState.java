package ddraig.net.entropica.entity.mossy_bark_chameleon;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/**
 * Render state for M2 Mossy Bark-Chameleon ({@code entropica:mossy_bark_chameleon}, Canonical Fauna 10).
 * Carries translucent Mirage cloak alpha ({@code 0.15F..1.00F}), adaptive substrate RGB tint,
 * independent left/right {@code 43 deg} turret-eye angles, and spiral tongue uncoil progress.
 */
public class MossyBarkChameleonRenderState extends LivingEntityRenderState {
    public float cloakAlpha = 1.0F;
    public float tintR = 1.0F;
    public float tintG = 1.0F;
    public float tintB = 1.0F;
    public int substrateMode = 0;

    public float leftEyeYaw = 0.0F;
    public float leftEyePitch = 0.0F;
    public float rightEyeYaw = 0.0F;
    public float rightEyePitch = 0.0F;

    public float tongueExtendProgress = 0.0F;
}
