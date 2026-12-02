package ddraig.net.entropica.client.renderer.cloud_plume_jackalope;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/**
 * All 7 Blockbench keyframed animations for Cloud-Plume Jackalope (entropica:cloud_plume_jackalope):
 * IDLE (2.4s loop), WALK (0.8s loop), SPRINT_BOUND (0.6s loop), CLOUD_LEAP (1.2s),
 * ALERT_SNIFF (1.8s), SHED_PINION (1.2s), DEATH (0.8s).
 */
public final class CloudPlumeJackalopeAnimation {

    private CloudPlumeJackalopeAnimation() {
    }

    private static Keyframe rotKf(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe posKf(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(2.4F).looping()
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.7F, -6.0F, -4.0F, -3.0F),
                    rotKf(1.5F, 4.0F, 2.0F, 2.0F),
                    rotKf(2.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.5F, 5.0F, -3.0F, 2.0F),
                    rotKf(1.4F, -7.0F, 4.0F, -3.0F),
                    rotKf(2.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.6F, 3.0F, -2.0F, 0.0F),
                    rotKf(1.5F, -2.0F, 3.0F, 2.0F),
                    rotKf(2.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("root_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(1.2F, 0.0F, 0.25F, 0.0F),
                    posKf(2.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.8F, -5.0F, -6.0F, 0.0F),
                    rotKf(1.6F, 4.0F, 6.0F, 0.0F),
                    rotKf(2.4F, 0.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition idle = IDLE;

    public static final AnimationDefinition WALK = AnimationDefinition.Builder.withLength(0.8F).looping()
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 4.0F, 0.0F, 0.0F),
                    rotKf(0.22F, -16.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 10.0F, 0.0F, 0.0F),
                    rotKf(0.66F, 5.0F, 0.0F, 0.0F),
                    rotKf(0.8F, 4.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.25F, -14.0F, 0.0F, 0.0F),
                    rotKf(0.55F, 6.0F, 0.0F, 0.0F),
                    rotKf(0.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.25F, -14.0F, 0.0F, 0.0F),
                    rotKf(0.55F, 6.0F, 0.0F, 0.0F),
                    rotKf(0.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -2.0F, 0.0F, 0.0F),
                    rotKf(0.22F, 12.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -8.0F, 0.0F, 0.0F),
                    rotKf(0.8F, -2.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.22F, 36.0F, 0.0F, 0.0F),
                    rotKf(0.5F, -26.0F, 0.0F, 0.0F),
                    rotKf(0.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.22F, 36.0F, 0.0F, 0.0F),
                    rotKf(0.5F, -26.0F, 0.0F, 0.0F),
                    rotKf(0.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.22F, -32.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -18.0F, 0.0F, 0.0F),
                    rotKf(0.66F, 10.0F, 0.0F, 0.0F),
                    rotKf(0.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.22F, -32.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -18.0F, 0.0F, 0.0F),
                    rotKf(0.66F, 10.0F, 0.0F, 0.0F),
                    rotKf(0.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("root_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.24F, 0.0F, 2.2F, 0.0F),
                    posKf(0.46F, 0.0F, 1.6F, 0.0F),
                    posKf(0.66F, 0.0F, 0.1F, 0.0F),
                    posKf(0.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, -14.0F, 0.0F, 0.0F),
                    rotKf(0.52F, 10.0F, 0.0F, 0.0F),
                    rotKf(0.8F, 0.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition walk = WALK;

    public static final AnimationDefinition SPRINT_BOUND = AnimationDefinition.Builder.withLength(0.6F).looping()
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 6.0F, 0.0F, 0.0F),
                    rotKf(0.18F, -22.0F, 0.0F, 0.0F),
                    rotKf(0.38F, 15.0F, 0.0F, 0.0F),
                    rotKf(0.6F, 6.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -8.0F, 0.0F, 0.0F),
                    rotKf(0.22F, -22.0F, 0.0F, 0.0F),
                    rotKf(0.44F, -4.0F, 0.0F, 0.0F),
                    rotKf(0.6F, -8.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -8.0F, 0.0F, 0.0F),
                    rotKf(0.22F, -22.0F, 0.0F, 0.0F),
                    rotKf(0.44F, -4.0F, 0.0F, 0.0F),
                    rotKf(0.6F, -8.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -4.0F, 0.0F, 0.0F),
                    rotKf(0.18F, 16.0F, 0.0F, 0.0F),
                    rotKf(0.38F, -12.0F, 0.0F, 0.0F),
                    rotKf(0.6F, -4.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, 48.0F, 0.0F, 0.0F),
                    rotKf(0.42F, -34.0F, 0.0F, 0.0F),
                    rotKf(0.6F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, 48.0F, 0.0F, 0.0F),
                    rotKf(0.42F, -34.0F, 0.0F, 0.0F),
                    rotKf(0.6F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, -46.0F, 0.0F, 0.0F),
                    rotKf(0.38F, -22.0F, 0.0F, 0.0F),
                    rotKf(0.6F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, -46.0F, 0.0F, 0.0F),
                    rotKf(0.38F, -22.0F, 0.0F, 0.0F),
                    rotKf(0.6F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("root_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.2F, 0.0F, 3.6F, 0.0F),
                    posKf(0.38F, 0.0F, 2.4F, 0.0F),
                    posKf(0.6F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -6.0F, 0.0F, 0.0F),
                    rotKf(0.2F, -20.0F, 0.0F, 0.0F),
                    rotKf(0.42F, 12.0F, 0.0F, 0.0F),
                    rotKf(0.6F, -6.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition sprint_bound = SPRINT_BOUND;

    public static final AnimationDefinition CLOUD_LEAP = AnimationDefinition.Builder.withLength(1.2F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, 10.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -24.0F, 0.0F, 0.0F),
                    rotKf(0.86F, 12.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.5F, -20.0F, 0.0F, -4.0F),
                    rotKf(0.9F, 6.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.5F, -20.0F, 0.0F, 4.0F),
                    rotKf(0.9F, 6.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, -8.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 16.0F, 0.0F, 0.0F),
                    rotKf(0.86F, -10.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, -16.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 52.0F, 0.0F, 0.0F),
                    rotKf(0.88F, -28.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, -16.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 46.0F, 0.0F, 0.0F),
                    rotKf(0.88F, -28.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, 10.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -38.0F, 0.0F, 0.0F),
                    rotKf(0.86F, -22.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, 10.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -48.0F, 0.0F, 0.0F),
                    rotKf(0.86F, -22.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("root_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.18F, 0.0F, -0.6F, 0.0F),
                    posKf(0.5F, 0.0F, 6.2F, 0.0F),
                    posKf(0.84F, 0.0F, 4.2F, 0.0F),
                    posKf(1.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.5F, -18.0F, 0.0F, 0.0F),
                    rotKf(0.88F, 10.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 0.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition cloud_leap = CLOUD_LEAP;

    public static final AnimationDefinition ALERT_SNIFF = AnimationDefinition.Builder.withLength(1.8F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.35F, -36.0F, 0.0F, 0.0F),
                    rotKf(1.35F, -38.0F, 0.0F, 0.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.35F, 24.0F, -10.0F, 0.0F),
                    rotKf(0.85F, 26.0F, 8.0F, 0.0F),
                    rotKf(1.35F, 24.0F, -6.0F, 0.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.35F, 24.0F, 10.0F, 0.0F),
                    rotKf(0.85F, 26.0F, -8.0F, 0.0F),
                    rotKf(1.35F, 24.0F, 6.0F, 0.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.4F, 28.0F, 14.0F, 0.0F),
                    rotKf(0.9F, 26.0F, -14.0F, 0.0F),
                    rotKf(1.35F, 28.0F, 8.0F, 0.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.35F, -38.0F, 0.0F, -8.0F),
                    rotKf(0.9F, -44.0F, 0.0F, -8.0F),
                    rotKf(1.35F, -38.0F, 0.0F, -8.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.35F, 0.0F, 2.8F, 0.8F),
                    posKf(1.35F, 0.0F, 2.8F, 0.8F),
                    posKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.35F, -38.0F, 0.0F, 8.0F),
                    rotKf(0.9F, -44.0F, 0.0F, 8.0F),
                    rotKf(1.35F, -38.0F, 0.0F, 8.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.35F, 0.0F, 2.8F, 0.8F),
                    posKf(1.35F, 0.0F, 2.8F, 0.8F),
                    posKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.35F, -16.0F, 0.0F, 0.0F),
                    rotKf(1.35F, -16.0F, 0.0F, 0.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition alert_sniff = ALERT_SNIFF;

    public static final AnimationDefinition SHED_PINION = AnimationDefinition.Builder.withLength(1.2F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.2F, 8.0F, 0.0F, 18.0F),
                    rotKf(0.38F, 8.0F, 0.0F, -18.0F),
                    rotKf(0.56F, 6.0F, 0.0F, 16.0F),
                    rotKf(0.74F, 6.0F, 0.0F, -16.0F),
                    rotKf(1.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.2F, -8.0F, 0.0F, 22.0F),
                    rotKf(0.38F, -8.0F, 0.0F, -22.0F),
                    rotKf(0.56F, -6.0F, 0.0F, 18.0F),
                    rotKf(1.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.2F, -8.0F, 0.0F, 22.0F),
                    rotKf(0.38F, -8.0F, 0.0F, -22.0F),
                    rotKf(0.56F, -6.0F, 0.0F, 18.0F),
                    rotKf(1.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.2F, -4.0F, 0.0F, -22.0F),
                    rotKf(0.38F, -4.0F, 0.0F, 22.0F),
                    rotKf(0.56F, -4.0F, 0.0F, -18.0F),
                    rotKf(0.74F, -4.0F, 0.0F, 18.0F),
                    rotKf(1.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("root_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.22F, 0.0F, 1.6F, 0.0F),
                    posKf(0.5F, 0.0F, 0.4F, 0.0F),
                    posKf(1.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.22F, 8.0F, -24.0F, 0.0F),
                    rotKf(0.44F, 8.0F, 24.0F, 0.0F),
                    rotKf(0.66F, 6.0F, -20.0F, 0.0F),
                    rotKf(1.2F, 0.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition shed_pinion = SHED_PINION;

    public static final AnimationDefinition DEATH = AnimationDefinition.Builder.withLength(0.8F)
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.8F, -22.0F, 0.0F, 12.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.8F, -22.0F, 0.0F, 12.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.8F, -12.0F, 0.0F, -14.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.8F, -24.0F, 0.0F, -12.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.8F, -16.0F, 0.0F, 8.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.8F, 20.0F, 0.0F, -10.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.8F, 14.0F, 0.0F, 8.0F)
            ))
            .addAnimation("root_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.55F, 0.0F, 0.0F, 88.0F),
                    rotKf(0.8F, 0.0F, 0.0F, 90.0F)
            ))
            .addAnimation("root_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.55F, -3.5F, 2.4F, 0.0F),
                    posKf(0.8F, -3.8F, 2.2F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition death = DEATH;
}
