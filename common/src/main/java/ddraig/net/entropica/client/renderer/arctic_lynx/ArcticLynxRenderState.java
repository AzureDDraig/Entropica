package ddraig.net.entropica.client.renderer.arctic_lynx;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

public class ArcticLynxRenderState extends LivingEntityRenderState {
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState sprintAnimationState = new AnimationState();
    public final AnimationState groomShakeAnimationState = new AnimationState();
    public final AnimationState pounceSwipeAnimationState = new AnimationState();
    public final AnimationState alertHissAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();

    public boolean sprintingBound = false;
}
