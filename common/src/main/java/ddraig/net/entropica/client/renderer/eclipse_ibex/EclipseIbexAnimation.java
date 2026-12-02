package ddraig.net.entropica.client.renderer.eclipse_ibex;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/**
 * All 7 keyframed animations for Eclipse Crag-Ibex (entropica:eclipse_ibex), matching
 * the Round 2 Blockbench specification (eclipse_ibex_rig_spec.json) 100% identically:
 * IDLE (3.2s loop), WALK (1.2s loop), CLIFF_LEAP (1.15s, Event 90),
 * HORN_BUTT_RAM (1.05s, Event 91), CORONA_WARD_BLEAT (1.60s, Event 92),
 * HURT (0.65s), DEATH (1.15s, Event 93).
 */
public final class EclipseIbexAnimation {

    private EclipseIbexAnimation() {
    }

    private static Keyframe rotKf(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe posKf(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(3.2F).looping()
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.8F, 0.0F, 0.32F, 0.0F),
                    posKf(1.6F, 0.0F, -0.14F, 0.0F),
                    posKf(2.4F, 0.0F, 0.25F, 0.0F),
                    posKf(3.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.8F, -1.8F, 0.0F, 0.0F),
                    rotKf(2.0F, 1.0F, 0.0F, 0.0F),
                    rotKf(3.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.8F, -5.0F, 9.0F, 0.0F),
                    rotKf(2.1F, 2.5F, -8.0F, 0.0F),
                    rotKf(3.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.8F, 4.0F, 16.0F, -4.0F),
                    rotKf(2.1F, -3.0F, -14.0F, 3.0F),
                    rotKf(3.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("beard_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.8F, 6.0F, 0.0F, 4.0F),
                    rotKf(2.1F, -4.0F, 0.0F, -4.0F),
                    rotKf(3.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.8F, 8.0F, 18.0F, 6.0F),
                    rotKf(1.9F, -6.0F, -8.0F, 0.0F),
                    rotKf(3.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.8F, -6.0F, -14.0F, -5.0F),
                    rotKf(1.9F, 8.0F, 12.0F, 0.0F),
                    rotKf(3.2F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.8F, -16.0F, 14.0F, 0.0F),
                    rotKf(2.0F, -6.0F, -14.0F, 0.0F),
                    rotKf(3.2F, 0.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition idle = IDLE;

    public static final AnimationDefinition WALK = AnimationDefinition.Builder.withLength(1.2F).looping()
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.20F, 0.0F),
                    posKf(0.3F, 0.0F, -0.22F, 0.0F),
                    posKf(0.6F, 0.0F, 0.20F, 0.0F),
                    posKf(0.9F, 0.0F, -0.22F, 0.0F),
                    posKf(1.2F, 0.0F, 0.20F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, -0.05F, 0.0F),
                    posKf(0.3F, 0.0F, 1.35F, 0.0F),
                    posKf(0.6F, 0.0F, -0.04F, 0.0F),
                    posKf(0.9F, 0.0F, -0.08F, 0.0F),
                    posKf(1.2F, 0.0F, -0.05F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, -0.05F, 0.0F),
                    posKf(0.3F, 0.0F, 1.30F, 0.0F),
                    posKf(0.6F, 0.0F, -0.04F, 0.0F),
                    posKf(0.9F, 0.0F, -0.08F, 0.0F),
                    posKf(1.2F, 0.0F, -0.05F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, -0.04F, 0.0F),
                    posKf(0.3F, 0.0F, -0.08F, 0.0F),
                    posKf(0.6F, 0.0F, -0.05F, 0.0F),
                    posKf(0.9F, 0.0F, 1.35F, 0.0F),
                    posKf(1.2F, 0.0F, -0.04F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, -0.04F, 0.0F),
                    posKf(0.3F, 0.0F, -0.08F, 0.0F),
                    posKf(0.6F, 0.0F, -0.05F, 0.0F),
                    posKf(0.9F, 0.0F, 1.30F, 0.0F),
                    posKf(1.2F, 0.0F, -0.04F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 1.2F, -2.0F, -1.8F),
                    rotKf(0.3F, -0.8F, 0.0F, 0.0F),
                    rotKf(0.6F, 1.2F, 2.0F, 1.8F),
                    rotKf(0.9F, -0.8F, 0.0F, 0.0F),
                    rotKf(1.2F, 1.2F, -2.0F, -1.8F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 4.0F, 2.5F, 0.0F),
                    rotKf(0.6F, 4.0F, -2.5F, 0.0F),
                    rotKf(1.2F, 4.0F, 2.5F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -3.0F, 2.5F, 0.0F),
                    rotKf(0.6F, -3.0F, -2.5F, 0.0F),
                    rotKf(1.2F, -3.0F, 2.5F, 0.0F)
            ))
            .addAnimation("beard_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.3F, -4.0F, 0.0F, 0.0F),
                    rotKf(0.6F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.9F, -4.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 8.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -12.0F, 14.0F, 0.0F),
                    rotKf(0.6F, -12.0F, -14.0F, 0.0F),
                    rotKf(1.2F, -12.0F, 14.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 18.0F, 0.0F, 0.0F),
                    rotKf(0.3F, -28.0F, 0.0F, 0.0F),
                    rotKf(0.6F, -10.0F, 0.0F, 0.0F),
                    rotKf(0.9F, 22.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 18.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hoof_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -18.0F, 0.0F, 0.0F),
                    rotKf(0.3F, 22.0F, 0.0F, 0.0F),
                    rotKf(0.6F, 10.0F, 0.0F, 0.0F),
                    rotKf(0.9F, -22.0F, 0.0F, 0.0F),
                    rotKf(1.2F, -18.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 16.0F, 0.0F, 0.0F),
                    rotKf(0.3F, -24.0F, 0.0F, 0.0F),
                    rotKf(0.6F, -8.0F, 0.0F, 0.0F),
                    rotKf(0.9F, 22.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 16.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hock_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -16.0F, 0.0F, 0.0F),
                    rotKf(0.3F, 20.0F, 0.0F, 0.0F),
                    rotKf(0.6F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.9F, -22.0F, 0.0F, 0.0F),
                    rotKf(1.2F, -16.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -10.0F, 0.0F, 0.0F),
                    rotKf(0.3F, 22.0F, 0.0F, 0.0F),
                    rotKf(0.6F, 18.0F, 0.0F, 0.0F),
                    rotKf(0.9F, -28.0F, 0.0F, 0.0F),
                    rotKf(1.2F, -10.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hoof_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 10.0F, 0.0F, 0.0F),
                    rotKf(0.3F, -22.0F, 0.0F, 0.0F),
                    rotKf(0.6F, -18.0F, 0.0F, 0.0F),
                    rotKf(0.9F, 22.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 10.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -8.0F, 0.0F, 0.0F),
                    rotKf(0.3F, 22.0F, 0.0F, 0.0F),
                    rotKf(0.6F, 16.0F, 0.0F, 0.0F),
                    rotKf(0.9F, -24.0F, 0.0F, 0.0F),
                    rotKf(1.2F, -8.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hock_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.3F, -22.0F, 0.0F, 0.0F),
                    rotKf(0.6F, -16.0F, 0.0F, 0.0F),
                    rotKf(0.9F, 20.0F, 0.0F, 0.0F),
                    rotKf(1.2F, 8.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition walk = WALK;

    public static final AnimationDefinition CLIFF_LEAP = AnimationDefinition.Builder.withLength(1.15F)
            .addAnimation("root_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.18F, 0.0F, 0.0F, 0.4F),
                    posKf(0.52F, 0.0F, 4.8F, -1.2F),
                    posKf(0.85F, 0.0F, 1.4F, -0.4F),
                    posKf(1.15F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.18F, 0.0F, -1.4F, 0.0F),
                    posKf(0.52F, 0.0F, 0.5F, 0.0F),
                    posKf(0.85F, 0.0F, -0.6F, 0.0F),
                    posKf(1.15F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.18F, 0.0F, 0.15F, 0.0F),
                    posKf(0.52F, 0.0F, 1.2F, -0.6F),
                    posKf(0.85F, 0.0F, 0.25F, 0.0F),
                    posKf(1.15F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.18F, 0.0F, 0.15F, 0.0F),
                    posKf(0.52F, 0.0F, 1.2F, -0.6F),
                    posKf(0.85F, 0.0F, 0.25F, 0.0F),
                    posKf(1.15F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.52F, -22.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 12.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, 10.0F, 0.0F, 0.0F),
                    rotKf(0.52F, 12.0F, 0.0F, 0.0F),
                    rotKf(0.85F, -8.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, -8.0F, 0.0F, 0.0F),
                    rotKf(0.52F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.85F, -6.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("beard_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.52F, 26.0F, 0.0F, 0.0F),
                    rotKf(0.85F, -10.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.52F, -32.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 14.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, 14.0F, 0.0F, 0.0F),
                    rotKf(0.52F, -48.0F, 0.0F, 6.0F),
                    rotKf(0.85F, -22.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hoof_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, -14.0F, 0.0F, 0.0F),
                    rotKf(0.52F, 68.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 16.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, 14.0F, 0.0F, 0.0F),
                    rotKf(0.52F, -42.0F, 0.0F, -6.0F),
                    rotKf(0.85F, -22.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hoof_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, -14.0F, 0.0F, 0.0F),
                    rotKf(0.52F, 64.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 16.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, -16.0F, 0.0F, 0.0F),
                    rotKf(0.52F, 46.0F, 0.0F, 5.0F),
                    rotKf(0.85F, -12.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hock_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, 16.0F, 0.0F, 0.0F),
                    rotKf(0.52F, 16.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 12.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, -16.0F, 0.0F, 0.0F),
                    rotKf(0.52F, 42.0F, 0.0F, -5.0F),
                    rotKf(0.85F, -12.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hock_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, 16.0F, 0.0F, 0.0F),
                    rotKf(0.52F, 16.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 12.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition cliff_leap = CLIFF_LEAP;

    public static final AnimationDefinition HORN_BUTT_RAM = AnimationDefinition.Builder.withLength(1.05F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.20F, 0.0F, 0.5F, 1.4F),
                    posKf(0.45F, 0.0F, -0.7F, -2.2F),
                    posKf(0.75F, 0.0F, -0.3F, -0.8F),
                    posKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.20F, 0.0F, 0.8F, 0.8F),
                    posKf(0.45F, 0.0F, -0.18F, -1.2F),
                    posKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.20F, 0.0F, 0.2F, 0.8F),
                    posKf(0.45F, 0.0F, -0.05F, -0.6F),
                    posKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.20F, 0.0F, 0.15F, 0.6F),
                    posKf(0.45F, 0.0F, -0.15F, -0.8F),
                    posKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.20F, 0.0F, 0.15F, 0.6F),
                    posKf(0.45F, 0.0F, -0.15F, -0.8F),
                    posKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, -10.0F, 0.0F, 0.0F),
                    rotKf(0.45F, 14.0F, 0.0F, 0.0F),
                    rotKf(0.75F, 6.0F, 0.0F, 0.0F),
                    rotKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, -14.0F, 0.0F, 0.0F),
                    rotKf(0.45F, 38.0F, 0.0F, 0.0F),
                    rotKf(0.75F, 16.0F, 0.0F, 0.0F),
                    rotKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, -12.0F, 0.0F, 0.0F),
                    rotKf(0.45F, 44.0F, 0.0F, 0.0F),
                    rotKf(0.75F, 18.0F, 0.0F, 0.0F),
                    rotKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("beard_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, 12.0F, 0.0F, 0.0F),
                    rotKf(0.45F, -28.0F, 0.0F, 0.0F),
                    rotKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.45F, -20.0F, -18.0F, 0.0F),
                    rotKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.45F, -20.0F, 18.0F, 0.0F),
                    rotKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.45F, 22.0F, 0.0F, 0.0F),
                    rotKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, -22.0F, 0.0F, 0.0F),
                    rotKf(0.45F, -24.0F, 0.0F, 5.0F),
                    rotKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hoof_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, 22.0F, 0.0F, 0.0F),
                    rotKf(0.45F, 24.0F, 0.0F, -5.0F),
                    rotKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, -8.0F, 0.0F, 0.0F),
                    rotKf(0.45F, -12.0F, 0.0F, -5.0F),
                    rotKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hoof_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.45F, 12.0F, 0.0F, 5.0F),
                    rotKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, -12.0F, 0.0F, 0.0F),
                    rotKf(0.45F, 26.0F, 0.0F, 4.0F),
                    rotKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hock_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, 12.0F, 0.0F, 0.0F),
                    rotKf(0.45F, -26.0F, 0.0F, -4.0F),
                    rotKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, -12.0F, 0.0F, 0.0F),
                    rotKf(0.45F, 26.0F, 0.0F, -4.0F),
                    rotKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hock_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, 12.0F, 0.0F, 0.0F),
                    rotKf(0.45F, -26.0F, 0.0F, 4.0F),
                    rotKf(1.05F, 0.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition horn_butt_ram = HORN_BUTT_RAM;

    public static final AnimationDefinition CORONA_WARD_BLEAT = AnimationDefinition.Builder.withLength(1.60F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.40F, 0.0F, 2.2F, 0.8F),
                    posKf(0.65F, 0.0F, 2.8F, 1.0F),
                    posKf(1.10F, 0.0F, 1.6F, 0.6F),
                    posKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.40F, 0.0F, 3.2F, -0.8F),
                    posKf(0.65F, 0.0F, 4.2F, -1.2F),
                    posKf(1.10F, 0.0F, 2.0F, -0.5F),
                    posKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.40F, 0.0F, 2.4F, -0.6F),
                    posKf(0.65F, 0.0F, 3.2F, -0.9F),
                    posKf(1.10F, 0.0F, 1.5F, -0.4F),
                    posKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.65F, 0.0F, -0.08F, 0.0F),
                    posKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.65F, 0.0F, -0.08F, 0.0F),
                    posKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.40F, -18.0F, 0.0F, 0.0F),
                    rotKf(0.65F, -24.0F, 0.0F, 0.0F),
                    rotKf(1.10F, -14.0F, 0.0F, 0.0F),
                    rotKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.40F, -8.0F, 6.0F, 0.0F),
                    rotKf(0.65F, -12.0F, -10.0F, 4.0F),
                    rotKf(0.95F, -10.0F, 12.0F, -4.0F),
                    rotKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.40F, -10.0F, 8.0F, 0.0F),
                    rotKf(0.65F, -16.0F, -14.0F, 8.0F),
                    rotKf(0.95F, -14.0F, 14.0F, -8.0F),
                    rotKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("beard_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.65F, 28.0F, 0.0F, 10.0F),
                    rotKf(0.95F, 26.0F, 0.0F, -10.0F),
                    rotKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.65F, 14.0F, 22.0F, 12.0F),
                    rotKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.65F, 14.0F, -22.0F, -12.0F),
                    rotKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.65F, -24.0F, 16.0F, 0.0F),
                    rotKf(0.95F, -24.0F, -16.0F, 0.0F),
                    rotKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.65F, -44.0F, 0.0F, 8.0F),
                    rotKf(1.10F, -24.0F, 0.0F, 4.0F),
                    rotKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hoof_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.65F, 52.0F, 0.0F, 0.0F),
                    rotKf(1.10F, 26.0F, 0.0F, 0.0F),
                    rotKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.65F, -34.0F, 0.0F, -8.0F),
                    rotKf(1.10F, -18.0F, 0.0F, -4.0F),
                    rotKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hoof_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.65F, 44.0F, 0.0F, 0.0F),
                    rotKf(1.10F, 20.0F, 0.0F, 0.0F),
                    rotKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.65F, 10.0F, 0.0F, 0.0F),
                    rotKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hock_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.65F, -10.0F, 0.0F, 0.0F),
                    rotKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.65F, 10.0F, 0.0F, 0.0F),
                    rotKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hock_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.65F, -10.0F, 0.0F, 0.0F),
                    rotKf(1.60F, 0.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition corona_ward_bleat = CORONA_WARD_BLEAT;

    public static final AnimationDefinition HURT = AnimationDefinition.Builder.withLength(0.65F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.20F, 0.3F, -0.8F, 0.9F),
                    posKf(0.42F, 0.2F, -0.5F, 0.6F),
                    posKf(0.65F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.20F, 0.0F, -0.05F, 0.0F),
                    posKf(0.65F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.20F, 0.0F, -0.05F, 0.0F),
                    posKf(0.65F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, -4.0F, -6.0F, 7.0F),
                    rotKf(0.65F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, 14.0F, -10.0F, 0.0F),
                    rotKf(0.65F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, 16.0F, -12.0F, 8.0F),
                    rotKf(0.65F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, -16.0F, 0.0F, 0.0F),
                    rotKf(0.65F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hoof_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, 16.0F, 0.0F, 0.0F),
                    rotKf(0.65F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, -12.0F, 0.0F, 0.0F),
                    rotKf(0.65F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hoof_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, 12.0F, 0.0F, 0.0F),
                    rotKf(0.65F, 0.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition hurt = HURT;

    public static final AnimationDefinition DEATH = AnimationDefinition.Builder.withLength(1.15F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.45F, 0.3F, -2.50F, 0.0F),
                    posKf(0.85F, 0.6F, -5.20F, 0.0F),
                    posKf(1.15F, 0.8F, -6.54F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.22F, 0.1F, 0.45F, 0.0F),
                    posKf(0.45F, 0.2F, -0.85F, 0.0F),
                    posKf(0.85F, 0.4F, -4.05F, 0.0F),
                    posKf(1.15F, 0.5F, -6.05F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.22F, -0.1F, 0.45F, 0.0F),
                    posKf(0.45F, -0.2F, -0.85F, 0.0F),
                    posKf(0.85F, -0.3F, -4.05F, 0.0F),
                    posKf(1.15F, -0.4F, -6.05F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.22F, 0.1F, 0.45F, 0.0F),
                    posKf(0.45F, 0.2F, -1.00F, 0.0F),
                    posKf(0.85F, 0.4F, -4.45F, 0.0F),
                    posKf(1.15F, 0.5F, -6.55F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.22F, -0.1F, 0.45F, 0.0F),
                    posKf(0.45F, -0.2F, -1.00F, 0.0F),
                    posKf(0.85F, -0.3F, -4.45F, 0.0F),
                    posKf(1.15F, -0.4F, -6.55F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.45F, 1.0F, 0.0F, 3.5F),
                    rotKf(0.85F, 0.5F, 0.0F, 6.5F),
                    rotKf(1.15F, 0.0F, 0.0F, 8.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.45F, 4.0F, 6.0F, 0.0F),
                    rotKf(0.85F, 6.0F, 12.0F, 3.0F),
                    rotKf(1.15F, 6.0F, 16.0F, 6.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.45F, -4.0F, 8.0F, 4.0F),
                    rotKf(0.85F, -6.0F, 14.0F, 8.0F),
                    rotKf(1.15F, -6.0F, 18.0F, 10.0F)
            ))
            .addAnimation("beard_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.45F, -16.0F, 0.0F, 0.0F),
                    rotKf(0.85F, -34.0F, 0.0F, 0.0F),
                    rotKf(1.15F, -44.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 12.0F, -14.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.45F, -46.0F, -8.0F, 0.0F),
                    rotKf(0.85F, -74.0F, -14.0F, 0.0F),
                    rotKf(1.15F, -84.0F, -18.0F, 0.0F)
            ))
            .addAnimation("hoof_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.45F, 10.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 8.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 6.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.45F, -46.0F, 8.0F, 0.0F),
                    rotKf(0.85F, -74.0F, 14.0F, 0.0F),
                    rotKf(1.15F, -84.0F, 18.0F, 0.0F)
            ))
            .addAnimation("hoof_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.45F, 10.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 8.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 6.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.45F, 46.0F, 8.0F, 0.0F),
                    rotKf(0.85F, 74.0F, 14.0F, 0.0F),
                    rotKf(1.15F, 84.0F, 18.0F, 0.0F)
            ))
            .addAnimation("hock_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.45F, -10.0F, 0.0F, 0.0F),
                    rotKf(0.85F, -8.0F, 0.0F, 0.0F),
                    rotKf(1.15F, -6.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.45F, 46.0F, -8.0F, 0.0F),
                    rotKf(0.85F, 74.0F, -14.0F, 0.0F),
                    rotKf(1.15F, 84.0F, -18.0F, 0.0F)
            ))
            .addAnimation("hock_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.45F, -10.0F, 0.0F, 0.0F),
                    rotKf(0.85F, -8.0F, 0.0F, 0.0F),
                    rotKf(1.15F, -6.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition death = DEATH;
}
