package ddraig.net.entropica.client.renderer.arctic_lynx;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/**
 * All 7 keyframed animations for Arctic Lynx (entropica:arctic_lynx):
 * IDLE (2.8s loop), WALK (1.0s loop), SPRINT (0.65s loop), GROOM_SHAKE (1.8s),
 * POUNCE_SWIPE (1.1s), ALERT_HISS (1.4s), DEATH (0.85s).
 */
public final class ArcticLynxAnimation {

    private ArcticLynxAnimation() {
    }

    private static Keyframe rotKf(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe posKf(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    // 1. IDLE (2.8s loop): Chest breath, boreal head scan, asymmetric ear-tassel swivels & bobtail perk
    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(2.8F).looping()
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.75F, 0.0F, 0.35F, 0.0F),
                    posKf(1.5F, 0.0F, -0.18F, 0.0F),
                    posKf(2.15F, 0.0F, 0.25F, 0.0F),
                    posKf(2.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.75F, -2.5F, 3.0F, 0.0F),
                    rotKf(1.6F, 1.2F, -2.0F, 0.0F),
                    rotKf(2.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.75F, -6.0F, 10.0F, 0.0F),
                    rotKf(1.8F, 3.0F, -8.0F, 0.0F),
                    rotKf(2.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.75F, 5.0F, 22.0F, -6.0F),
                    rotKf(1.8F, -4.0F, -16.0F, 4.0F),
                    rotKf(2.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.75F, 12.0F, 24.0F, 10.0F),
                    rotKf(1.3F, -8.0F, -6.0F, -3.0F),
                    rotKf(2.1F, 6.0F, 10.0F, 4.0F),
                    rotKf(2.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.75F, -14.0F, -18.0F, -8.0F),
                    rotKf(1.6F, 9.0F, 14.0F, 6.0F),
                    rotKf(2.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("cheek_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.75F, 0.0F, 8.0F, -4.0F),
                    rotKf(1.8F, 0.0F, -3.0F, 2.0F),
                    rotKf(2.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("cheek_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.75F, 0.0F, -8.0F, 4.0F),
                    rotKf(1.8F, 0.0F, 3.0F, -2.0F),
                    rotKf(2.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.75F, -26.0F, 18.0F, 0.0F),
                    rotKf(1.6F, 10.0F, -16.0F, 0.0F),
                    rotKf(2.8F, 0.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition idle = IDLE;

    // 2. WALK (1.0s loop): Silent 4-beat diagonal feline prowl with wrist & hock flexion
    public static final AnimationDefinition WALK = AnimationDefinition.Builder.withLength(1.0F).looping()
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.2F, 0.0F),
                    posKf(0.25F, 0.0F, -0.35F, 0.0F),
                    posKf(0.5F, 0.0F, 0.2F, 0.0F),
                    posKf(0.75F, 0.0F, -0.35F, 0.0F),
                    posKf(1.0F, 0.0F, 0.2F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 1.5F, -2.5F, -1.5F),
                    rotKf(0.25F, -1.0F, 0.0F, 0.0F),
                    rotKf(0.5F, 1.5F, 2.5F, 1.5F),
                    rotKf(0.75F, -1.0F, 0.0F, 0.0F),
                    rotKf(1.0F, 1.5F, -2.5F, -1.5F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 4.0F, 2.0F, 0.0F),
                    rotKf(0.5F, 4.0F, -2.0F, 0.0F),
                    rotKf(1.0F, 4.0F, 2.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -3.5F, 2.5F, 0.0F),
                    rotKf(0.25F, -1.5F, 0.0F, 0.0F),
                    rotKf(0.5F, -3.5F, -2.5F, 0.0F),
                    rotKf(0.75F, -1.5F, 0.0F, 0.0F),
                    rotKf(1.0F, -3.5F, 2.5F, 0.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 4.0F, 0.0F, 2.0F),
                    rotKf(0.5F, -3.0F, 0.0F, 0.0F),
                    rotKf(1.0F, 4.0F, 0.0F, 2.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -3.0F, 0.0F, 0.0F),
                    rotKf(0.5F, 4.0F, 0.0F, -2.0F),
                    rotKf(1.0F, -3.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -10.0F, 12.0F, 0.0F),
                    rotKf(0.5F, -10.0F, -12.0F, 0.0F),
                    rotKf(1.0F, -10.0F, 12.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 18.0F, 0.0F, 0.0F),
                    rotKf(0.25F, -30.0F, 0.0F, 0.0F),
                    rotKf(0.5F, -8.0F, 0.0F, 0.0F),
                    rotKf(0.75F, 26.0F, 0.0F, 0.0F),
                    rotKf(1.0F, 18.0F, 0.0F, 0.0F)
            ))
            .addAnimation("forepaw_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 6.0F, 0.0F, 0.0F),
                    rotKf(0.25F, 18.0F, 0.0F, 0.0F),
                    rotKf(0.5F, 4.0F, 0.0F, 0.0F),
                    rotKf(0.75F, -10.0F, 0.0F, 0.0F),
                    rotKf(1.0F, 6.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 16.0F, 0.0F, 0.0F),
                    rotKf(0.25F, -26.0F, 0.0F, 0.0F),
                    rotKf(0.5F, -6.0F, 0.0F, 0.0F),
                    rotKf(0.75F, 28.0F, 0.0F, 0.0F),
                    rotKf(1.0F, 16.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hock_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.25F, 18.0F, 0.0F, 0.0F),
                    rotKf(0.5F, 4.0F, 0.0F, 0.0F),
                    rotKf(0.75F, -14.0F, 0.0F, 0.0F),
                    rotKf(1.0F, 8.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -8.0F, 0.0F, 0.0F),
                    rotKf(0.25F, 26.0F, 0.0F, 0.0F),
                    rotKf(0.5F, 18.0F, 0.0F, 0.0F),
                    rotKf(0.75F, -30.0F, 0.0F, 0.0F),
                    rotKf(1.0F, -8.0F, 0.0F, 0.0F)
            ))
            .addAnimation("forepaw_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 4.0F, 0.0F, 0.0F),
                    rotKf(0.25F, -10.0F, 0.0F, 0.0F),
                    rotKf(0.5F, 6.0F, 0.0F, 0.0F),
                    rotKf(0.75F, 18.0F, 0.0F, 0.0F),
                    rotKf(1.0F, 4.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -6.0F, 0.0F, 0.0F),
                    rotKf(0.25F, 28.0F, 0.0F, 0.0F),
                    rotKf(0.5F, 16.0F, 0.0F, 0.0F),
                    rotKf(0.75F, -26.0F, 0.0F, 0.0F),
                    rotKf(1.0F, -6.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hock_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 4.0F, 0.0F, 0.0F),
                    rotKf(0.25F, -14.0F, 0.0F, 0.0F),
                    rotKf(0.5F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.75F, 18.0F, 0.0F, 0.0F),
                    rotKf(1.0F, 4.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition walk = WALK;

    // 3. SPRINT (0.65s loop): Agile deep-snow boreal bounding gallop
    public static final AnimationDefinition SPRINT = AnimationDefinition.Builder.withLength(0.65F).looping()
            .addAnimation("root_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.2F, 0.0F),
                    posKf(0.20F, 0.0F, 3.0F, 0.0F),
                    posKf(0.42F, 0.0F, 1.3F, 0.0F),
                    posKf(0.65F, 0.0F, 0.2F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.20F, -16.0F, 0.0F, 0.0F),
                    rotKf(0.42F, 14.0F, 0.0F, 0.0F),
                    rotKf(0.65F, 8.0F, 0.0F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -4.0F, 0.0F, 0.0F),
                    rotKf(0.20F, 10.0F, 0.0F, 0.0F),
                    rotKf(0.42F, -8.0F, 0.0F, 0.0F),
                    rotKf(0.65F, -4.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -4.0F, 0.0F, 0.0F),
                    rotKf(0.20F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.42F, -8.0F, 0.0F, 0.0F),
                    rotKf(0.65F, -4.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -12.0F, 0.0F, 4.0F),
                    rotKf(0.20F, -22.0F, 0.0F, 6.0F),
                    rotKf(0.65F, -12.0F, 0.0F, 4.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -12.0F, 0.0F, -4.0F),
                    rotKf(0.20F, -22.0F, 0.0F, -6.0F),
                    rotKf(0.65F, -12.0F, 0.0F, -4.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -10.0F, 0.0F, 0.0F),
                    rotKf(0.20F, -26.0F, 0.0F, 0.0F),
                    rotKf(0.42F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.65F, -10.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 20.0F, 0.0F, 0.0F),
                    rotKf(0.20F, -52.0F, 0.0F, 0.0F),
                    rotKf(0.42F, -16.0F, 0.0F, 0.0F),
                    rotKf(0.65F, 20.0F, 0.0F, 0.0F)
            ))
            .addAnimation("forepaw_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.20F, 16.0F, 0.0F, 0.0F),
                    rotKf(0.42F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.65F, 8.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 26.0F, 0.0F, 0.0F),
                    rotKf(0.20F, -42.0F, 0.0F, 0.0F),
                    rotKf(0.42F, -22.0F, 0.0F, 0.0F),
                    rotKf(0.65F, 26.0F, 0.0F, 0.0F)
            ))
            .addAnimation("forepaw_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.20F, 14.0F, 0.0F, 0.0F),
                    rotKf(0.42F, 4.0F, 0.0F, 0.0F),
                    rotKf(0.65F, 8.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -26.0F, 0.0F, 0.0F),
                    rotKf(0.20F, 46.0F, 0.0F, 0.0F),
                    rotKf(0.42F, -18.0F, 0.0F, 0.0F),
                    rotKf(0.65F, -26.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hock_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 14.0F, 0.0F, 0.0F),
                    rotKf(0.20F, -12.0F, 0.0F, 0.0F),
                    rotKf(0.42F, 20.0F, 0.0F, 0.0F),
                    rotKf(0.65F, 14.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -20.0F, 0.0F, 0.0F),
                    rotKf(0.20F, 38.0F, 0.0F, 0.0F),
                    rotKf(0.42F, -24.0F, 0.0F, 0.0F),
                    rotKf(0.65F, -20.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hock_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 14.0F, 0.0F, 0.0F),
                    rotKf(0.20F, -10.0F, 0.0F, 0.0F),
                    rotKf(0.42F, 18.0F, 0.0F, 0.0F),
                    rotKf(0.65F, 14.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition sprint = SPRINT;

    // 4. GROOM_SHAKE (1.8s, Event ID 71): Seated forepaw groom + winter ruff pine-needle shake
    public static final AnimationDefinition GROOM_SHAKE = AnimationDefinition.Builder.withLength(1.8F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.35F, 0.0F, -2.1F, 0.8F),
                    posKf(0.85F, 0.0F, -2.1F, 0.8F),
                    posKf(1.15F, 0.0F, 0.3F, 0.0F),
                    posKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.35F, 0.0F, 1.6F, -0.8F),
                    posKf(0.55F, 0.0F, 2.0F, -1.0F),
                    posKf(0.85F, 0.0F, 1.5F, -0.8F),
                    posKf(1.15F, 0.0F, 0.0F, 0.0F),
                    posKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.35F, 0.0F, -1.42F, 0.6F),
                    posKf(0.85F, 0.0F, -1.42F, 0.6F),
                    posKf(1.15F, 0.0F, 0.0F, 0.0F),
                    posKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.35F, 0.0F, -1.42F, 0.6F),
                    posKf(0.85F, 0.0F, -1.42F, 0.6F),
                    posKf(1.15F, 0.0F, 0.0F, 0.0F),
                    posKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.35F, -30.0F, 0.0F, 0.0F),
                    rotKf(0.85F, -30.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 4.0F, 0.0F, 18.0F),
                    rotKf(1.32F, 4.0F, 0.0F, -18.0F),
                    rotKf(1.50F, 2.0F, 0.0F, 14.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.35F, 18.0F, -8.0F, 0.0F),
                    rotKf(0.85F, 18.0F, -8.0F, 0.0F),
                    rotKf(1.15F, -2.0F, 0.0F, -16.0F),
                    rotKf(1.32F, -2.0F, 0.0F, 16.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.35F, 22.0F, -16.0F, 12.0F),
                    rotKf(0.55F, 28.0F, -20.0F, 16.0F),
                    rotKf(0.85F, 20.0F, -14.0F, 10.0F),
                    rotKf(1.15F, 0.0F, 0.0F, -22.0F),
                    rotKf(1.32F, 0.0F, 0.0F, 22.0F),
                    rotKf(1.50F, 0.0F, 0.0F, -16.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.55F, -8.0F, 8.0F, 8.0F),
                    rotKf(1.15F, -8.0F, 0.0F, 24.0F),
                    rotKf(1.32F, -8.0F, 0.0F, -24.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.55F, 6.0F, -6.0F, -8.0F),
                    rotKf(1.15F, -8.0F, 0.0F, 24.0F),
                    rotKf(1.32F, -8.0F, 0.0F, -24.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.35F, -86.0F, 18.0F, -14.0F),
                    rotKf(0.55F, -96.0F, 22.0F, -18.0F),
                    rotKf(0.85F, -82.0F, 16.0F, -12.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("forepaw_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.35F, -18.0F, 0.0F, 14.0F),
                    rotKf(0.55F, -24.0F, 0.0F, 18.0F),
                    rotKf(0.85F, -16.0F, 0.0F, 12.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.35F, -6.0F, 0.0F, 0.0F),
                    rotKf(0.85F, -6.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("forepaw_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.35F, 6.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 6.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.35F, -48.0F, 0.0F, 0.0F),
                    rotKf(0.85F, -48.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hock_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.35F, 48.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 48.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.35F, -48.0F, 0.0F, 0.0F),
                    rotKf(0.85F, -48.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hock_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.35F, 48.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 48.0F, 0.0F, 0.0F),
                    rotKf(1.15F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.55F, 28.0F, 14.0F, 0.0F),
                    rotKf(1.15F, 6.0F, -24.0F, 0.0F),
                    rotKf(1.32F, 6.0F, 24.0F, 0.0F),
                    rotKf(1.8F, 0.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition groom_shake = GROOM_SHAKE;

    // 5. POUNCE_SWIPE (1.1s, Event ID 72): Predatory coil -> airborne pounce & wide forepaw hook-swipe
    public static final AnimationDefinition POUNCE_SWIPE = AnimationDefinition.Builder.withLength(1.1F)
            .addAnimation("root_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.24F, 0.0F, -1.2F, 0.6F),
                    posKf(0.48F, 0.0F, 4.6F, -1.0F),
                    posKf(0.76F, 0.0F, 2.0F, -0.5F),
                    posKf(1.1F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, 10.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -28.0F, -8.0F, -5.0F),
                    rotKf(0.76F, 14.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, -8.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 14.0F, 6.0F, 0.0F),
                    rotKf(0.76F, -8.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, -6.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 16.0F, 10.0F, -6.0F),
                    rotKf(0.76F, -6.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, -18.0F, 0.0F, 12.0F),
                    rotKf(0.48F, -30.0F, 0.0F, 18.0F),
                    rotKf(1.1F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, -18.0F, 0.0F, -12.0F),
                    rotKf(0.48F, -30.0F, 0.0F, -18.0F),
                    rotKf(1.1F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("cheek_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 0.0F, 18.0F, -10.0F),
                    rotKf(1.1F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("cheek_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 0.0F, -18.0F, 10.0F),
                    rotKf(1.1F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, 16.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -94.0F, -14.0F, 22.0F),
                    rotKf(0.76F, -28.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("forepaw_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, -14.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 18.0F, 0.0F, -14.0F),
                    rotKf(0.76F, 10.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, 16.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -64.0F, 10.0F, -12.0F),
                    rotKf(0.76F, -28.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("forepaw_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, -14.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 14.0F, 0.0F, 0.0F),
                    rotKf(0.76F, 10.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, -22.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 52.0F, 0.0F, 0.0F),
                    rotKf(0.76F, -20.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hock_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, 24.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -12.0F, 0.0F, 0.0F),
                    rotKf(0.76F, 18.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, -22.0F, 0.0F, 0.0F),
                    rotKf(0.48F, 44.0F, 0.0F, 0.0F),
                    rotKf(0.76F, -20.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hock_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, 24.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -10.0F, 0.0F, 0.0F),
                    rotKf(0.76F, 18.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, 12.0F, 0.0F, 0.0F),
                    rotKf(0.48F, -32.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 0.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition pounce_swipe = POUNCE_SWIPE;

    // 6. ALERT_HISS (1.4s, Event ID 73): Arched defensive recoil, pinned ears, flared cheek ruffs & raised swat paw
    public static final AnimationDefinition ALERT_HISS = AnimationDefinition.Builder.withLength(1.4F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.30F, 0.0F, -0.8F, 1.0F),
                    posKf(0.95F, 0.0F, -0.8F, 1.0F),
                    posKf(1.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.30F, 0.0F, 1.2F, -0.5F),
                    posKf(0.95F, 0.0F, 1.2F, -0.5F),
                    posKf(1.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.30F, -22.0F, -10.0F, 5.0F),
                    rotKf(0.95F, -20.0F, -8.0F, 5.0F),
                    rotKf(1.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.30F, 22.0F, 8.0F, 0.0F),
                    rotKf(0.95F, 20.0F, 6.0F, 0.0F),
                    rotKf(1.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.30F, 6.0F, 14.0F, -10.0F),
                    rotKf(0.55F, 4.0F, 16.0F, -12.0F),
                    rotKf(0.95F, 6.0F, 12.0F, -8.0F),
                    rotKf(1.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.30F, -46.0F, -16.0F, 44.0F),
                    rotKf(0.95F, -44.0F, -14.0F, 42.0F),
                    rotKf(1.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.30F, -46.0F, 16.0F, -44.0F),
                    rotKf(0.95F, -44.0F, 14.0F, -42.0F),
                    rotKf(1.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("cheek_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.30F, 0.0F, 26.0F, -14.0F),
                    rotKf(0.95F, 0.0F, 24.0F, -12.0F),
                    rotKf(1.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("cheek_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.30F, 0.0F, -26.0F, 14.0F),
                    rotKf(0.95F, 0.0F, -24.0F, 12.0F),
                    rotKf(1.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.30F, -84.0F, -14.0F, 20.0F),
                    rotKf(0.55F, -92.0F, -16.0F, 24.0F),
                    rotKf(0.95F, -80.0F, -12.0F, 18.0F),
                    rotKf(1.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("forepaw_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.30F, 14.0F, 0.0F, -12.0F),
                    rotKf(0.55F, 18.0F, 0.0F, -14.0F),
                    rotKf(0.95F, 12.0F, 0.0F, -10.0F),
                    rotKf(1.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.30F, -8.0F, 0.0F, -4.0F),
                    rotKf(0.95F, -8.0F, 0.0F, -4.0F),
                    rotKf(1.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("forepaw_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.30F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.95F, 8.0F, 0.0F, 0.0F),
                    rotKf(1.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.30F, -18.0F, 0.0F, 0.0F),
                    rotKf(0.95F, -18.0F, 0.0F, 0.0F),
                    rotKf(1.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hock_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.30F, 18.0F, 0.0F, 0.0F),
                    rotKf(0.95F, 18.0F, 0.0F, 0.0F),
                    rotKf(1.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.30F, -14.0F, 0.0F, 0.0F),
                    rotKf(0.95F, -14.0F, 0.0F, 0.0F),
                    rotKf(1.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("hock_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.30F, 14.0F, 0.0F, 0.0F),
                    rotKf(0.95F, 14.0F, 0.0F, 0.0F),
                    rotKf(1.4F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.30F, -38.0F, 0.0F, 0.0F),
                    rotKf(0.95F, -34.0F, 0.0F, 0.0F),
                    rotKf(1.4F, 0.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition alert_hiss = ALERT_HISS;

    // 7. DEATH (0.85s, Event ID 74): Grounded collapse onto flank resting flush on Y = 0
    public static final AnimationDefinition DEATH = AnimationDefinition.Builder.withLength(0.85F)
            .addAnimation("root_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(0.55F, -4.5F, 4.70F, 0.0F),
                    posKf(0.85F, -5.2F, 4.87F, 0.0F)
            ))
            .addAnimation("root_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.55F, 0.0F, 0.0F, 86.0F),
                    rotKf(0.85F, 0.0F, 0.0F, 90.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 6.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 8.0F, 0.0F, 0.0F)
            ))
            .addAnimation("cheek_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 0.0F, 14.0F, 22.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.85F, -14.0F, 0.0F, -14.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.85F, -18.0F, 0.0F, 10.0F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.85F, -18.0F, 0.0F, -4.0F)
            ))
            .addAnimation("forepaw_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 16.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 14.0F, 0.0F, -8.0F)
            ))
            .addAnimation("forepaw_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 12.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 20.0F, 0.0F, -4.0F)
            ))
            .addAnimation("hock_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 14.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.85F, -14.0F, 0.0F, -8.0F)
            ))
            .addAnimation("hock_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 18.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.85F, 18.0F, 0.0F, 0.0F)
            ))
            .build();
    public static final AnimationDefinition death = DEATH;
}
