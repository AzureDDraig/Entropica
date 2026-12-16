package ddraig.net.entropica.entity.aurora_winged_zephyr;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

/**
 * Render state for M2 {@code entropica:aurora_winged_zephyr} (Fauna 11).
 */
public class AuroraWingedZephyrRenderState extends LivingEntityRenderState {
    public boolean isGlidingThermal;
    public boolean isPerched;
    public boolean isShearedCooldown;
    public float bankRoll;
    public final AnimationState soarAnimationState = new AnimationState();
    public final AnimationState glideAnimationState = new AnimationState();
    public final AnimationState perchAnimationState = new AnimationState();
    public final AnimationState wingGustAttackAnimationState = new AnimationState();
    public final AnimationState shearFlutterAnimationState = new AnimationState();
}
