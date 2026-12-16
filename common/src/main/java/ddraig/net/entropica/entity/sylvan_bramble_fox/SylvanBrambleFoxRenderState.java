package ddraig.net.entropica.entity.sylvan_bramble_fox;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

/**
 * Render state for M1 — Sylvan Bramble-Fox ({@code entropica:sylvan_bramble_fox}, Canonical Fauna 29).
 */
public class SylvanBrambleFoxRenderState extends LivingEntityRenderState {
    public int coatVariant = 0;
    public boolean isRunning = false;
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState runAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState dodgeAnimationState = new AnimationState();
}
