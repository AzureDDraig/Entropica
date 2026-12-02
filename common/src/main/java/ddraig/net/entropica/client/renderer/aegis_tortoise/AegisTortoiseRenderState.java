package ddraig.net.entropica.client.renderer.aegis_tortoise;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

public class AegisTortoiseRenderState extends LivingEntityRenderState {
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState climbMarchAnimationState = new AnimationState();
    public final AnimationState shellRetractAnimationState = new AnimationState();
    public final AnimationState seismicStompAnimationState = new AnimationState();
    public final AnimationState hurtAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();

    public boolean climbingScree = false;
    public boolean shellRetracted = false;
}
