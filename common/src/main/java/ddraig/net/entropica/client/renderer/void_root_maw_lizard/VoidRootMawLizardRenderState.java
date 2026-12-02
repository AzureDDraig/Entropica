package ddraig.net.entropica.client.renderer.void_root_maw_lizard;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

public class VoidRootMawLizardRenderState extends LivingEntityRenderState {
    public boolean isClimbingWall;
    public float climbMoveSpeed;
    public float climbVerticalDir;

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState climbIdleAnimationState = new AnimationState();
    public final AnimationState climbAnimationState = new AnimationState();
    public final AnimationState climbDownAnimationState = new AnimationState();
    public final AnimationState climbLedgeAnimationState = new AnimationState();

    public final AnimationState riftJawSnapAnimationState = new AnimationState();
    public final AnimationState petalFlareAnimationState = new AnimationState();
    public final AnimationState blinkOutAnimationState = new AnimationState();
    public final AnimationState blinkInAnimationState = new AnimationState();
}
