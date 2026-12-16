package ddraig.net.entropica.client.renderer.blighted_groundskeeper;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class BlightedGroundskeeperRenderState extends LivingEntityRenderState {
    public boolean isPruning = false;
    public boolean isAngry = false;
    public float attackTicks = 0.0F;
}
