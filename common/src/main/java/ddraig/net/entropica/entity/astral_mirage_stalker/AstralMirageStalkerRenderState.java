package ddraig.net.entropica.entity.astral_mirage_stalker;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

/**
 * Render state for M1 — Astral Mirage Stalker ({@code entropica:astral_mirage_stalker}, Canonical Fauna 6).
 */
public class AstralMirageStalkerRenderState extends LivingEntityRenderState {

    public int coatVariant = AstralMirageStalkerEntity.COAT_INDIGO;
    public float mirageAlpha = 1.0F;
    public boolean revealed = false;

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState pounceAnimationState = new AnimationState();
    public final AnimationState tailSpinAnimationState = new AnimationState();
}
