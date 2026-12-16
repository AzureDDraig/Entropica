package ddraig.net.entropica.entity.peat_compost_beast;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

/**
 * Render state for M2 Peat Compost-Beast ({@code entropica:peat_compost_beast}, Canonical Fauna 36).
 */
public class PeatCompostBeastRenderState extends LivingEntityRenderState {
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState fertilizeAnimationState = new AnimationState();
    public final AnimationState tauntAnimationState = new AnimationState();
    public final AnimationState beatChestAnimationState = new AnimationState();
}
