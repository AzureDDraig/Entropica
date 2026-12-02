package ddraig.net.entropica.client.renderer.cloud_plume_jackalope;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

public class CloudPlumeJackalopeRenderState extends LivingEntityRenderState {
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState sprintBoundAnimationState = new AnimationState();
    public final AnimationState cloudLeapAnimationState = new AnimationState();
    public final AnimationState alertSniffAnimationState = new AnimationState();
    public final AnimationState shedPinionAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();

    public boolean sprintBounding = false;
}
