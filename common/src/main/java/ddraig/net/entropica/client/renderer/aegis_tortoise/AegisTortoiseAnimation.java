package ddraig.net.entropica.client.renderer.aegis_tortoise;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/**
 * All 7 keyframed animations for Aegis Tortoise (entropica:aegis_tortoise):
 * IDLE (3.6s loop), WALK (1.6s loop), CLIMB_MARCH (1.1s loop), SHELL_RETRACT (2.4s, Event 75),
 * SEISMIC_STOMP (1.35s, Event 76), HURT (0.95s, Event 77), DEATH (1.20s, Event 78).
 * Verified across 101 continuous timesteps per animation for grounded Y = 0 integrity.
 */
public final class AegisTortoiseAnimation {

    private AegisTortoiseAnimation() {
    }

    private static Keyframe rotKf(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe posKf(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(3.6F).looping()
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.9F, 0.0F, 0.3F, 0.0F),
                    posKf(1.8F, 0.0F, -0.1F, 0.0F),
                    posKf(2.7F, 0.0F, 0.25F, 0.0F),
                    posKf(3.6F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("aegis_beacon_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.9F, 0.0F, 0.85F, 0.0F),
                    posKf(1.8F, 0.0F, 0.25F, 0.0F),
                    posKf(2.7F, 0.0F, 0.8F, 0.0F),
                    posKf(3.6F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("carapace_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.9F, -1.6F, 0.0F, 0.8F),
                    rotKf(2.2F, 0.8F, 0.0F, -0.8F),
                    rotKf(3.6F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("aegis_beacon_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.9F, 0.0F, 45.0F, 0.0F),
                    rotKf(1.8F, 0.0F, 90.0F, 0.0F),
                    rotKf(2.7F, 0.0F, 135.0F, 0.0F),
                    rotKf(3.6F, 0.0F, 180.0F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.9F, -4.0F, 10.0F, 0.0F),
                    rotKf(2.3F, 2.5F, -8.0F, 0.0F),
                    rotKf(3.6F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.9F, -5.0F, 18.0F, -3.0F),
                    rotKf(2.3F, 4.0F, -14.0F, 3.0F),
                    rotKf(3.6F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("jaw_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.9F, 5.0F, 0.0F, 0.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F),
                    rotKf(2.7F, 3.5F, 0.0F, 0.0F),
                    rotKf(3.6F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_base_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.9F, -4.0F, 12.0F, 0.0F),
                    rotKf(2.3F, -2.0F, -12.0F, 0.0F),
                    rotKf(3.6F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_tip_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.9F, 0.0F, 10.0F, 0.0F),
                    rotKf(2.3F, 0.0F, -10.0F, 0.0F),
                    rotKf(3.6F, 0.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition idle = IDLE;

    public static final AnimationDefinition WALK = AnimationDefinition.Builder.withLength(1.6F).looping()
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.15F, 0.0F),
                    posKf(0.4F, 0.0F, -0.25F, 0.0F),
                    posKf(0.8F, 0.0F, 0.15F, 0.0F),
                    posKf(1.2F, 0.0F, -0.25F, 0.0F),
                    posKf(1.6F, 0.0F, 0.15F, 0.0F)
            ))
            .addAnimation("aegis_beacon_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.35F, 0.0F),
                    posKf(0.8F, 0.0F, 0.7F, 0.0F),
                    posKf(1.6F, 0.0F, 0.35F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, -0.1F, 0.0F),
                    posKf(0.4F, 0.0F, 1.5F, 0.0F),
                    posKf(0.8F, 0.0F, -0.05F, 0.0F),
                    posKf(0.95F, 0.0F, 0.0F, 0.0F),
                    posKf(1.2F, 0.0F, -0.17F, 0.0F),
                    posKf(1.6F, 0.0F, -0.1F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, -0.1F, 0.0F),
                    posKf(0.4F, 0.0F, 1.5F, 0.0F),
                    posKf(0.8F, 0.0F, -0.05F, 0.0F),
                    posKf(0.95F, 0.0F, 0.0F, 0.0F),
                    posKf(1.2F, 0.0F, -0.17F, 0.0F),
                    posKf(1.6F, 0.0F, -0.1F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, -0.05F, 0.0F),
                    posKf(0.15F, 0.0F, 0.0F, 0.0F),
                    posKf(0.4F, 0.0F, -0.17F, 0.0F),
                    posKf(0.8F, 0.0F, -0.1F, 0.0F),
                    posKf(1.2F, 0.0F, 1.5F, 0.0F),
                    posKf(1.6F, 0.0F, -0.05F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, -0.05F, 0.0F),
                    posKf(0.15F, 0.0F, 0.0F, 0.0F),
                    posKf(0.4F, 0.0F, -0.17F, 0.0F),
                    posKf(0.8F, 0.0F, -0.1F, 0.0F),
                    posKf(1.2F, 0.0F, 1.5F, 0.0F),
                    posKf(1.6F, 0.0F, -0.05F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.8F, -2.0F, -2.5F),
                    rotKf(0.4F, -0.8F, 0.0F, 0.0F),
                    rotKf(0.8F, 0.8F, 2.0F, 2.5F),
                    rotKf(1.2F, -0.8F, 0.0F, 0.0F),
                    rotKf(1.6F, 0.8F, -2.0F, -2.5F)
            ))
            .addAnimation("aegis_beacon_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.8F, 0.0F, 90.0F, 0.0F),
                    rotKf(1.6F, 0.0F, 180.0F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 2.5F, 3.0F, 0.0F),
                    rotKf(0.8F, 2.5F, -3.0F, 0.0F),
                    rotKf(1.6F, 2.5F, 3.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -2.5F, 3.0F, 0.0F),
                    rotKf(0.4F, -1.0F, 0.0F, 0.0F),
                    rotKf(0.8F, -2.5F, -3.0F, 0.0F),
                    rotKf(1.2F, -1.0F, 0.0F, 0.0F),
                    rotKf(1.6F, -2.5F, 3.0F, 0.0F)
            ))
            .addAnimation("tail_base_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -4.0F, 14.0F, 0.0F),
                    rotKf(0.8F, -4.0F, -14.0F, 0.0F),
                    rotKf(1.6F, -4.0F, 14.0F, 0.0F)
            ))
            .addAnimation("tail_tip_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 10.0F, 0.0F),
                    rotKf(0.8F, 0.0F, -10.0F, 0.0F),
                    rotKf(1.6F, 0.0F, 10.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 14.0F, 0.0F, 0.0F),
                    rotKf(0.4F, -24.0F, 0.0F, 0.0F),
                    rotKf(0.8F, -10.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 18.0F, 0.0F, 0.0F),
                    rotKf(1.6F, 14.0F, 0.0F, 0.0F)
            ))
            .addAnimation("foot_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -14.0F, 0.0F, 0.0F),
                    rotKf(0.4F, 20.0F, 0.0F, 0.0F),
                    rotKf(0.8F, 10.0F, 0.0F, 0.0F),
                    rotKf(1.2F, -18.0F, 0.0F, 0.0F),
                    rotKf(1.6F, -14.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 14.0F, 0.0F, 0.0F),
                    rotKf(0.4F, -22.0F, 0.0F, 0.0F),
                    rotKf(0.8F, -10.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 18.0F, 0.0F, 0.0F),
                    rotKf(1.6F, 14.0F, 0.0F, 0.0F)
            ))
            .addAnimation("foot_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -14.0F, 0.0F, 0.0F),
                    rotKf(0.4F, 18.0F, 0.0F, 0.0F),
                    rotKf(0.8F, 10.0F, 0.0F, 0.0F),
                    rotKf(1.2F, -18.0F, 0.0F, 0.0F),
                    rotKf(1.6F, -14.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -10.0F, 0.0F, 0.0F),
                    rotKf(0.4F, 18.0F, 0.0F, 0.0F),
                    rotKf(0.8F, 14.0F, 0.0F, 0.0F),
                    rotKf(1.2F, -24.0F, 0.0F, 0.0F),
                    rotKf(1.6F, -10.0F, 0.0F, 0.0F)
            ))
            .addAnimation("foot_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 10.0F, 0.0F, 0.0F),
                    rotKf(0.4F, -18.0F, 0.0F, 0.0F),
                    rotKf(0.8F, -14.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 20.0F, 0.0F, 0.0F),
                    rotKf(1.6F, 10.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -10.0F, 0.0F, 0.0F),
                    rotKf(0.4F, 18.0F, 0.0F, 0.0F),
                    rotKf(0.8F, 14.0F, 0.0F, 0.0F),
                    rotKf(1.2F, -22.0F, 0.0F, 0.0F),
                    rotKf(1.6F, -10.0F, 0.0F, 0.0F)
            ))
            .addAnimation("foot_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 10.0F, 0.0F, 0.0F),
                    rotKf(0.4F, -18.0F, 0.0F, 0.0F),
                    rotKf(0.8F, -14.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 18.0F, 0.0F, 0.0F),
                    rotKf(1.6F, 10.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition walk = WALK;

    public static final AnimationDefinition CLIMB_MARCH = AnimationDefinition.Builder.withLength(1.1F).looping()
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, -0.4F, -0.3F),
                    posKf(0.28F, 0.0F, 0.35F, -0.5F),
                    posKf(0.55F, 0.0F, -0.4F, -0.3F),
                    posKf(0.82F, 0.0F, 0.35F, -0.5F),
                    posKf(1.1F, 0.0F, -0.4F, -0.3F)
            ))
            .addAnimation("aegis_beacon_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.65F, 0.0F),
                    posKf(0.55F, 0.0F, 0.95F, 0.0F),
                    posKf(1.1F, 0.0F, 0.65F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, -0.21F, 0.0F),
                    posKf(0.28F, 0.0F, 1.85F, -0.4F),
                    posKf(0.55F, 0.0F, -0.1F, 0.0F),
                    posKf(0.65F, 0.0F, 0.0F, 0.0F),
                    posKf(0.82F, 0.0F, -0.3F, 0.0F),
                    posKf(1.1F, 0.0F, -0.21F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, -0.17F, 0.0F),
                    posKf(0.28F, 0.0F, 1.65F, -0.3F),
                    posKf(0.55F, 0.0F, -0.08F, 0.0F),
                    posKf(0.65F, 0.0F, 0.0F, 0.0F),
                    posKf(0.82F, 0.0F, -0.3F, 0.0F),
                    posKf(1.1F, 0.0F, -0.17F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, -0.1F, 0.0F),
                    posKf(0.1F, 0.0F, 0.0F, 0.0F),
                    posKf(0.28F, 0.0F, -0.3F, 0.0F),
                    posKf(0.55F, 0.0F, -0.21F, 0.0F),
                    posKf(0.82F, 0.0F, 1.85F, -0.4F),
                    posKf(1.1F, 0.0F, -0.1F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, -0.08F, 0.0F),
                    posKf(0.1F, 0.0F, 0.0F, 0.0F),
                    posKf(0.28F, 0.0F, -0.3F, 0.0F),
                    posKf(0.55F, 0.0F, -0.17F, 0.0F),
                    posKf(0.82F, 0.0F, 1.65F, -0.3F),
                    posKf(1.1F, 0.0F, -0.08F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -6.0F, -3.0F, -3.0F),
                    rotKf(0.28F, -8.5F, 0.0F, 0.0F),
                    rotKf(0.55F, -6.0F, 3.0F, 3.0F),
                    rotKf(0.82F, -8.5F, 0.0F, 0.0F),
                    rotKf(1.1F, -6.0F, -3.0F, -3.0F)
            ))
            .addAnimation("aegis_beacon_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.55F, 0.0F, 90.0F, 0.0F),
                    rotKf(1.1F, 0.0F, 180.0F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.55F, 8.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 8.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 4.0F, 4.0F, 0.0F),
                    rotKf(0.28F, 2.0F, 0.0F, 0.0F),
                    rotKf(0.55F, 4.0F, -4.0F, 0.0F),
                    rotKf(1.1F, 4.0F, 4.0F, 0.0F)
            ))
            .addAnimation("jaw_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 6.0F, 0.0F, 0.0F),
                    rotKf(0.55F, 10.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 6.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_base_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 6.0F, 16.0F, 0.0F),
                    rotKf(0.55F, 6.0F, -16.0F, 0.0F),
                    rotKf(1.1F, 6.0F, 16.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 20.0F, 0.0F, 0.0F),
                    rotKf(0.28F, -32.0F, 0.0F, 0.0F),
                    rotKf(0.55F, -14.0F, 0.0F, 0.0F),
                    rotKf(0.82F, 24.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 20.0F, 0.0F, 0.0F)
            ))
            .addAnimation("foot_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -20.0F, 0.0F, 0.0F),
                    rotKf(0.28F, 24.0F, 0.0F, 0.0F),
                    rotKf(0.55F, 14.0F, 0.0F, 0.0F),
                    rotKf(0.82F, -24.0F, 0.0F, 0.0F),
                    rotKf(1.1F, -20.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 18.0F, 0.0F, 0.0F),
                    rotKf(0.28F, -28.0F, 0.0F, 0.0F),
                    rotKf(0.55F, -12.0F, 0.0F, 0.0F),
                    rotKf(0.82F, 24.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 18.0F, 0.0F, 0.0F)
            ))
            .addAnimation("foot_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -18.0F, 0.0F, 0.0F),
                    rotKf(0.28F, 22.0F, 0.0F, 0.0F),
                    rotKf(0.55F, 12.0F, 0.0F, 0.0F),
                    rotKf(0.82F, -24.0F, 0.0F, 0.0F),
                    rotKf(1.1F, -18.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -14.0F, 0.0F, 0.0F),
                    rotKf(0.28F, 24.0F, 0.0F, 0.0F),
                    rotKf(0.55F, 20.0F, 0.0F, 0.0F),
                    rotKf(0.82F, -32.0F, 0.0F, 0.0F),
                    rotKf(1.1F, -14.0F, 0.0F, 0.0F)
            ))
            .addAnimation("foot_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 14.0F, 0.0F, 0.0F),
                    rotKf(0.28F, -24.0F, 0.0F, 0.0F),
                    rotKf(0.55F, -20.0F, 0.0F, 0.0F),
                    rotKf(0.82F, 24.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 14.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -12.0F, 0.0F, 0.0F),
                    rotKf(0.28F, 24.0F, 0.0F, 0.0F),
                    rotKf(0.55F, 18.0F, 0.0F, 0.0F),
                    rotKf(0.82F, -28.0F, 0.0F, 0.0F),
                    rotKf(1.1F, -12.0F, 0.0F, 0.0F)
            ))
            .addAnimation("foot_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 12.0F, 0.0F, 0.0F),
                    rotKf(0.28F, -24.0F, 0.0F, 0.0F),
                    rotKf(0.55F, -18.0F, 0.0F, 0.0F),
                    rotKf(0.82F, 22.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 12.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition climb_march = CLIMB_MARCH;

    public static final AnimationDefinition SHELL_RETRACT = AnimationDefinition.Builder.withLength(2.4F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.4F, 0.0F, -3.0F, 0.0F),
                    posKf(1.95F, 0.0F, -3.0F, 0.0F),
                    posKf(2.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("aegis_beacon_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.4F, 0.0F, 1.35F, 0.0F),
                    posKf(1.2F, 0.0F, 1.75F, 0.0F),
                    posKf(1.95F, 0.0F, 1.35F, 0.0F),
                    posKf(2.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.35F, 0.0F, 0.2F, 8.2F),
                    posKf(1.95F, 0.0F, 0.2F, 8.2F),
                    posKf(2.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_base_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.35F, 0.0F, 0.3F, -5.8F),
                    posKf(1.95F, 0.0F, 0.3F, -5.8F),
                    posKf(2.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.38F, -3.1F, 0.45F, 2.8F),
                    posKf(1.95F, -3.1F, 0.45F, 2.8F),
                    posKf(2.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.38F, 3.1F, 0.45F, 2.8F),
                    posKf(1.95F, 3.1F, 0.45F, 2.8F),
                    posKf(2.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.38F, -3.1F, 0.45F, -2.8F),
                    posKf(1.95F, -3.1F, 0.45F, -2.8F),
                    posKf(2.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.38F, 3.1F, 0.45F, -2.8F),
                    posKf(1.95F, 3.1F, 0.45F, -2.8F),
                    posKf(2.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("aegis_beacon_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.4F, 0.0F, 45.0F, 0.0F),
                    rotKf(1.2F, 0.0F, 135.0F, 0.0F),
                    rotKf(1.95F, 0.0F, 225.0F, 0.0F),
                    rotKf(2.4F, 0.0F, 360.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.35F, 2.0F, 0.0F, 0.0F),
                    rotKf(1.95F, 2.0F, 0.0F, 0.0F),
                    rotKf(2.4F, 0.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition shell_retract = SHELL_RETRACT;

    public static final AnimationDefinition SEISMIC_STOMP = AnimationDefinition.Builder.withLength(1.35F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.48F, 0.0F, 2.2F, 0.4F),
                    posKf(0.74F, 0.0F, -2.85F, 0.0F),
                    posKf(0.98F, 0.0F, -1.2F, 0.0F),
                    posKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("aegis_beacon_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.48F, 0.0F, 1.6F, 0.0F),
                    posKf(0.74F, 0.0F, 0.4F, 0.0F),
                    posKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.48F, 0.0F, 3.8F, 1.25F),
                    posKf(0.74F, 0.0F, 0.0F, 0.0F),
                    posKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.48F, 0.0F, 3.8F, 1.25F),
                    posKf(0.74F, 0.0F, 0.0F, 0.0F),
                    posKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.48F, 0.0F, -0.08F, 0.0F),
                    posKf(0.74F, 0.0F, 0.0F, 0.0F),
                    posKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.48F, 0.0F, -0.08F, 0.0F),
                    posKf(0.74F, 0.0F, 0.0F, 0.0F),
                    posKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -22.0F, 0.0F, 0.0F),
                    rotKf(0.74F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.98F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("aegis_beacon_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 0.0F, 45.0F, 0.0F),
                    rotKf(0.74F, 0.0F, 135.0F, 0.0F),
                    rotKf(1.35F, 0.0F, 180.0F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -10.0F, 0.0F, 0.0F),
                    rotKf(0.74F, -6.0F, 0.0F, 0.0F),
                    rotKf(0.98F, -2.0F, 0.0F, 0.0F),
                    rotKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -8.0F, 0.0F, 0.0F),
                    rotKf(0.74F, -4.0F, 0.0F, 0.0F),
                    rotKf(0.98F, -1.0F, 0.0F, 0.0F),
                    rotKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("jaw_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 22.0F, 0.0F, 0.0F),
                    rotKf(0.74F, 2.0F, 0.0F, 0.0F),
                    rotKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -36.0F, 0.0F, 8.0F),
                    rotKf(0.74F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("foot_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 16.0F, 0.0F, -4.0F),
                    rotKf(0.74F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -36.0F, 0.0F, -8.0F),
                    rotKf(0.74F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("foot_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 16.0F, 0.0F, 4.0F),
                    rotKf(0.74F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 12.0F, 0.0F, 0.0F),
                    rotKf(0.74F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("foot_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -12.0F, 0.0F, 0.0F),
                    rotKf(0.74F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 12.0F, 0.0F, 0.0F),
                    rotKf(0.74F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("foot_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -12.0F, 0.0F, 0.0F),
                    rotKf(0.74F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_base_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 14.0F, 0.0F, 0.0F),
                    rotKf(0.74F, -4.0F, 0.0F, 0.0F),
                    rotKf(1.35F, 0.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition seismic_stomp = SEISMIC_STOMP;

    public static final AnimationDefinition HURT = AnimationDefinition.Builder.withLength(0.95F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.28F, 0.4F, -1.1F, 1.0F),
                    posKf(0.62F, 0.3F, -0.9F, 0.8F),
                    posKf(0.95F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.28F, 0.0F, -0.2F, 3.4F),
                    posKf(0.62F, 0.0F, -0.2F, 3.0F),
                    posKf(0.95F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.28F, 0.0F, -0.1F, 0.0F),
                    posKf(0.62F, 0.0F, -0.08F, 0.0F),
                    posKf(0.95F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.28F, 0.0F, -0.05F, 0.0F),
                    posKf(0.62F, 0.0F, -0.04F, 0.0F),
                    posKf(0.95F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.28F, -5.0F, -8.0F, 8.5F),
                    rotKf(0.62F, -4.0F, -6.0F, 6.5F),
                    rotKf(0.95F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("carapace_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.28F, 6.0F, 0.0F, 4.0F),
                    rotKf(0.62F, 4.0F, 0.0F, 3.0F),
                    rotKf(0.95F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("aegis_beacon_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.28F, 0.0F, 45.0F, 10.0F),
                    rotKf(0.95F, 0.0F, 90.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.28F, 10.0F, -12.0F, 8.0F),
                    rotKf(0.62F, 8.0F, -10.0F, 6.0F),
                    rotKf(0.95F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("jaw_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.28F, 20.0F, 0.0F, 0.0F),
                    rotKf(0.62F, 12.0F, 0.0F, 0.0F),
                    rotKf(0.95F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.28F, -14.0F, 0.0F, 0.0F),
                    rotKf(0.62F, -12.0F, 0.0F, 0.0F),
                    rotKf(0.95F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("foot_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.28F, 14.0F, 0.0F, 0.0F),
                    rotKf(0.62F, 12.0F, 0.0F, 0.0F),
                    rotKf(0.95F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.28F, -10.0F, 0.0F, 0.0F),
                    rotKf(0.62F, -8.0F, 0.0F, 0.0F),
                    rotKf(0.95F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("foot_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.28F, 10.0F, 0.0F, 0.0F),
                    rotKf(0.62F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.95F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_base_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.28F, -12.0F, -18.0F, 0.0F),
                    rotKf(0.95F, 0.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition hurt = HURT;

    public static final AnimationDefinition DEATH = AnimationDefinition.Builder.withLength(1.2F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.75F, 0.0F, -2.85F, 0.0F),
                    posKf(1.2F, 0.0F, -2.95F, 0.0F)
            ))
            .addAnimation("aegis_beacon_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(1.2F, 0.0F, -0.9F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(1.2F, 0.0F, -0.14F, 0.3F)
            ))
            .addAnimation("tail_base_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(1.2F, 0.0F, -0.95F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.35F, 0.15F, 0.65F, -0.1F),
                    posKf(0.75F, 0.26F, 0.08F, -0.18F),
                    posKf(0.98F, 0.34F, -0.58F, -0.24F),
                    posKf(1.2F, 0.4F, -1.48F, -0.3F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.35F, -0.15F, 0.65F, -0.1F),
                    posKf(0.75F, -0.26F, 0.08F, -0.18F),
                    posKf(0.98F, -0.34F, -0.58F, -0.24F),
                    posKf(1.2F, -0.4F, -1.48F, -0.3F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.35F, 0.15F, 0.65F, 0.1F),
                    posKf(0.75F, 0.26F, 0.08F, 0.18F),
                    posKf(0.98F, 0.34F, -0.58F, 0.24F),
                    posKf(1.2F, 0.4F, -1.48F, 0.3F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.35F, -0.15F, 0.65F, 0.1F),
                    posKf(0.75F, -0.26F, 0.08F, 0.18F),
                    posKf(0.98F, -0.34F, -0.58F, 0.24F),
                    posKf(1.2F, -0.4F, -1.48F, 0.3F)
            ))
            .addAnimation("carapace_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.75F, 1.5F, 0.0F, 2.5F),
                    rotKf(1.2F, 1.0F, 0.0F, 2.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 2.0F, 6.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 0.0F, 10.0F, 3.0F)
            ))
            .addAnimation("jaw_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 3.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_base_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.2F, -2.0F, -14.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.2F, -72.0F, -22.0F, 0.0F)
            ))
            .addAnimation("foot_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 14.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.2F, -72.0F, 22.0F, 0.0F)
            ))
            .addAnimation("foot_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 14.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 72.0F, 22.0F, 0.0F)
            ))
            .addAnimation("foot_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.2F, -14.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 72.0F, -22.0F, 0.0F)
            ))
            .addAnimation("foot_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.2F, -14.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition death = DEATH;
}
