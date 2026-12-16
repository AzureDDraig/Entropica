package ddraig.net.entropica.client.model;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/**
 * Keyframe animations for M1 — Astral Mirage Stalker ({@code entropica:astral_mirage_stalker}, Canonical Fauna 6).
 * Animates the sleek low-slung panther torso, stalking head/ears, digitigrade limbs, and counter-swaying
 * twin 3-jointed star-lantern whip-tails across {@link #IDLE}, {@link #WALK}, {@link #POUNCE}, and {@link #TAIL_SPIN}.
 */
public final class AstralMirageStalkerAnimations {

    private AstralMirageStalkerAnimations() {
    }

    private static Keyframe rotKf(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe posKf(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    public static final AnimationDefinition IDLE = createIdle();
    public static final AnimationDefinition WALK = createWalk();
    public static final AnimationDefinition POUNCE = createPounce();
    public static final AnimationDefinition TAIL_SPIN = createTailSpin();

    private static AnimationDefinition createIdle() {
        return AnimationDefinition.Builder.withLength(3.2F).looping()
                .addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                        posKf(0.0F, 0.0F, 0.0F, 0.0F),
                        posKf(0.8F, 0.0F, 0.25F, 0.0F),
                        posKf(1.6F, 0.0F, 0.0F, 0.0F),
                        posKf(2.4F, 0.0F, 0.25F, 0.0F),
                        posKf(3.2F, 0.0F, 0.0F, 0.0F)))
                .addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                        rotKf(1.6F, 1.6F, 0.0F, 0.0F),
                        rotKf(3.2F, 0.0F, 0.0F, 0.0F)))
                .addAnimation("neck_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                        rotKf(0.8F, -2.0F, -2.2F, 0.0F),
                        rotKf(1.6F, 0.0F, 0.0F, 0.0F),
                        rotKf(2.4F, -2.0F, 2.2F, 0.0F),
                        rotKf(3.2F, 0.0F, 0.0F, 0.0F)))
                .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                        rotKf(1.2F, 4.0F, -6.0F, -3.0F),
                        rotKf(2.2F, 0.0F, 0.0F, 0.0F),
                        rotKf(3.2F, 0.0F, 0.0F, 0.0F)))
                .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                        rotKf(1.8F, 4.0F, 6.0F, 3.0F),
                        rotKf(2.8F, 0.0F, 0.0F, 0.0F),
                        rotKf(3.2F, 0.0F, 0.0F, 0.0F)))
                // Hypnotic counter-swaying twin whip-tails!
                .addAnimation("tail_l1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 0.0F, -8.0F, 0.0F),
                        rotKf(1.6F, 4.0F, 10.0F, 0.0F),
                        rotKf(3.2F, 0.0F, -8.0F, 0.0F)))
                .addAnimation("tail_l2_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 0.0F, -12.0F, 0.0F),
                        rotKf(1.6F, -5.0F, 14.0F, 0.0F),
                        rotKf(3.2F, 0.0F, -12.0F, 0.0F)))
                .addAnimation("tail_l3_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 4.0F, -10.0F, 0.0F),
                        rotKf(1.6F, -4.0F, 12.0F, 0.0F),
                        rotKf(3.2F, 4.0F, -10.0F, 0.0F)))
                .addAnimation("tail_r1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 0.0F, 8.0F, 0.0F),
                        rotKf(1.6F, 4.0F, -10.0F, 0.0F),
                        rotKf(3.2F, 0.0F, 8.0F, 0.0F)))
                .addAnimation("tail_r2_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 0.0F, 12.0F, 0.0F),
                        rotKf(1.6F, -5.0F, -14.0F, 0.0F),
                        rotKf(3.2F, 0.0F, 12.0F, 0.0F)))
                .addAnimation("tail_r3_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 4.0F, 10.0F, 0.0F),
                        rotKf(1.6F, -4.0F, -12.0F, 0.0F),
                        rotKf(3.2F, 4.0F, 10.0F, 0.0F)))
                .build();
    }

    private static AnimationDefinition createWalk() {
        return AnimationDefinition.Builder.withLength(1.0F).looping()
                .addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                        posKf(0.0F, 0.0F, 0.0F, 0.0F),
                        posKf(0.25F, 0.0F, 0.45F, 0.0F),
                        posKf(0.50F, 0.0F, 0.0F, 0.0F),
                        posKf(0.75F, 0.0F, 0.45F, 0.0F),
                        posKf(1.0F, 0.0F, 0.0F, 0.0F)))
                .addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 1.5F, -2.5F, -1.5F),
                        rotKf(0.50F, 1.5F, 2.5F, 1.5F),
                        rotKf(1.0F, 1.5F, -2.5F, -1.5F)))
                .addAnimation("abdomen_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, -1.0F, 3.5F, 0.0F),
                        rotKf(0.50F, -1.0F, -3.5F, 0.0F),
                        rotKf(1.0F, -1.0F, 3.5F, 0.0F)))
                .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, -24.0F, 0.0F, 0.0F),
                        rotKf(0.25F, 0.0F, 0.0F, 0.0F),
                        rotKf(0.50F, 24.0F, 0.0F, 0.0F),
                        rotKf(0.75F, 4.0F, 0.0F, 0.0F),
                        rotKf(1.0F, -24.0F, 0.0F, 0.0F)))
                .addAnimation("forearm_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, -8.0F, 0.0F, 0.0F),
                        rotKf(0.50F, 12.0F, 0.0F, 0.0F),
                        rotKf(0.75F, -22.0F, 0.0F, 0.0F),
                        rotKf(1.0F, -8.0F, 0.0F, 0.0F)))
                .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 24.0F, 0.0F, 0.0F),
                        rotKf(0.25F, 4.0F, 0.0F, 0.0F),
                        rotKf(0.50F, -24.0F, 0.0F, 0.0F),
                        rotKf(0.75F, 0.0F, 0.0F, 0.0F),
                        rotKf(1.0F, 24.0F, 0.0F, 0.0F)))
                .addAnimation("forearm_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 12.0F, 0.0F, 0.0F),
                        rotKf(0.25F, -22.0F, 0.0F, 0.0F),
                        rotKf(0.50F, -8.0F, 0.0F, 0.0F),
                        rotKf(1.0F, 12.0F, 0.0F, 0.0F)))
                .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 22.0F, 0.0F, 0.0F),
                        rotKf(0.50F, -22.0F, 0.0F, 0.0F),
                        rotKf(1.0F, 22.0F, 0.0F, 0.0F)))
                .addAnimation("hock_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 10.0F, 0.0F, 0.0F),
                        rotKf(0.25F, 20.0F, 0.0F, 0.0F),
                        rotKf(0.50F, -8.0F, 0.0F, 0.0F),
                        rotKf(1.0F, 10.0F, 0.0F, 0.0F)))
                .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, -22.0F, 0.0F, 0.0F),
                        rotKf(0.50F, 22.0F, 0.0F, 0.0F),
                        rotKf(1.0F, -22.0F, 0.0F, 0.0F)))
                .addAnimation("hock_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, -8.0F, 0.0F, 0.0F),
                        rotKf(0.50F, 10.0F, 0.0F, 0.0F),
                        rotKf(0.75F, 20.0F, 0.0F, 0.0F),
                        rotKf(1.0F, -8.0F, 0.0F, 0.0F)))
                .addAnimation("tail_l1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 6.0F, -10.0F, 0.0F),
                        rotKf(0.50F, 10.0F, 8.0F, 0.0F),
                        rotKf(1.0F, 6.0F, -10.0F, 0.0F)))
                .addAnimation("tail_r1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 10.0F, -8.0F, 0.0F),
                        rotKf(0.50F, 6.0F, 10.0F, 0.0F),
                        rotKf(1.0F, 10.0F, -8.0F, 0.0F)))
                .build();
    }

    private static AnimationDefinition createPounce() {
        return AnimationDefinition.Builder.withLength(0.65F)
                .addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                        rotKf(0.18F, -18.0F, 0.0F, 0.0F),
                        rotKf(0.42F, 14.0F, 0.0F, 0.0F),
                        rotKf(0.65F, 0.0F, 0.0F, 0.0F)))
                .addAnimation("jaw_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                        rotKf(0.20F, 28.0F, 0.0F, 0.0F),
                        rotKf(0.42F, -2.0F, 0.0F, 0.0F),
                        rotKf(0.65F, 0.0F, 0.0F, 0.0F)))
                .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                        rotKf(0.22F, -52.0F, 8.0F, -10.0F),
                        rotKf(0.44F, 16.0F, 0.0F, 0.0F),
                        rotKf(0.65F, 0.0F, 0.0F, 0.0F)))
                .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                        rotKf(0.22F, -52.0F, -8.0F, 10.0F),
                        rotKf(0.44F, 16.0F, 0.0F, 0.0F),
                        rotKf(0.65F, 0.0F, 0.0F, 0.0F)))
                .addAnimation("tail_l1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                        rotKf(0.25F, 24.0F, -16.0F, 0.0F),
                        rotKf(0.65F, 0.0F, 0.0F, 0.0F)))
                .addAnimation("tail_r1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                        rotKf(0.25F, 24.0F, 16.0F, 0.0F),
                        rotKf(0.65F, 0.0F, 0.0F, 0.0F)))
                .build();
    }

    private static AnimationDefinition createTailSpin() {
        return AnimationDefinition.Builder.withLength(0.60F)
                .addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                        rotKf(0.25F, 0.0F, 180.0F, 0.0F),
                        rotKf(0.50F, 0.0F, 360.0F, 0.0F),
                        rotKf(0.60F, 0.0F, 360.0F, 0.0F)))
                .addAnimation("tail_l1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                        rotKf(0.25F, 18.0F, -48.0F, 0.0F),
                        rotKf(0.60F, 0.0F, 0.0F, 0.0F)))
                .addAnimation("tail_r1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                        rotKf(0.25F, 18.0F, 48.0F, 0.0F),
                        rotKf(0.60F, 0.0F, 0.0F, 0.0F)))
                .build();
    }
}
