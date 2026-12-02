package ddraig.net.entropica.client.renderer.vapor_mist_wolf;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

public class VaporMistWolfRenderState extends LivingEntityRenderState {
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState mistBoundAnimationState = new AnimationState();
    public final AnimationState vaporPuffBarkAnimationState = new AnimationState();
    public final AnimationState chimneyVentShakeAnimationState = new AnimationState();
    public final AnimationState hurtAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();

    public boolean isAngry = false;
    public boolean isMistCamouflaged = false;
    public float mistCamoAlpha = 1.0F;

    public boolean isSitting = false;
    public boolean isSleeping = false;
    public boolean isTame = false;
    public boolean isDetecting = false;
    public int socialPose = 0;
    public float socialPoseProgress = 0.0F;

    // Real-time terrain foot-probing IK state (vertical paw height deltas in blocks relative to entity Y)
    public boolean ikActive = false;
    public float ikBlend = 0.0F;
    public float ikFootFL = 0.0F;
    public float ikFootFR = 0.0F;
    public float ikFootBL = 0.0F;
    public float ikFootBR = 0.0F;
}
