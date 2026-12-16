package ddraig.net.entropica.entity.mossy_log_owl;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

/**
 * Render state for M1 Mossy-Log Owl ({@code entropica:mossy_log_owl}, Canonical Fauna 26).
 */
public class MossyLogOwlRenderState extends LivingEntityRenderState {
    public int variant = 0;
    public boolean isFlying = false;
    public boolean readyForShearing = true;

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState flyAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState ruffleAnimationState = new AnimationState();
    public final AnimationState takeoffAnimationState = new AnimationState();
    public final AnimationState landingAnimationState = new AnimationState();
}
