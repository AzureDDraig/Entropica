package ddraig.net.entropica.entity.nighthaunt_feline;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

/**
 * Render state for M1 — Nighthaunt Feline ({@code entropica:nighthaunt_feline}, Canonical Fauna 35).
 */
public class NighthauntFelineRenderState extends LivingEntityRenderState {
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState blinkInAnimationState = new AnimationState();
}
