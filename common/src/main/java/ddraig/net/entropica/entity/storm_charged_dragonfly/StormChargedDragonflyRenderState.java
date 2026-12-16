package ddraig.net.entropica.entity.storm_charged_dragonfly;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

/**
 * Render state for M1 {@code entropica:storm_charged_dragonfly} (Fauna 12).
 */
public class StormChargedDragonflyRenderState extends LivingEntityRenderState {
    public boolean isSupercharged;
    public boolean isFlying;
    public float lateralBankRoll;
    public final AnimationState hoverAnimationState = new AnimationState();
    public final AnimationState dartAnimationState = new AnimationState();
    public final AnimationState stingAttackAnimationState = new AnimationState();
    public final AnimationState superchargeAnimationState = new AnimationState();
}
