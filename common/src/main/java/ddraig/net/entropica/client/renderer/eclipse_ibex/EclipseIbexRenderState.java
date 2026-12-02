package ddraig.net.entropica.client.renderer.eclipse_ibex;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

public class EclipseIbexRenderState extends LivingEntityRenderState {
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState cliffLeapAnimationState = new AnimationState();
    public final AnimationState hornButtRamAnimationState = new AnimationState();
    public final AnimationState coronaWardBleatAnimationState = new AnimationState();
    public final AnimationState hurtAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();
}
