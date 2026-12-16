package ddraig.net.entropica.entity.moss_core_ironroot_golem;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

/**
 * Render state for M2 — Moss-Core Ironroot Golem ({@code entropica:moss_core_ironroot_golem}, Canonical Fauna 24).
 */
public class MossCoreIronrootGolemRenderState extends LivingEntityRenderState {
    public int coatVariant = MossCoreIronrootGolemEntity.COAT_CRIMSON_SAP;
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState corePulseAnimationState = new AnimationState();
    public final AnimationState stompSlamAnimationState = new AnimationState();
}
