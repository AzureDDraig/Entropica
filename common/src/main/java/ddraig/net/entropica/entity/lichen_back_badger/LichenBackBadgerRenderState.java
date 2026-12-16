package ddraig.net.entropica.entity.lichen_back_badger;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

/**
 * Render state for M3 — Lichen-Back Badger ({@code entropica:lichen_back_badger}, Canonical Fauna 28).
 */
public class LichenBackBadgerRenderState extends LivingEntityRenderState {
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState digInAnimationState = new AnimationState();
    public final AnimationState digHoldAnimationState = new AnimationState();
    public final AnimationState digOutAnimationState = new AnimationState();
}
