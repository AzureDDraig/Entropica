package ddraig.net.entropica.entity.silica_scarab;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

/**
 * Render state for M2 — Silica Scarab ({@code entropica:silica_scarab}, Canonical Fauna 38).
 */
public class SilicaScarabRenderState extends LivingEntityRenderState {
    public int coatVariant = 0;
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState baskAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
}
