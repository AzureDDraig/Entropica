package ddraig.net.entropica.entity.sylvan_bark_boar;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

/**
 * Render state for M3 Sylvan Bark-Boar ({@code entropica:sylvan_bark_boar}, Canonical Fauna 27).
 */
public class SylvanBarkBoarRenderState extends LivingEntityRenderState {
    public boolean hasSaplings = true;
    public boolean isCharging = false;

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState chargeAnimationState = new AnimationState();
    public final AnimationState grazeAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
}
