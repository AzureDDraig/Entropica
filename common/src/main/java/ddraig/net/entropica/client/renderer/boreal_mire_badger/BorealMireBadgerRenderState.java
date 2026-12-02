package ddraig.net.entropica.client.renderer.boreal_mire_badger;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

public class BorealMireBadgerRenderState extends LivingEntityRenderState {
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState peatDigForageAnimationState = new AnimationState();
    public final AnimationState clawSwipeSnortAnimationState = new AnimationState();
    public final AnimationState sporeCoatShakeAnimationState = new AnimationState();
    public final AnimationState hurtAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();

    public boolean isAngry = false;

    // Real-time terrain foot-probing IK state (vertical paw height deltas in blocks relative to entity Y)
    public boolean ikActive = false;
    public float ikBlend = 0.0F;
    public float ikFootFL = 0.0F;
    public float ikFootFR = 0.0F;
    public float ikFootBL = 0.0F;
    public float ikFootBR = 0.0F;
}
