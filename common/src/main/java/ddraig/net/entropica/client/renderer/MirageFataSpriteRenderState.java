package ddraig.net.entropica.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

public class MirageFataSpriteRenderState extends LivingEntityRenderState {
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState mirageIllusionAnimationState = new AnimationState();
    public final AnimationState hurtAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();

    public boolean isIllusionActive;
    public boolean isSolarFocusing;

    // Optional Guardian-style solar lock-on beam fields used by HelioPrismSentinelRenderer
    public boolean hasActiveBeam;
    public float beamChargeProgress;
    public float beamDeltaX;
    public float beamDeltaY;
    public float beamDeltaZ;
}
