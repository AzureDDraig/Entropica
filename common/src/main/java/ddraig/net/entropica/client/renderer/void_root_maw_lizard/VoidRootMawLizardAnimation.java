package ddraig.net.entropica.client.renderer.void_root_maw_lizard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/**
 * Blockbench keyframe animations for Fauna #30 — Void-Root Maw-Lizard (void_root_maw_lizard.bbmodel):
 * IDLE, WALK, ATTACK, BLINK_OUT, BLINK_IN, CLIMB_IDLE, CLIMB, CLIMB_DOWN, CLIMB_LEDGE, PETAL_FLARE.
 */
public final class VoidRootMawLizardAnimation {

    private VoidRootMawLizardAnimation() {}

    static Keyframe rotL(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }
    static Keyframe rotC(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }
    static Keyframe posL(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }
    static Keyframe posC(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }
    static Keyframe sclL(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }
    static Keyframe sclC(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    public static final AnimationDefinition IDLE = IdleAnimBuilder.create();
    public static final AnimationDefinition idle = IDLE;
    public static final AnimationDefinition WALK = WalkAnimBuilder.create();
    public static final AnimationDefinition walk = WALK;
    public static final AnimationDefinition ATTACK = AttackAnimBuilder.create();
    public static final AnimationDefinition attack = ATTACK;
    public static final AnimationDefinition BLINK_OUT = BlinkOutAnimBuilder.create();
    public static final AnimationDefinition blink_out = BLINK_OUT;
    public static final AnimationDefinition BLINK_IN = BlinkInAnimBuilder.create();
    public static final AnimationDefinition blink_in = BLINK_IN;
    public static final AnimationDefinition CLIMB_IDLE = ClimbIdleAnimBuilder.create();
    public static final AnimationDefinition climb_idle = CLIMB_IDLE;
    public static final AnimationDefinition CLIMB = ClimbAnimBuilder.create();
    public static final AnimationDefinition climb = CLIMB;
    public static final AnimationDefinition CLIMB_DOWN = ClimbDownAnimBuilder.create();
    public static final AnimationDefinition climb_down = CLIMB_DOWN;
    public static final AnimationDefinition CLIMB_LEDGE = ClimbLedgeAnimBuilder.create();
    public static final AnimationDefinition climb_ledge = CLIMB_LEDGE;
    public static final AnimationDefinition PETAL_FLARE = PetalFlareAnimBuilder.create();
    public static final AnimationDefinition petal_flare = PETAL_FLARE;

    private static final class IdleAnimBuilder {
        private static void ch_0(AnimationDefinition.Builder b) {
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_1(AnimationDefinition.Builder b) {
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                posL(0.0F, 0.0F, 0.0F, 0.0F),
                posL(0.02F, 0.0F, 0.022F, 0.0F),
                posL(0.78F, 0.0F, 0.138F, 0.0F),
                posL(1.12F, 0.0F, 0.1F, 0.0F),
                posL(1.52F, 0.0F, 0.025F, 0.0F),
                posL(1.8F, 0.0F, 0.039F, 0.0F),
                posL(2.3F, 0.0F, 0.134F, 0.0F),
                posL(2.58F, 0.0F, 0.125F, 0.0F),
                posL(3.1F, 0.0F, 0.026F, 0.0F),
                posL(3.18F, 0.0F, 0.022F, 0.0F),
                posL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_2_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.06F, 0.011F, -0.001F, 0.0F),
                rotL(0.1F, 0.03F, -0.004F, 0.0F),
                rotL(0.16F, 0.076F, -0.015F, 0.0F),
                rotL(0.22F, 0.14F, -0.038F, 0.0F),
                rotL(0.28F, 0.218F, -0.077F, 0.0F),
                rotL(0.34F, 0.307F, -0.133F, 0.0F),
                rotL(0.4F, 0.4F, -0.207F, 0.0F),
                rotL(0.46F, 0.493F, -0.299F, 0.0F),
                rotL(0.54F, 0.609F, -0.446F, 0.0F),
                rotL(0.6F, 0.683F, -0.57F, 0.0F),
                rotL(0.66F, 0.741F, -0.701F, 0.0F),
                rotL(0.7F, 0.77F, -0.789F, 0.0F),
                rotL(0.76F, 0.795F, -0.919F, 0.0F),
                rotL(0.82F, 0.799F, -1.038F, 0.0F),
                rotL(0.86F, 0.789F, -1.11F, 0.0F),
                rotL(0.9F, 0.77F, -1.172F, 0.0F),
                rotL(0.94F, 0.741F, -1.224F, 0.0F),
                rotL(0.98F, 0.704F, -1.263F, 0.0F),
                rotL(1.02F, 0.66F, -1.288F, 0.0F),
                rotL(1.04F, 0.635F, -1.296F, 0.0F),
                rotL(1.08F, 0.582F, -1.298F, 0.0F),
                rotL(1.12F, 0.524F, -1.285F, 0.0F),
                rotL(1.16F, 0.463F, -1.254F, 0.0F),
                rotL(1.2F, 0.4F, -1.207F, 0.0F),
                rotL(1.24F, 0.337F, -1.143F, 0.0F),
                rotL(1.28F, 0.276F, -1.063F, 0.0F),
                rotL(1.3F, 0.247F, -1.018F, 0.0F),
                rotL(1.34F, 0.191F, -0.915F, 0.0F),
                rotL(1.38F, 0.14F, -0.799F, 0.0F),
                rotL(1.42F, 0.096F, -0.671F, 0.0F),
                rotL(1.46F, 0.059F, -0.533F, 0.0F),
                rotL(1.5F, 0.03F, -0.386F, 0.0F),
                rotL(1.56F, 0.005F, -0.157F, 0.0F),
                rotL(1.62F, 0.001F, 0.078F, 0.0F),
                rotL(1.66F, 0.011F, 0.234F, 0.0F),
                rotL(1.7F, 0.03F, 0.386F, 0.0F),
                rotL(1.76F, 0.076F, 0.603F, 0.0F),
                rotL(1.82F, 0.14F, 0.799F, 0.0F),
                rotL(1.86F, 0.191F, 0.915F, 0.0F),
                rotL(1.9F, 0.247F, 1.018F, 0.0F),
                rotL(1.94F, 0.307F, 1.105F, 0.0F),
                rotL(1.98F, 0.369F, 1.177F, 0.0F),
                rotL(2.02F, 0.431F, 1.233F, 0.0F),
                rotL(2.06F, 0.493F, 1.272F, 0.0F),
                rotL(2.1F, 0.553F, 1.293F, 0.0F),
                rotL(2.14F, 0.609F, 1.299F, 0.0F),
                rotL(2.16F, 0.635F, 1.296F, 0.0F),
                rotL(2.2F, 0.683F, 1.277F, 0.0F),
                rotL(2.24F, 0.724F, 1.245F, 0.0F)
            ));
        }
        private static void ch_2_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.28F, 0.756F, 1.199F, 0.0F),
                rotL(2.34F, 0.789F, 1.11F, 0.0F),
                rotL(2.38F, 0.799F, 1.038F, 0.0F),
                rotL(2.42F, 0.799F, 0.96F, 0.0F),
                rotL(2.46F, 0.789F, 0.876F, 0.0F),
                rotL(2.5F, 0.77F, 0.789F, 0.0F),
                rotL(2.56F, 0.724F, 0.657F, 0.0F),
                rotL(2.62F, 0.66F, 0.528F, 0.0F),
                rotL(2.68F, 0.582F, 0.407F, 0.0F),
                rotL(2.74F, 0.493F, 0.299F, 0.0F),
                rotL(2.8F, 0.4F, 0.207F, 0.0F),
                rotL(2.86F, 0.307F, 0.133F, 0.0F),
                rotL(2.92F, 0.218F, 0.077F, 0.0F),
                rotL(2.98F, 0.14F, 0.038F, 0.0F),
                rotL(3.04F, 0.076F, 0.015F, 0.0F),
                rotL(3.1F, 0.03F, 0.004F, 0.0F),
                rotL(3.16F, 0.005F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_2(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(68);
            ch_2_p0(kfs);
            ch_2_p1(kfs);
            b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_3(AnimationDefinition.Builder b) {
            b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.POSITION,
                posL(0.0F, 0.0F, 0.0F, 0.0F),
                posL(0.32F, 0.0F, 0.048F, 0.0F),
                posL(0.66F, 0.0F, 0.13F, 0.0F),
                posL(0.9F, 0.0F, 0.135F, 0.0F),
                posL(1.52F, 0.0F, 0.003F, 0.0F),
                posL(1.76F, 0.0F, 0.013F, 0.0F),
                posL(2.26F, 0.0F, 0.13F, 0.0F),
                posL(2.5F, 0.0F, 0.135F, 0.0F),
                posL(3.12F, 0.0F, 0.003F, 0.0F),
                posL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_4_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.06F, -0.008F, -0.003F, 0.0F),
                rotL(0.14F, -0.044F, -0.01F, 0.0F),
                rotL(0.22F, -0.105F, -0.008F, 0.0F),
                rotL(0.28F, -0.164F, 0.009F, 0.0F),
                rotL(0.34F, -0.23F, 0.045F, 0.0F),
                rotL(0.38F, -0.276F, 0.081F, 0.0F),
                rotL(0.42F, -0.324F, 0.128F, 0.0F),
                rotL(0.46F, -0.37F, 0.187F, 0.0F),
                rotL(0.5F, -0.415F, 0.257F, 0.0F),
                rotL(0.56F, -0.476F, 0.385F, 0.0F),
                rotL(0.62F, -0.528F, 0.537F, 0.0F),
                rotL(0.68F, -0.567F, 0.71F, 0.0F),
                rotL(0.74F, -0.592F, 0.899F, 0.0F),
                rotL(0.8F, -0.6F, 1.097F, 0.0F),
                rotL(0.86F, -0.592F, 1.296F, 0.0F),
                rotL(0.94F, -0.556F, 1.549F, 0.0F),
                rotL(0.98F, -0.528F, 1.665F, 0.0F),
                rotL(1.02F, -0.495F, 1.769F, 0.0F),
                rotL(1.06F, -0.457F, 1.861F, 0.0F),
                rotL(1.1F, -0.415F, 1.937F, 0.0F),
                rotL(1.14F, -0.37F, 1.996F, 0.0F),
                rotL(1.18F, -0.324F, 2.035F, 0.0F),
                rotL(1.2F, -0.3F, 2.048F, 0.0F),
                rotL(1.22F, -0.276F, 2.055F, 0.0F),
                rotL(1.26F, -0.23F, 2.053F, 0.0F),
                rotL(1.3F, -0.185F, 2.029F, 0.0F),
                rotL(1.32F, -0.164F, 2.009F, 0.0F),
                rotL(1.34F, -0.143F, 1.983F, 0.0F),
                rotL(1.38F, -0.105F, 1.915F, 0.0F),
                rotL(1.42F, -0.072F, 1.826F, 0.0F),
                rotL(1.46F, -0.044F, 1.716F, 0.0F),
                rotL(1.5F, -0.023F, 1.588F, 0.0F),
                rotL(1.54F, -0.008F, 1.443F, 0.0F),
                rotL(1.58F, -0.001F, 1.283F, 0.0F),
                rotL(1.62F, -0.001F, 1.111F, 0.0F),
                rotL(1.7F, -0.023F, 0.74F, 0.0F),
                rotL(1.76F, -0.057F, 0.451F, 0.0F),
                rotL(1.86F, -0.143F, -0.025F, 0.0F),
                rotL(1.9F, -0.185F, -0.204F, 0.0F),
                rotL(1.94F, -0.23F, -0.372F, 0.0F),
                rotL(1.98F, -0.276F, -0.528F, 0.0F),
                rotL(2.02F, -0.324F, -0.669F, 0.0F),
                rotL(2.06F, -0.37F, -0.794F, 0.0F),
                rotL(2.1F, -0.415F, -0.901F, 0.0F),
                rotL(2.14F, -0.457F, -0.989F, 0.0F),
                rotL(2.16F, -0.476F, -1.026F, 0.0F),
                rotL(2.2F, -0.512F, -1.084F, 0.0F),
                rotL(2.22F, -0.528F, -1.106F, 0.0F),
                rotL(2.26F, -0.556F, -1.136F, 0.0F)
            ));
        }
        private static void ch_4_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.3F, -0.577F, -1.146F, 0.0F),
                rotL(2.34F, -0.592F, -1.139F, 0.0F),
                rotL(2.38F, -0.599F, -1.115F, 0.0F),
                rotL(2.42F, -0.599F, -1.076F, 0.0F),
                rotL(2.48F, -0.585F, -0.993F, 0.0F),
                rotL(2.54F, -0.556F, -0.888F, 0.0F),
                rotL(2.62F, -0.495F, -0.725F, 0.0F),
                rotL(2.78F, -0.324F, -0.389F, 0.0F),
                rotL(2.86F, -0.23F, -0.247F, 0.0F),
                rotL(2.92F, -0.164F, -0.16F, 0.0F),
                rotL(2.96F, -0.124F, -0.112F, 0.0F),
                rotL(3.02F, -0.072F, -0.058F, 0.0F),
                rotL(3.08F, -0.033F, -0.023F, 0.0F),
                rotL(3.14F, -0.008F, -0.005F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_4(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(65);
            ch_4_p0(kfs);
            ch_4_p1(kfs);
            b.addAnimation("mid_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_5_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.06F, -0.006F, -0.008F, 0.0F),
                rotL(0.14F, -0.029F, -0.037F, 0.0F),
                rotL(0.24F, -0.082F, -0.082F, 0.0F),
                rotL(0.3F, -0.123F, -0.101F, 0.0F),
                rotL(0.36F, -0.169F, -0.104F, 0.0F),
                rotL(0.4F, -0.2F, -0.094F, 0.0F),
                rotL(0.44F, -0.231F, -0.071F, 0.0F),
                rotL(0.48F, -0.262F, -0.036F, 0.0F),
                rotL(0.52F, -0.291F, 0.015F, 0.0F),
                rotL(0.56F, -0.318F, 0.081F, 0.0F),
                rotL(0.6F, -0.341F, 0.164F, 0.0F),
                rotL(0.64F, -0.362F, 0.263F, 0.0F),
                rotL(0.68F, -0.378F, 0.378F, 0.0F),
                rotL(0.72F, -0.39F, 0.509F, 0.0F),
                rotL(0.76F, -0.398F, 0.653F, 0.0F),
                rotL(0.8F, -0.4F, 0.81F, 0.0F),
                rotL(0.86F, -0.394F, 1.065F, 0.0F),
                rotL(0.94F, -0.371F, 1.427F, 0.0F),
                rotL(1.04F, -0.318F, 1.883F, 0.0F),
                rotL(1.1F, -0.277F, 2.139F, 0.0F),
                rotL(1.14F, -0.247F, 2.296F, 0.0F),
                rotL(1.16F, -0.231F, 2.369F, 0.0F),
                rotL(1.2F, -0.2F, 2.502F, 0.0F),
                rotL(1.22F, -0.184F, 2.562F, 0.0F),
                rotL(1.26F, -0.153F, 2.665F, 0.0F),
                rotL(1.28F, -0.138F, 2.709F, 0.0F),
                rotL(1.3F, -0.123F, 2.747F, 0.0F),
                rotL(1.34F, -0.096F, 2.804F, 0.0F),
                rotL(1.38F, -0.07F, 2.835F, 0.0F),
                rotL(1.4F, -0.059F, 2.84F, 0.0F),
                rotL(1.42F, -0.048F, 2.839F, 0.0F),
                rotL(1.44F, -0.038F, 2.831F, 0.0F),
                rotL(1.46F, -0.029F, 2.816F, 0.0F),
                rotL(1.48F, -0.022F, 2.794F, 0.0F),
                rotL(1.5F, -0.015F, 2.765F, 0.0F),
                rotL(1.52F, -0.01F, 2.73F, 0.0F),
                rotL(1.54F, -0.006F, 2.688F, 0.0F),
                rotL(1.56F, -0.002F, 2.64F, 0.0F),
                rotL(1.58F, -0.001F, 2.585F, 0.0F),
                rotL(1.62F, -0.001F, 2.458F, 0.0F),
                rotL(1.64F, -0.002F, 2.386F, 0.0F),
                rotL(1.68F, -0.01F, 2.226F, 0.0F),
                rotL(1.72F, -0.022F, 2.048F, 0.0F),
                rotL(1.78F, -0.048F, 1.752F, 0.0F),
                rotL(1.86F, -0.096F, 1.321F, 0.0F),
                rotL(1.98F, -0.184F, 0.653F, 0.0F),
                rotL(2.02F, -0.216F, 0.439F, 0.0F),
                rotL(2.06F, -0.247F, 0.235F, 0.0F),
                rotL(2.1F, -0.277F, 0.043F, 0.0F)
            ));
        }
        private static void ch_5_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.14F, -0.304F, -0.135F, 0.0F),
                rotL(2.16F, -0.318F, -0.217F, 0.0F),
                rotL(2.2F, -0.341F, -0.367F, 0.0F),
                rotL(2.22F, -0.352F, -0.435F, 0.0F),
                rotL(2.26F, -0.371F, -0.556F, 0.0F),
                rotL(2.28F, -0.378F, -0.609F, 0.0F),
                rotL(2.3F, -0.385F, -0.656F, 0.0F),
                rotL(2.34F, -0.394F, -0.734F, 0.0F),
                rotL(2.36F, -0.398F, -0.765F, 0.0F),
                rotL(2.4F, -0.4F, -0.81F, 0.0F),
                rotL(2.42F, -0.399F, -0.826F, 0.0F),
                rotL(2.44F, -0.398F, -0.836F, 0.0F),
                rotL(2.48F, -0.39F, -0.842F, 0.0F),
                rotL(2.52F, -0.378F, -0.83F, 0.0F),
                rotL(2.56F, -0.362F, -0.802F, 0.0F),
                rotL(2.6F, -0.341F, -0.76F, 0.0F),
                rotL(2.66F, -0.304F, -0.677F, 0.0F),
                rotL(2.9F, -0.123F, -0.253F, 0.0F),
                rotL(2.98F, -0.07F, -0.136F, 0.0F),
                rotL(3.04F, -0.038F, -0.071F, 0.0F),
                rotL(3.08F, -0.022F, -0.039F, 0.0F),
                rotL(3.14F, -0.006F, -0.009F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_5(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(73);
            ch_5_p0(kfs);
            ch_5_p1(kfs);
            b.addAnimation("pelvis_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_6_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.04F, 0.009F, 0.0F, 0.0F),
                rotL(0.08F, 0.037F, -0.003F, 0.0F),
                rotL(0.1F, 0.057F, -0.007F, 0.0F),
                rotL(0.14F, 0.111F, -0.018F, 0.0F),
                rotL(0.16F, 0.143F, -0.026F, 0.0F),
                rotL(0.2F, 0.22F, -0.051F, 0.0F),
                rotL(0.24F, 0.309F, -0.087F, 0.0F),
                rotL(0.28F, 0.41F, -0.135F, 0.0F),
                rotL(0.32F, 0.518F, -0.196F, 0.0F),
                rotL(0.36F, 0.633F, -0.272F, 0.0F),
                rotL(0.4F, 0.75F, -0.362F, 0.0F),
                rotL(0.44F, 0.867F, -0.466F, 0.0F),
                rotL(0.48F, 0.982F, -0.584F, 0.0F),
                rotL(0.52F, 1.09F, -0.712F, 0.0F),
                rotL(0.56F, 1.191F, -0.851F, 0.0F),
                rotL(0.6F, 1.28F, -0.998F, 0.0F),
                rotL(0.64F, 1.357F, -1.15F, 0.0F),
                rotL(0.68F, 1.418F, -1.304F, 0.0F),
                rotL(0.7F, 1.443F, -1.382F, 0.0F),
                rotL(0.74F, 1.479F, -1.534F, 0.0F),
                rotL(0.78F, 1.498F, -1.68F, 0.0F),
                rotL(0.82F, 1.498F, -1.817F, 0.0F),
                rotL(0.86F, 1.479F, -1.942F, 0.0F),
                rotL(0.9F, 1.443F, -2.051F, 0.0F),
                rotL(0.92F, 1.418F, -2.099F, 0.0F),
                rotL(0.96F, 1.357F, -2.179F, 0.0F),
                rotL(1.0F, 1.28F, -2.236F, 0.0F),
                rotL(1.02F, 1.237F, -2.255F, 0.0F),
                rotL(1.04F, 1.191F, -2.267F, 0.0F),
                rotL(1.06F, 1.142F, -2.273F, 0.0F),
                rotL(1.08F, 1.09F, -2.272F, 0.0F),
                rotL(1.1F, 1.037F, -2.263F, 0.0F),
                rotL(1.12F, 0.982F, -2.248F, 0.0F),
                rotL(1.14F, 0.925F, -2.225F, 0.0F),
                rotL(1.16F, 0.867F, -2.195F, 0.0F),
                rotL(1.18F, 0.809F, -2.157F, 0.0F),
                rotL(1.2F, 0.75F, -2.112F, 0.0F),
                rotL(1.22F, 0.691F, -2.06F, 0.0F),
                rotL(1.24F, 0.633F, -2.001F, 0.0F),
                rotL(1.26F, 0.575F, -1.934F, 0.0F),
                rotL(1.28F, 0.518F, -1.861F, 0.0F),
                rotL(1.3F, 0.463F, -1.781F, 0.0F),
                rotL(1.32F, 0.41F, -1.694F, 0.0F),
                rotL(1.34F, 0.358F, -1.601F, 0.0F),
                rotL(1.36F, 0.309F, -1.502F, 0.0F),
                rotL(1.38F, 0.263F, -1.398F, 0.0F),
                rotL(1.42F, 0.18F, -1.174F, 0.0F),
                rotL(1.44F, 0.143F, -1.055F, 0.0F),
                rotL(1.48F, 0.082F, -0.806F, 0.0F)
            ));
        }
        private static void ch_6_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.52F, 0.037F, -0.544F, 0.0F),
                rotL(1.56F, 0.009F, -0.274F, 0.0F),
                rotL(1.6F, 0.0F, 0.0F, 0.0F),
                rotL(1.62F, 0.002F, 0.137F, 0.0F),
                rotL(1.66F, 0.021F, 0.41F, 0.0F),
                rotL(1.7F, 0.057F, 0.676F, 0.0F),
                rotL(1.74F, 0.111F, 0.932F, 0.0F),
                rotL(1.76F, 0.143F, 1.055F, 0.0F),
                rotL(1.8F, 0.22F, 1.288F, 0.0F),
                rotL(1.82F, 0.263F, 1.398F, 0.0F),
                rotL(1.84F, 0.309F, 1.502F, 0.0F),
                rotL(1.86F, 0.358F, 1.601F, 0.0F),
                rotL(1.88F, 0.41F, 1.694F, 0.0F),
                rotL(1.9F, 0.463F, 1.781F, 0.0F),
                rotL(1.92F, 0.518F, 1.861F, 0.0F),
                rotL(1.94F, 0.575F, 1.934F, 0.0F),
                rotL(1.96F, 0.633F, 2.001F, 0.0F),
                rotL(1.98F, 0.691F, 2.06F, 0.0F),
                rotL(2.0F, 0.75F, 2.112F, 0.0F),
                rotL(2.02F, 0.809F, 2.157F, 0.0F),
                rotL(2.04F, 0.867F, 2.195F, 0.0F),
                rotL(2.06F, 0.925F, 2.225F, 0.0F),
                rotL(2.08F, 0.982F, 2.248F, 0.0F),
                rotL(2.1F, 1.037F, 2.263F, 0.0F),
                rotL(2.12F, 1.09F, 2.272F, 0.0F),
                rotL(2.14F, 1.142F, 2.273F, 0.0F),
                rotL(2.16F, 1.191F, 2.267F, 0.0F),
                rotL(2.18F, 1.237F, 2.255F, 0.0F),
                rotL(2.2F, 1.28F, 2.236F, 0.0F),
                rotL(2.24F, 1.357F, 2.179F, 0.0F),
                rotL(2.28F, 1.418F, 2.099F, 0.0F),
                rotL(2.32F, 1.463F, 1.999F, 0.0F),
                rotL(2.36F, 1.491F, 1.881F, 0.0F),
                rotL(2.4F, 1.5F, 1.75F, 0.0F),
                rotL(2.44F, 1.491F, 1.608F, 0.0F),
                rotL(2.48F, 1.463F, 1.458F, 0.0F),
                rotL(2.52F, 1.418F, 1.304F, 0.0F),
                rotL(2.56F, 1.357F, 1.15F, 0.0F),
                rotL(2.6F, 1.28F, 0.998F, 0.0F),
                rotL(2.64F, 1.191F, 0.851F, 0.0F),
                rotL(2.68F, 1.09F, 0.712F, 0.0F),
                rotL(2.74F, 0.925F, 0.523F, 0.0F),
                rotL(2.78F, 0.809F, 0.413F, 0.0F),
                rotL(2.8F, 0.75F, 0.362F, 0.0F),
                rotL(2.84F, 0.633F, 0.272F, 0.0F),
                rotL(2.88F, 0.518F, 0.196F, 0.0F),
                rotL(2.92F, 0.41F, 0.135F, 0.0F),
                rotL(2.96F, 0.309F, 0.087F, 0.0F),
                rotL(3.0F, 0.22F, 0.051F, 0.0F),
                rotL(3.04F, 0.143F, 0.026F, 0.0F)
            ));
        }
        private static void ch_6_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(3.08F, 0.082F, 0.011F, 0.0F),
                rotL(3.12F, 0.037F, 0.003F, 0.0F),
                rotL(3.16F, 0.009F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_6(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(104);
            ch_6_p0(kfs);
            ch_6_p1(kfs);
            ch_6_p2(kfs);
            b.addAnimation("neck_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_7_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.06F, 0.002F, -0.002F, 0.003F),
                rotL(0.1F, 0.007F, -0.009F, 0.015F),
                rotL(0.14F, 0.02F, -0.025F, 0.039F),
                rotL(0.18F, 0.04F, -0.053F, 0.08F),
                rotL(0.22F, 0.07F, -0.096F, 0.14F),
                rotL(0.24F, 0.088F, -0.124F, 0.176F),
                rotL(0.26F, 0.109F, -0.156F, 0.217F),
                rotL(0.28F, 0.131F, -0.192F, 0.263F),
                rotL(0.32F, 0.182F, -0.281F, 0.363F),
                rotL(0.34F, 0.209F, -0.332F, 0.418F),
                rotL(0.38F, 0.265F, -0.451F, 0.53F),
                rotL(0.4F, 0.293F, -0.518F, 0.586F),
                rotL(0.44F, 0.346F, -0.666F, 0.692F),
                rotL(0.46F, 0.37F, -0.748F, 0.741F),
                rotL(0.48F, 0.392F, -0.834F, 0.784F),
                rotL(0.5F, 0.411F, -0.924F, 0.821F),
                rotL(0.52F, 0.425F, -1.018F, 0.851F),
                rotL(0.54F, 0.436F, -1.115F, 0.872F),
                rotL(0.56F, 0.442F, -1.216F, 0.883F),
                rotL(0.58F, 0.442F, -1.32F, 0.884F),
                rotL(0.6F, 0.437F, -1.426F, 0.873F),
                rotL(0.62F, 0.425F, -1.534F, 0.849F),
                rotL(0.64F, 0.406F, -1.643F, 0.812F),
                rotL(0.66F, 0.381F, -1.753F, 0.761F),
                rotL(0.68F, 0.348F, -1.863F, 0.696F),
                rotL(0.7F, 0.308F, -1.974F, 0.616F),
                rotL(0.72F, 0.261F, -2.083F, 0.521F),
                rotL(0.74F, 0.206F, -2.191F, 0.412F),
                rotL(0.76F, 0.144F, -2.297F, 0.288F),
                rotL(0.78F, 0.075F, -2.4F, 0.151F),
                rotL(0.8F, 0.0F, -2.5F, 0.0F),
                rotL(0.82F, -0.082F, -2.596F, -0.163F),
                rotL(0.84F, -0.169F, -2.688F, -0.337F),
                rotL(0.86F, -0.261F, -2.774F, -0.522F),
                rotL(0.88F, -0.357F, -2.855F, -0.715F),
                rotL(0.9F, -0.457F, -2.93F, -0.915F),
                rotL(0.92F, -0.56F, -2.998F, -1.12F),
                rotL(0.94F, -0.664F, -3.059F, -1.329F),
                rotL(0.96F, -0.769F, -3.112F, -1.539F),
                rotL(0.98F, -0.874F, -3.157F, -1.748F),
                rotL(1.0F, -0.978F, -3.194F, -1.955F),
                rotL(1.02F, -1.079F, -3.221F, -2.158F),
                rotL(1.04F, -1.176F, -3.239F, -2.353F),
                rotL(1.06F, -1.269F, -3.247F, -2.539F),
                rotL(1.08F, -1.357F, -3.245F, -2.713F),
                rotL(1.1F, -1.437F, -3.234F, -2.874F),
                rotL(1.12F, -1.51F, -3.211F, -3.02F),
                rotL(1.14F, -1.574F, -3.179F, -3.149F),
                rotL(1.16F, -1.629F, -3.136F, -3.258F)
            ));
        }
        private static void ch_7_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.18F, -1.674F, -3.082F, -3.347F),
                rotL(1.2F, -1.707F, -3.018F, -3.414F),
                rotL(1.22F, -1.729F, -2.943F, -3.458F),
                rotL(1.24F, -1.739F, -2.858F, -3.477F),
                rotL(1.26F, -1.736F, -2.763F, -3.472F),
                rotL(1.28F, -1.72F, -2.658F, -3.441F),
                rotL(1.3F, -1.692F, -2.544F, -3.384F),
                rotL(1.32F, -1.651F, -2.42F, -3.301F),
                rotL(1.34F, -1.597F, -2.287F, -3.193F),
                rotL(1.36F, -1.53F, -2.146F, -3.06F),
                rotL(1.38F, -1.451F, -1.997F, -2.902F),
                rotL(1.4F, -1.36F, -1.841F, -2.721F),
                rotL(1.42F, -1.259F, -1.677F, -2.518F),
                rotL(1.44F, -1.147F, -1.507F, -2.294F),
                rotL(1.46F, -1.025F, -1.332F, -2.051F),
                rotL(1.48F, -0.895F, -1.151F, -1.791F),
                rotL(1.5F, -0.758F, -0.966F, -1.516F),
                rotL(1.52F, -0.614F, -0.777F, -1.228F),
                rotL(1.54F, -0.465F, -0.586F, -0.931F),
                rotL(1.58F, -0.157F, -0.196F, -0.314F),
                rotL(1.64F, 0.312F, 0.392F, 0.625F),
                rotL(1.66F, 0.465F, 0.586F, 0.931F),
                rotL(1.68F, 0.614F, 0.777F, 1.228F),
                rotL(1.7F, 0.758F, 0.966F, 1.516F),
                rotL(1.72F, 0.895F, 1.151F, 1.791F),
                rotL(1.74F, 1.025F, 1.332F, 2.051F),
                rotL(1.76F, 1.147F, 1.507F, 2.294F),
                rotL(1.78F, 1.259F, 1.677F, 2.518F),
                rotL(1.8F, 1.36F, 1.841F, 2.721F),
                rotL(1.82F, 1.451F, 1.997F, 2.902F),
                rotL(1.84F, 1.53F, 2.146F, 3.06F),
                rotL(1.86F, 1.597F, 2.287F, 3.193F),
                rotL(1.88F, 1.651F, 2.42F, 3.301F),
                rotL(1.9F, 1.692F, 2.544F, 3.384F),
                rotL(1.92F, 1.72F, 2.658F, 3.441F),
                rotL(1.94F, 1.736F, 2.763F, 3.472F),
                rotL(1.96F, 1.739F, 2.858F, 3.477F),
                rotL(1.98F, 1.729F, 2.943F, 3.458F),
                rotL(2.0F, 1.707F, 3.018F, 3.414F),
                rotL(2.02F, 1.674F, 3.082F, 3.347F),
                rotL(2.04F, 1.629F, 3.136F, 3.258F),
                rotL(2.06F, 1.574F, 3.179F, 3.149F),
                rotL(2.08F, 1.51F, 3.211F, 3.02F),
                rotL(2.1F, 1.437F, 3.234F, 2.874F),
                rotL(2.12F, 1.357F, 3.245F, 2.713F),
                rotL(2.14F, 1.269F, 3.247F, 2.539F),
                rotL(2.16F, 1.176F, 3.239F, 2.353F),
                rotL(2.18F, 1.079F, 3.221F, 2.158F),
                rotL(2.2F, 0.978F, 3.194F, 1.955F),
                rotL(2.22F, 0.874F, 3.157F, 1.748F)
            ));
        }
        private static void ch_7_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.24F, 0.769F, 3.112F, 1.539F),
                rotL(2.26F, 0.664F, 3.059F, 1.329F),
                rotL(2.28F, 0.56F, 2.998F, 1.12F),
                rotL(2.3F, 0.457F, 2.93F, 0.915F),
                rotL(2.32F, 0.357F, 2.855F, 0.715F),
                rotL(2.34F, 0.261F, 2.774F, 0.522F),
                rotL(2.36F, 0.169F, 2.688F, 0.337F),
                rotL(2.38F, 0.082F, 2.596F, 0.163F),
                rotL(2.4F, 0.0F, 2.5F, 0.0F),
                rotL(2.42F, -0.075F, 2.4F, -0.151F),
                rotL(2.44F, -0.144F, 2.297F, -0.288F),
                rotL(2.46F, -0.206F, 2.191F, -0.412F),
                rotL(2.48F, -0.261F, 2.083F, -0.521F),
                rotL(2.5F, -0.308F, 1.974F, -0.616F),
                rotL(2.52F, -0.348F, 1.863F, -0.696F),
                rotL(2.54F, -0.381F, 1.753F, -0.761F),
                rotL(2.56F, -0.406F, 1.643F, -0.812F),
                rotL(2.58F, -0.425F, 1.534F, -0.849F),
                rotL(2.6F, -0.437F, 1.426F, -0.873F),
                rotL(2.62F, -0.442F, 1.32F, -0.884F),
                rotL(2.64F, -0.442F, 1.216F, -0.883F),
                rotL(2.66F, -0.436F, 1.115F, -0.872F),
                rotL(2.68F, -0.425F, 1.018F, -0.851F),
                rotL(2.7F, -0.411F, 0.924F, -0.821F),
                rotL(2.72F, -0.392F, 0.834F, -0.784F),
                rotL(2.74F, -0.37F, 0.748F, -0.741F),
                rotL(2.76F, -0.346F, 0.666F, -0.692F),
                rotL(2.8F, -0.293F, 0.518F, -0.586F),
                rotL(2.82F, -0.265F, 0.451F, -0.53F),
                rotL(2.84F, -0.237F, 0.389F, -0.473F),
                rotL(2.86F, -0.209F, 0.332F, -0.418F),
                rotL(2.9F, -0.156F, 0.234F, -0.311F),
                rotL(2.92F, -0.131F, 0.192F, -0.263F),
                rotL(2.94F, -0.109F, 0.156F, -0.217F),
                rotL(2.96F, -0.088F, 0.124F, -0.176F),
                rotL(2.98F, -0.07F, 0.096F, -0.14F),
                rotL(3.02F, -0.04F, 0.053F, -0.08F),
                rotL(3.06F, -0.02F, 0.025F, -0.039F),
                rotL(3.1F, -0.007F, 0.009F, -0.015F),
                rotL(3.14F, -0.002F, 0.002F, -0.003F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_7(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(141);
            ch_7_p0(kfs);
            ch_7_p1(kfs);
            ch_7_p2(kfs);
            b.addAnimation("head_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_8_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.023F, 0.0F, 0.0F),
                rotL(0.04F, -0.093F, 0.0F, 0.0F),
                rotL(0.06F, -0.21F, 0.0F, 0.0F),
                rotL(0.08F, -0.374F, 0.0F, 0.0F),
                rotL(0.1F, -0.584F, 0.0F, 0.0F),
                rotL(0.12F, -0.839F, 0.0F, 0.0F),
                rotL(0.14F, -1.138F, 0.0F, 0.0F),
                rotL(0.16F, -1.479F, 0.0F, 0.0F),
                rotL(0.18F, -1.861F, 0.0F, 0.0F),
                rotL(0.2F, -2.279F, 0.0F, 0.0F),
                rotL(0.22F, -2.731F, 0.0F, 0.0F),
                rotL(0.24F, -3.214F, 0.0F, 0.0F),
                rotL(0.26F, -3.724F, 0.0F, 0.0F),
                rotL(0.28F, -4.257F, 0.0F, 0.0F),
                rotL(0.3F, -4.808F, 0.0F, 0.0F),
                rotL(0.32F, -5.373F, 0.0F, 0.0F),
                rotL(0.38F, -7.102F, 0.0F, 0.0F),
                rotL(0.4F, -7.673F, 0.0F, 0.0F),
                rotL(0.42F, -8.234F, 0.0F, 0.0F),
                rotL(0.44F, -8.779F, 0.0F, 0.0F),
                rotL(0.46F, -9.305F, 0.0F, 0.0F),
                rotL(0.48F, -9.807F, 0.0F, 0.0F),
                rotL(0.5F, -10.281F, 0.0F, 0.0F),
                rotL(0.52F, -10.724F, 0.0F, 0.0F),
                rotL(0.54F, -11.132F, 0.0F, 0.0F),
                rotL(0.56F, -11.503F, 0.0F, 0.0F),
                rotL(0.58F, -11.836F, 0.0F, 0.0F),
                rotL(0.6F, -12.127F, 0.0F, 0.0F),
                rotL(0.62F, -12.376F, 0.0F, 0.0F),
                rotL(0.64F, -12.582F, 0.0F, 0.0F),
                rotL(0.66F, -12.746F, 0.0F, 0.0F),
                rotL(0.68F, -12.866F, 0.0F, 0.0F),
                rotL(0.7F, -12.945F, 0.0F, 0.0F),
                rotL(0.72F, -12.982F, 0.0F, 0.0F),
                rotL(0.74F, -12.979F, 0.0F, 0.0F),
                rotL(0.76F, -12.938F, 0.0F, 0.0F),
                rotL(0.78F, -12.861F, 0.0F, 0.0F),
                rotL(0.8F, -12.75F, 0.0F, 0.0F),
                rotL(0.82F, -12.607F, 0.0F, 0.0F),
                rotL(0.84F, -12.434F, 0.0F, 0.0F),
                rotL(0.86F, -12.233F, 0.0F, 0.0F),
                rotL(0.88F, -12.008F, 0.0F, 0.0F),
                rotL(0.9F, -11.759F, 0.0F, 0.0F),
                rotL(0.92F, -11.489F, 0.0F, 0.0F),
                rotL(0.94F, -11.199F, 0.0F, 0.0F),
                rotL(0.96F, -10.892F, 0.0F, 0.0F),
                rotL(0.98F, -10.569F, 0.0F, 0.0F),
                rotL(1.0F, -10.23F, 0.0F, 0.0F),
                rotL(1.02F, -9.877F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.04F, -9.51F, 0.0F, 0.0F),
                rotL(1.06F, -9.13F, 0.0F, 0.0F),
                rotL(1.08F, -8.736F, 0.0F, 0.0F),
                rotL(1.1F, -8.33F, 0.0F, 0.0F),
                rotL(1.12F, -7.91F, 0.0F, 0.0F),
                rotL(1.14F, -7.477F, 0.0F, 0.0F),
                rotL(1.16F, -7.03F, 0.0F, 0.0F),
                rotL(1.18F, -6.569F, 0.0F, 0.0F),
                rotL(1.2F, -6.095F, 0.0F, 0.0F),
                rotL(1.22F, -5.606F, 0.0F, 0.0F),
                rotL(1.24F, -5.104F, 0.0F, 0.0F),
                rotL(1.26F, -4.588F, 0.0F, 0.0F),
                rotL(1.28F, -4.06F, 0.0F, 0.0F),
                rotL(1.3F, -3.521F, 0.0F, 0.0F),
                rotL(1.32F, -2.971F, 0.0F, 0.0F),
                rotL(1.34F, -2.414F, 0.0F, 0.0F),
                rotL(1.42F, -0.154F, 0.0F, 0.0F),
                rotL(1.44F, 0.401F, 0.0F, 0.0F),
                rotL(1.46F, 0.945F, 0.0F, 0.0F),
                rotL(1.48F, 1.472F, 0.0F, 0.0F),
                rotL(1.5F, 1.977F, 0.0F, 0.0F),
                rotL(1.52F, 2.456F, 0.0F, 0.0F),
                rotL(1.54F, 2.903F, 0.0F, 0.0F),
                rotL(1.56F, 3.313F, 0.0F, 0.0F),
                rotL(1.58F, 3.68F, 0.0F, 0.0F),
                rotL(1.6F, 4.0F, 0.0F, 0.0F),
                rotL(1.62F, 4.268F, 0.0F, 0.0F),
                rotL(1.64F, 4.478F, 0.0F, 0.0F),
                rotL(1.66F, 4.627F, 0.0F, 0.0F),
                rotL(1.68F, 4.712F, 0.0F, 0.0F),
                rotL(1.7F, 4.728F, 0.0F, 0.0F),
                rotL(1.72F, 4.674F, 0.0F, 0.0F),
                rotL(1.74F, 4.547F, 0.0F, 0.0F),
                rotL(1.76F, 4.347F, 0.0F, 0.0F),
                rotL(1.78F, 4.073F, 0.0F, 0.0F),
                rotL(1.8F, 3.726F, 0.0F, 0.0F),
                rotL(1.82F, 3.307F, 0.0F, 0.0F),
                rotL(1.84F, 2.819F, 0.0F, 0.0F),
                rotL(1.86F, 2.264F, 0.0F, 0.0F),
                rotL(1.88F, 1.646F, 0.0F, 0.0F),
                rotL(1.9F, 0.97F, 0.0F, 0.0F),
                rotL(1.92F, 0.241F, 0.0F, 0.0F),
                rotL(1.94F, -0.535F, 0.0F, 0.0F),
                rotL(1.96F, -1.351F, 0.0F, 0.0F),
                rotL(1.98F, -2.201F, 0.0F, 0.0F),
                rotL(2.0F, -3.077F, 0.0F, 0.0F),
                rotL(2.02F, -3.971F, 0.0F, 0.0F),
                rotL(2.06F, -5.782F, 0.0F, 0.0F),
                rotL(2.08F, -6.683F, 0.0F, 0.0F),
                rotL(2.1F, -7.571F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.12F, -8.438F, 0.0F, 0.0F),
                rotL(2.14F, -9.276F, 0.0F, 0.0F),
                rotL(2.16F, -10.079F, 0.0F, 0.0F),
                rotL(2.18F, -10.84F, 0.0F, 0.0F),
                rotL(2.2F, -11.553F, 0.0F, 0.0F),
                rotL(2.22F, -12.213F, 0.0F, 0.0F),
                rotL(2.24F, -12.816F, 0.0F, 0.0F),
                rotL(2.26F, -13.357F, 0.0F, 0.0F),
                rotL(2.28F, -13.834F, 0.0F, 0.0F),
                rotL(2.3F, -14.243F, 0.0F, 0.0F),
                rotL(2.32F, -14.584F, 0.0F, 0.0F),
                rotL(2.34F, -14.854F, 0.0F, 0.0F),
                rotL(2.36F, -15.055F, 0.0F, 0.0F),
                rotL(2.38F, -15.187F, 0.0F, 0.0F),
                rotL(2.4F, -15.25F, 0.0F, 0.0F),
                rotL(2.42F, -15.246F, 0.0F, 0.0F),
                rotL(2.44F, -15.179F, 0.0F, 0.0F),
                rotL(2.46F, -15.049F, 0.0F, 0.0F),
                rotL(2.48F, -14.861F, 0.0F, 0.0F),
                rotL(2.5F, -14.618F, 0.0F, 0.0F),
                rotL(2.52F, -14.324F, 0.0F, 0.0F),
                rotL(2.54F, -13.982F, 0.0F, 0.0F),
                rotL(2.56F, -13.598F, 0.0F, 0.0F),
                rotL(2.58F, -13.175F, 0.0F, 0.0F),
                rotL(2.6F, -12.718F, 0.0F, 0.0F),
                rotL(2.62F, -12.23F, 0.0F, 0.0F),
                rotL(2.64F, -11.717F, 0.0F, 0.0F),
                rotL(2.66F, -11.182F, 0.0F, 0.0F),
                rotL(2.68F, -10.63F, 0.0F, 0.0F),
                rotL(2.7F, -10.064F, 0.0F, 0.0F),
                rotL(2.72F, -9.488F, 0.0F, 0.0F),
                rotL(2.8F, -7.155F, 0.0F, 0.0F),
                rotL(2.82F, -6.58F, 0.0F, 0.0F),
                rotL(2.84F, -6.014F, 0.0F, 0.0F),
                rotL(2.86F, -5.459F, 0.0F, 0.0F),
                rotL(2.88F, -4.919F, 0.0F, 0.0F),
                rotL(2.9F, -4.395F, 0.0F, 0.0F),
                rotL(2.92F, -3.89F, 0.0F, 0.0F),
                rotL(2.94F, -3.406F, 0.0F, 0.0F),
                rotL(2.96F, -2.945F, 0.0F, 0.0F),
                rotL(2.98F, -2.51F, 0.0F, 0.0F),
                rotL(3.0F, -2.103F, 0.0F, 0.0F),
                rotL(3.02F, -1.726F, 0.0F, 0.0F),
                rotL(3.04F, -1.38F, 0.0F, 0.0F),
                rotL(3.06F, -1.069F, 0.0F, 0.0F),
                rotL(3.08F, -0.794F, 0.0F, 0.0F),
                rotL(3.1F, -0.557F, 0.0F, 0.0F),
                rotL(3.12F, -0.36F, 0.0F, 0.0F),
                rotL(3.14F, -0.204F, 0.0F, 0.0F),
                rotL(3.16F, -0.091F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8_p3(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(3.18F, -0.023F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(152);
            ch_8_p0(kfs);
            ch_8_p1(kfs);
            ch_8_p2(kfs);
            ch_8_p3(kfs);
            b.addAnimation("jaw_ul_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_9_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.023F, 0.0F, 0.0F),
                rotL(0.04F, -0.091F, 0.0F, 0.0F),
                rotL(0.06F, -0.204F, 0.0F, 0.0F),
                rotL(0.08F, -0.36F, 0.0F, 0.0F),
                rotL(0.1F, -0.557F, 0.0F, 0.0F),
                rotL(0.12F, -0.794F, 0.0F, 0.0F),
                rotL(0.14F, -1.069F, 0.0F, 0.0F),
                rotL(0.16F, -1.38F, 0.0F, 0.0F),
                rotL(0.18F, -1.726F, 0.0F, 0.0F),
                rotL(0.2F, -2.103F, 0.0F, 0.0F),
                rotL(0.22F, -2.51F, 0.0F, 0.0F),
                rotL(0.24F, -2.945F, 0.0F, 0.0F),
                rotL(0.26F, -3.406F, 0.0F, 0.0F),
                rotL(0.28F, -3.89F, 0.0F, 0.0F),
                rotL(0.3F, -4.395F, 0.0F, 0.0F),
                rotL(0.32F, -4.919F, 0.0F, 0.0F),
                rotL(0.34F, -5.459F, 0.0F, 0.0F),
                rotL(0.36F, -6.014F, 0.0F, 0.0F),
                rotL(0.38F, -6.58F, 0.0F, 0.0F),
                rotL(0.4F, -7.155F, 0.0F, 0.0F),
                rotL(0.48F, -9.488F, 0.0F, 0.0F),
                rotL(0.5F, -10.064F, 0.0F, 0.0F),
                rotL(0.52F, -10.63F, 0.0F, 0.0F),
                rotL(0.54F, -11.182F, 0.0F, 0.0F),
                rotL(0.56F, -11.717F, 0.0F, 0.0F),
                rotL(0.58F, -12.23F, 0.0F, 0.0F),
                rotL(0.6F, -12.718F, 0.0F, 0.0F),
                rotL(0.62F, -13.175F, 0.0F, 0.0F),
                rotL(0.64F, -13.598F, 0.0F, 0.0F),
                rotL(0.66F, -13.982F, 0.0F, 0.0F),
                rotL(0.68F, -14.324F, 0.0F, 0.0F),
                rotL(0.7F, -14.618F, 0.0F, 0.0F),
                rotL(0.72F, -14.861F, 0.0F, 0.0F),
                rotL(0.74F, -15.049F, 0.0F, 0.0F),
                rotL(0.76F, -15.179F, 0.0F, 0.0F),
                rotL(0.78F, -15.246F, 0.0F, 0.0F),
                rotL(0.8F, -15.25F, 0.0F, 0.0F),
                rotL(0.82F, -15.187F, 0.0F, 0.0F),
                rotL(0.84F, -15.055F, 0.0F, 0.0F),
                rotL(0.86F, -14.854F, 0.0F, 0.0F),
                rotL(0.88F, -14.584F, 0.0F, 0.0F),
                rotL(0.9F, -14.243F, 0.0F, 0.0F),
                rotL(0.92F, -13.834F, 0.0F, 0.0F),
                rotL(0.94F, -13.357F, 0.0F, 0.0F),
                rotL(0.96F, -12.816F, 0.0F, 0.0F),
                rotL(0.98F, -12.213F, 0.0F, 0.0F),
                rotL(1.0F, -11.553F, 0.0F, 0.0F),
                rotL(1.02F, -10.84F, 0.0F, 0.0F),
                rotL(1.04F, -10.079F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.06F, -9.276F, 0.0F, 0.0F),
                rotL(1.08F, -8.438F, 0.0F, 0.0F),
                rotL(1.1F, -7.571F, 0.0F, 0.0F),
                rotL(1.12F, -6.683F, 0.0F, 0.0F),
                rotL(1.14F, -5.782F, 0.0F, 0.0F),
                rotL(1.18F, -3.971F, 0.0F, 0.0F),
                rotL(1.2F, -3.077F, 0.0F, 0.0F),
                rotL(1.22F, -2.201F, 0.0F, 0.0F),
                rotL(1.24F, -1.351F, 0.0F, 0.0F),
                rotL(1.26F, -0.535F, 0.0F, 0.0F),
                rotL(1.28F, 0.241F, 0.0F, 0.0F),
                rotL(1.3F, 0.97F, 0.0F, 0.0F),
                rotL(1.32F, 1.646F, 0.0F, 0.0F),
                rotL(1.34F, 2.264F, 0.0F, 0.0F),
                rotL(1.36F, 2.819F, 0.0F, 0.0F),
                rotL(1.38F, 3.307F, 0.0F, 0.0F),
                rotL(1.4F, 3.726F, 0.0F, 0.0F),
                rotL(1.42F, 4.073F, 0.0F, 0.0F),
                rotL(1.44F, 4.347F, 0.0F, 0.0F),
                rotL(1.46F, 4.547F, 0.0F, 0.0F),
                rotL(1.48F, 4.674F, 0.0F, 0.0F),
                rotL(1.5F, 4.728F, 0.0F, 0.0F),
                rotL(1.52F, 4.712F, 0.0F, 0.0F),
                rotL(1.54F, 4.627F, 0.0F, 0.0F),
                rotL(1.56F, 4.478F, 0.0F, 0.0F),
                rotL(1.58F, 4.268F, 0.0F, 0.0F),
                rotL(1.6F, 4.0F, 0.0F, 0.0F),
                rotL(1.62F, 3.68F, 0.0F, 0.0F),
                rotL(1.64F, 3.313F, 0.0F, 0.0F),
                rotL(1.66F, 2.903F, 0.0F, 0.0F),
                rotL(1.68F, 2.456F, 0.0F, 0.0F),
                rotL(1.7F, 1.977F, 0.0F, 0.0F),
                rotL(1.72F, 1.472F, 0.0F, 0.0F),
                rotL(1.74F, 0.945F, 0.0F, 0.0F),
                rotL(1.76F, 0.401F, 0.0F, 0.0F),
                rotL(1.78F, -0.154F, 0.0F, 0.0F),
                rotL(1.86F, -2.414F, 0.0F, 0.0F),
                rotL(1.88F, -2.971F, 0.0F, 0.0F),
                rotL(1.9F, -3.521F, 0.0F, 0.0F),
                rotL(1.92F, -4.06F, 0.0F, 0.0F),
                rotL(1.94F, -4.588F, 0.0F, 0.0F),
                rotL(1.96F, -5.104F, 0.0F, 0.0F),
                rotL(1.98F, -5.606F, 0.0F, 0.0F),
                rotL(2.0F, -6.095F, 0.0F, 0.0F),
                rotL(2.02F, -6.569F, 0.0F, 0.0F),
                rotL(2.04F, -7.03F, 0.0F, 0.0F),
                rotL(2.06F, -7.477F, 0.0F, 0.0F),
                rotL(2.08F, -7.91F, 0.0F, 0.0F),
                rotL(2.1F, -8.33F, 0.0F, 0.0F),
                rotL(2.12F, -8.736F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.14F, -9.13F, 0.0F, 0.0F),
                rotL(2.16F, -9.51F, 0.0F, 0.0F),
                rotL(2.18F, -9.877F, 0.0F, 0.0F),
                rotL(2.2F, -10.23F, 0.0F, 0.0F),
                rotL(2.22F, -10.569F, 0.0F, 0.0F),
                rotL(2.24F, -10.892F, 0.0F, 0.0F),
                rotL(2.26F, -11.199F, 0.0F, 0.0F),
                rotL(2.28F, -11.489F, 0.0F, 0.0F),
                rotL(2.3F, -11.759F, 0.0F, 0.0F),
                rotL(2.32F, -12.008F, 0.0F, 0.0F),
                rotL(2.34F, -12.233F, 0.0F, 0.0F),
                rotL(2.36F, -12.434F, 0.0F, 0.0F),
                rotL(2.38F, -12.607F, 0.0F, 0.0F),
                rotL(2.4F, -12.75F, 0.0F, 0.0F),
                rotL(2.42F, -12.861F, 0.0F, 0.0F),
                rotL(2.44F, -12.938F, 0.0F, 0.0F),
                rotL(2.46F, -12.979F, 0.0F, 0.0F),
                rotL(2.48F, -12.982F, 0.0F, 0.0F),
                rotL(2.5F, -12.945F, 0.0F, 0.0F),
                rotL(2.52F, -12.866F, 0.0F, 0.0F),
                rotL(2.54F, -12.746F, 0.0F, 0.0F),
                rotL(2.56F, -12.582F, 0.0F, 0.0F),
                rotL(2.58F, -12.376F, 0.0F, 0.0F),
                rotL(2.6F, -12.127F, 0.0F, 0.0F),
                rotL(2.62F, -11.836F, 0.0F, 0.0F),
                rotL(2.64F, -11.503F, 0.0F, 0.0F),
                rotL(2.66F, -11.132F, 0.0F, 0.0F),
                rotL(2.68F, -10.724F, 0.0F, 0.0F),
                rotL(2.7F, -10.281F, 0.0F, 0.0F),
                rotL(2.72F, -9.807F, 0.0F, 0.0F),
                rotL(2.74F, -9.305F, 0.0F, 0.0F),
                rotL(2.76F, -8.779F, 0.0F, 0.0F),
                rotL(2.78F, -8.234F, 0.0F, 0.0F),
                rotL(2.8F, -7.673F, 0.0F, 0.0F),
                rotL(2.82F, -7.102F, 0.0F, 0.0F),
                rotL(2.88F, -5.373F, 0.0F, 0.0F),
                rotL(2.9F, -4.808F, 0.0F, 0.0F),
                rotL(2.92F, -4.257F, 0.0F, 0.0F),
                rotL(2.94F, -3.724F, 0.0F, 0.0F),
                rotL(2.96F, -3.214F, 0.0F, 0.0F),
                rotL(2.98F, -2.731F, 0.0F, 0.0F),
                rotL(3.0F, -2.279F, 0.0F, 0.0F),
                rotL(3.02F, -1.861F, 0.0F, 0.0F),
                rotL(3.04F, -1.479F, 0.0F, 0.0F),
                rotL(3.06F, -1.138F, 0.0F, 0.0F),
                rotL(3.08F, -0.839F, 0.0F, 0.0F),
                rotL(3.1F, -0.584F, 0.0F, 0.0F),
                rotL(3.12F, -0.374F, 0.0F, 0.0F),
                rotL(3.14F, -0.21F, 0.0F, 0.0F),
                rotL(3.16F, -0.093F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9_p3(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(3.18F, -0.023F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(152);
            ch_9_p0(kfs);
            ch_9_p1(kfs);
            ch_9_p2(kfs);
            ch_9_p3(kfs);
            b.addAnimation("jaw_ur_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_10_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.024F, 0.0F, 0.0F),
                rotL(0.04F, -0.096F, 0.0F, 0.0F),
                rotL(0.06F, -0.215F, 0.0F, 0.0F),
                rotL(0.08F, -0.381F, 0.0F, 0.0F),
                rotL(0.1F, -0.591F, 0.0F, 0.0F),
                rotL(0.12F, -0.843F, 0.0F, 0.0F),
                rotL(0.14F, -1.136F, 0.0F, 0.0F),
                rotL(0.16F, -1.466F, 0.0F, 0.0F),
                rotL(0.18F, -1.831F, 0.0F, 0.0F),
                rotL(0.2F, -2.227F, 0.0F, 0.0F),
                rotL(0.22F, -2.652F, 0.0F, 0.0F),
                rotL(0.24F, -3.101F, 0.0F, 0.0F),
                rotL(0.26F, -3.571F, 0.0F, 0.0F),
                rotL(0.28F, -4.059F, 0.0F, 0.0F),
                rotL(0.3F, -4.56F, 0.0F, 0.0F),
                rotL(0.32F, -5.072F, 0.0F, 0.0F),
                rotL(0.4F, -7.155F, 0.0F, 0.0F),
                rotL(0.42F, -7.67F, 0.0F, 0.0F),
                rotL(0.44F, -8.177F, 0.0F, 0.0F),
                rotL(0.46F, -8.673F, 0.0F, 0.0F),
                rotL(0.48F, -9.158F, 0.0F, 0.0F),
                rotL(0.5F, -9.628F, 0.0F, 0.0F),
                rotL(0.52F, -10.082F, 0.0F, 0.0F),
                rotL(0.54F, -10.519F, 0.0F, 0.0F),
                rotL(0.56F, -10.936F, 0.0F, 0.0F),
                rotL(0.58F, -11.334F, 0.0F, 0.0F),
                rotL(0.6F, -11.709F, 0.0F, 0.0F),
                rotL(0.62F, -12.062F, 0.0F, 0.0F),
                rotL(0.64F, -12.391F, 0.0F, 0.0F),
                rotL(0.66F, -12.695F, 0.0F, 0.0F),
                rotL(0.68F, -12.973F, 0.0F, 0.0F),
                rotL(0.7F, -13.222F, 0.0F, 0.0F),
                rotL(0.72F, -13.443F, 0.0F, 0.0F),
                rotL(0.74F, -13.632F, 0.0F, 0.0F),
                rotL(0.76F, -13.79F, 0.0F, 0.0F),
                rotL(0.78F, -13.913F, 0.0F, 0.0F),
                rotL(0.8F, -14.0F, 0.0F, 0.0F),
                rotL(0.82F, -14.05F, 0.0F, 0.0F),
                rotL(0.84F, -14.059F, 0.0F, 0.0F),
                rotL(0.86F, -14.027F, 0.0F, 0.0F),
                rotL(0.88F, -13.952F, 0.0F, 0.0F),
                rotL(0.9F, -13.831F, 0.0F, 0.0F),
                rotL(0.92F, -13.662F, 0.0F, 0.0F),
                rotL(0.94F, -13.445F, 0.0F, 0.0F),
                rotL(0.96F, -13.178F, 0.0F, 0.0F),
                rotL(0.98F, -12.859F, 0.0F, 0.0F),
                rotL(1.0F, -12.488F, 0.0F, 0.0F),
                rotL(1.02F, -12.065F, 0.0F, 0.0F),
                rotL(1.04F, -11.589F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.06F, -11.062F, 0.0F, 0.0F),
                rotL(1.08F, -10.484F, 0.0F, 0.0F),
                rotL(1.1F, -9.857F, 0.0F, 0.0F),
                rotL(1.12F, -9.184F, 0.0F, 0.0F),
                rotL(1.14F, -8.467F, 0.0F, 0.0F),
                rotL(1.16F, -7.711F, 0.0F, 0.0F),
                rotL(1.18F, -6.918F, 0.0F, 0.0F),
                rotL(1.2F, -6.095F, 0.0F, 0.0F),
                rotL(1.22F, -5.246F, 0.0F, 0.0F),
                rotL(1.24F, -4.377F, 0.0F, 0.0F),
                rotL(1.26F, -3.496F, 0.0F, 0.0F),
                rotL(1.3F, -1.722F, 0.0F, 0.0F),
                rotL(1.32F, -0.844F, 0.0F, 0.0F),
                rotL(1.34F, 0.017F, 0.0F, 0.0F),
                rotL(1.36F, 0.854F, 0.0F, 0.0F),
                rotL(1.38F, 1.659F, 0.0F, 0.0F),
                rotL(1.4F, 2.425F, 0.0F, 0.0F),
                rotL(1.42F, 3.143F, 0.0F, 0.0F),
                rotL(1.44F, 3.808F, 0.0F, 0.0F),
                rotL(1.46F, 4.411F, 0.0F, 0.0F),
                rotL(1.48F, 4.948F, 0.0F, 0.0F),
                rotL(1.5F, 5.411F, 0.0F, 0.0F),
                rotL(1.52F, 5.798F, 0.0F, 0.0F),
                rotL(1.54F, 6.102F, 0.0F, 0.0F),
                rotL(1.56F, 6.323F, 0.0F, 0.0F),
                rotL(1.58F, 6.456F, 0.0F, 0.0F),
                rotL(1.6F, 6.5F, 0.0F, 0.0F),
                rotL(1.62F, 6.456F, 0.0F, 0.0F),
                rotL(1.64F, 6.323F, 0.0F, 0.0F),
                rotL(1.66F, 6.102F, 0.0F, 0.0F),
                rotL(1.68F, 5.798F, 0.0F, 0.0F),
                rotL(1.7F, 5.411F, 0.0F, 0.0F),
                rotL(1.72F, 4.948F, 0.0F, 0.0F),
                rotL(1.74F, 4.411F, 0.0F, 0.0F),
                rotL(1.76F, 3.808F, 0.0F, 0.0F),
                rotL(1.78F, 3.143F, 0.0F, 0.0F),
                rotL(1.8F, 2.425F, 0.0F, 0.0F),
                rotL(1.82F, 1.659F, 0.0F, 0.0F),
                rotL(1.84F, 0.854F, 0.0F, 0.0F),
                rotL(1.86F, 0.017F, 0.0F, 0.0F),
                rotL(1.88F, -0.844F, 0.0F, 0.0F),
                rotL(1.9F, -1.722F, 0.0F, 0.0F),
                rotL(1.94F, -3.496F, 0.0F, 0.0F),
                rotL(1.96F, -4.377F, 0.0F, 0.0F),
                rotL(1.98F, -5.246F, 0.0F, 0.0F),
                rotL(2.0F, -6.095F, 0.0F, 0.0F),
                rotL(2.02F, -6.918F, 0.0F, 0.0F),
                rotL(2.04F, -7.711F, 0.0F, 0.0F),
                rotL(2.06F, -8.467F, 0.0F, 0.0F),
                rotL(2.08F, -9.184F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.1F, -9.857F, 0.0F, 0.0F),
                rotL(2.12F, -10.484F, 0.0F, 0.0F),
                rotL(2.14F, -11.062F, 0.0F, 0.0F),
                rotL(2.16F, -11.589F, 0.0F, 0.0F),
                rotL(2.18F, -12.065F, 0.0F, 0.0F),
                rotL(2.2F, -12.488F, 0.0F, 0.0F),
                rotL(2.22F, -12.859F, 0.0F, 0.0F),
                rotL(2.24F, -13.178F, 0.0F, 0.0F),
                rotL(2.26F, -13.445F, 0.0F, 0.0F),
                rotL(2.28F, -13.662F, 0.0F, 0.0F),
                rotL(2.3F, -13.831F, 0.0F, 0.0F),
                rotL(2.32F, -13.952F, 0.0F, 0.0F),
                rotL(2.34F, -14.027F, 0.0F, 0.0F),
                rotL(2.36F, -14.059F, 0.0F, 0.0F),
                rotL(2.38F, -14.05F, 0.0F, 0.0F),
                rotL(2.4F, -14.0F, 0.0F, 0.0F),
                rotL(2.42F, -13.913F, 0.0F, 0.0F),
                rotL(2.44F, -13.79F, 0.0F, 0.0F),
                rotL(2.46F, -13.632F, 0.0F, 0.0F),
                rotL(2.48F, -13.443F, 0.0F, 0.0F),
                rotL(2.5F, -13.222F, 0.0F, 0.0F),
                rotL(2.52F, -12.973F, 0.0F, 0.0F),
                rotL(2.54F, -12.695F, 0.0F, 0.0F),
                rotL(2.56F, -12.391F, 0.0F, 0.0F),
                rotL(2.58F, -12.062F, 0.0F, 0.0F),
                rotL(2.6F, -11.709F, 0.0F, 0.0F),
                rotL(2.62F, -11.334F, 0.0F, 0.0F),
                rotL(2.64F, -10.936F, 0.0F, 0.0F),
                rotL(2.66F, -10.519F, 0.0F, 0.0F),
                rotL(2.68F, -10.082F, 0.0F, 0.0F),
                rotL(2.7F, -9.628F, 0.0F, 0.0F),
                rotL(2.72F, -9.158F, 0.0F, 0.0F),
                rotL(2.74F, -8.673F, 0.0F, 0.0F),
                rotL(2.76F, -8.177F, 0.0F, 0.0F),
                rotL(2.78F, -7.67F, 0.0F, 0.0F),
                rotL(2.8F, -7.155F, 0.0F, 0.0F),
                rotL(2.88F, -5.072F, 0.0F, 0.0F),
                rotL(2.9F, -4.56F, 0.0F, 0.0F),
                rotL(2.92F, -4.059F, 0.0F, 0.0F),
                rotL(2.94F, -3.571F, 0.0F, 0.0F),
                rotL(2.96F, -3.101F, 0.0F, 0.0F),
                rotL(2.98F, -2.652F, 0.0F, 0.0F),
                rotL(3.0F, -2.227F, 0.0F, 0.0F),
                rotL(3.02F, -1.831F, 0.0F, 0.0F),
                rotL(3.04F, -1.466F, 0.0F, 0.0F),
                rotL(3.06F, -1.136F, 0.0F, 0.0F),
                rotL(3.08F, -0.843F, 0.0F, 0.0F),
                rotL(3.1F, -0.591F, 0.0F, 0.0F),
                rotL(3.12F, -0.381F, 0.0F, 0.0F),
                rotL(3.14F, -0.215F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10_p3(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(3.16F, -0.096F, 0.0F, 0.0F),
                rotL(3.18F, -0.024F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(153);
            ch_10_p0(kfs);
            ch_10_p1(kfs);
            ch_10_p2(kfs);
            ch_10_p3(kfs);
            b.addAnimation("jaw_dl_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_11_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.022F, 0.0F, 0.0F),
                rotL(0.04F, -0.089F, 0.0F, 0.0F),
                rotL(0.06F, -0.199F, 0.0F, 0.0F),
                rotL(0.08F, -0.353F, 0.0F, 0.0F),
                rotL(0.1F, -0.551F, 0.0F, 0.0F),
                rotL(0.12F, -0.79F, 0.0F, 0.0F),
                rotL(0.14F, -1.072F, 0.0F, 0.0F),
                rotL(0.16F, -1.394F, 0.0F, 0.0F),
                rotL(0.18F, -1.755F, 0.0F, 0.0F),
                rotL(0.2F, -2.154F, 0.0F, 0.0F),
                rotL(0.22F, -2.59F, 0.0F, 0.0F),
                rotL(0.24F, -3.058F, 0.0F, 0.0F),
                rotL(0.26F, -3.559F, 0.0F, 0.0F),
                rotL(0.28F, -4.088F, 0.0F, 0.0F),
                rotL(0.3F, -4.643F, 0.0F, 0.0F),
                rotL(0.32F, -5.22F, 0.0F, 0.0F),
                rotL(0.34F, -5.815F, 0.0F, 0.0F),
                rotL(0.36F, -6.426F, 0.0F, 0.0F),
                rotL(0.38F, -7.047F, 0.0F, 0.0F),
                rotL(0.42F, -8.301F, 0.0F, 0.0F),
                rotL(0.44F, -8.924F, 0.0F, 0.0F),
                rotL(0.46F, -9.538F, 0.0F, 0.0F),
                rotL(0.48F, -10.138F, 0.0F, 0.0F),
                rotL(0.5F, -10.717F, 0.0F, 0.0F),
                rotL(0.52F, -11.272F, 0.0F, 0.0F),
                rotL(0.54F, -11.796F, 0.0F, 0.0F),
                rotL(0.56F, -12.284F, 0.0F, 0.0F),
                rotL(0.58F, -12.732F, 0.0F, 0.0F),
                rotL(0.6F, -13.135F, 0.0F, 0.0F),
                rotL(0.62F, -13.489F, 0.0F, 0.0F),
                rotL(0.64F, -13.789F, 0.0F, 0.0F),
                rotL(0.66F, -14.033F, 0.0F, 0.0F),
                rotL(0.68F, -14.217F, 0.0F, 0.0F),
                rotL(0.7F, -14.34F, 0.0F, 0.0F),
                rotL(0.72F, -14.4F, 0.0F, 0.0F),
                rotL(0.74F, -14.396F, 0.0F, 0.0F),
                rotL(0.76F, -14.327F, 0.0F, 0.0F),
                rotL(0.78F, -14.195F, 0.0F, 0.0F),
                rotL(0.8F, -14.0F, 0.0F, 0.0F),
                rotL(0.82F, -13.744F, 0.0F, 0.0F),
                rotL(0.84F, -13.43F, 0.0F, 0.0F),
                rotL(0.86F, -13.06F, 0.0F, 0.0F),
                rotL(0.88F, -12.639F, 0.0F, 0.0F),
                rotL(0.9F, -12.171F, 0.0F, 0.0F),
                rotL(0.92F, -11.66F, 0.0F, 0.0F),
                rotL(0.94F, -11.111F, 0.0F, 0.0F),
                rotL(0.96F, -10.53F, 0.0F, 0.0F),
                rotL(0.98F, -9.923F, 0.0F, 0.0F),
                rotL(1.0F, -9.295F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.02F, -8.652F, 0.0F, 0.0F),
                rotL(1.08F, -6.69F, 0.0F, 0.0F),
                rotL(1.1F, -6.043F, 0.0F, 0.0F),
                rotL(1.12F, -5.409F, 0.0F, 0.0F),
                rotL(1.14F, -4.791F, 0.0F, 0.0F),
                rotL(1.16F, -4.195F, 0.0F, 0.0F),
                rotL(1.18F, -3.622F, 0.0F, 0.0F),
                rotL(1.2F, -3.077F, 0.0F, 0.0F),
                rotL(1.22F, -2.562F, 0.0F, 0.0F),
                rotL(1.24F, -2.078F, 0.0F, 0.0F),
                rotL(1.26F, -1.628F, 0.0F, 0.0F),
                rotL(1.28F, -1.211F, 0.0F, 0.0F),
                rotL(1.3F, -0.829F, 0.0F, 0.0F),
                rotL(1.32F, -0.481F, 0.0F, 0.0F),
                rotL(1.34F, -0.167F, 0.0F, 0.0F),
                rotL(1.36F, 0.115F, 0.0F, 0.0F),
                rotL(1.38F, 0.364F, 0.0F, 0.0F),
                rotL(1.4F, 0.584F, 0.0F, 0.0F),
                rotL(1.42F, 0.776F, 0.0F, 0.0F),
                rotL(1.44F, 0.941F, 0.0F, 0.0F),
                rotL(1.46F, 1.081F, 0.0F, 0.0F),
                rotL(1.48F, 1.198F, 0.0F, 0.0F),
                rotL(1.5F, 1.294F, 0.0F, 0.0F),
                rotL(1.52F, 1.37F, 0.0F, 0.0F),
                rotL(1.54F, 1.428F, 0.0F, 0.0F),
                rotL(1.56F, 1.468F, 0.0F, 0.0F),
                rotL(1.58F, 1.492F, 0.0F, 0.0F),
                rotL(1.6F, 1.5F, 0.0F, 0.0F),
                rotL(1.62F, 1.492F, 0.0F, 0.0F),
                rotL(1.64F, 1.468F, 0.0F, 0.0F),
                rotL(1.66F, 1.428F, 0.0F, 0.0F),
                rotL(1.68F, 1.37F, 0.0F, 0.0F),
                rotL(1.7F, 1.294F, 0.0F, 0.0F),
                rotL(1.72F, 1.198F, 0.0F, 0.0F),
                rotL(1.74F, 1.081F, 0.0F, 0.0F),
                rotL(1.76F, 0.941F, 0.0F, 0.0F),
                rotL(1.78F, 0.776F, 0.0F, 0.0F),
                rotL(1.8F, 0.584F, 0.0F, 0.0F),
                rotL(1.82F, 0.364F, 0.0F, 0.0F),
                rotL(1.84F, 0.115F, 0.0F, 0.0F),
                rotL(1.86F, -0.167F, 0.0F, 0.0F),
                rotL(1.88F, -0.481F, 0.0F, 0.0F),
                rotL(1.9F, -0.829F, 0.0F, 0.0F),
                rotL(1.92F, -1.211F, 0.0F, 0.0F),
                rotL(1.94F, -1.628F, 0.0F, 0.0F),
                rotL(1.96F, -2.078F, 0.0F, 0.0F),
                rotL(1.98F, -2.562F, 0.0F, 0.0F),
                rotL(2.0F, -3.077F, 0.0F, 0.0F),
                rotL(2.02F, -3.622F, 0.0F, 0.0F),
                rotL(2.04F, -4.195F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.06F, -4.791F, 0.0F, 0.0F),
                rotL(2.08F, -5.409F, 0.0F, 0.0F),
                rotL(2.1F, -6.043F, 0.0F, 0.0F),
                rotL(2.12F, -6.69F, 0.0F, 0.0F),
                rotL(2.18F, -8.652F, 0.0F, 0.0F),
                rotL(2.2F, -9.295F, 0.0F, 0.0F),
                rotL(2.22F, -9.923F, 0.0F, 0.0F),
                rotL(2.24F, -10.53F, 0.0F, 0.0F),
                rotL(2.26F, -11.111F, 0.0F, 0.0F),
                rotL(2.28F, -11.66F, 0.0F, 0.0F),
                rotL(2.3F, -12.171F, 0.0F, 0.0F),
                rotL(2.32F, -12.639F, 0.0F, 0.0F),
                rotL(2.34F, -13.06F, 0.0F, 0.0F),
                rotL(2.36F, -13.43F, 0.0F, 0.0F),
                rotL(2.38F, -13.744F, 0.0F, 0.0F),
                rotL(2.4F, -14.0F, 0.0F, 0.0F),
                rotL(2.42F, -14.195F, 0.0F, 0.0F),
                rotL(2.44F, -14.327F, 0.0F, 0.0F),
                rotL(2.46F, -14.396F, 0.0F, 0.0F),
                rotL(2.48F, -14.4F, 0.0F, 0.0F),
                rotL(2.5F, -14.34F, 0.0F, 0.0F),
                rotL(2.52F, -14.217F, 0.0F, 0.0F),
                rotL(2.54F, -14.033F, 0.0F, 0.0F),
                rotL(2.56F, -13.789F, 0.0F, 0.0F),
                rotL(2.58F, -13.489F, 0.0F, 0.0F),
                rotL(2.6F, -13.135F, 0.0F, 0.0F),
                rotL(2.62F, -12.732F, 0.0F, 0.0F),
                rotL(2.64F, -12.284F, 0.0F, 0.0F),
                rotL(2.66F, -11.796F, 0.0F, 0.0F),
                rotL(2.68F, -11.272F, 0.0F, 0.0F),
                rotL(2.7F, -10.717F, 0.0F, 0.0F),
                rotL(2.72F, -10.138F, 0.0F, 0.0F),
                rotL(2.74F, -9.538F, 0.0F, 0.0F),
                rotL(2.76F, -8.924F, 0.0F, 0.0F),
                rotL(2.82F, -7.047F, 0.0F, 0.0F),
                rotL(2.84F, -6.426F, 0.0F, 0.0F),
                rotL(2.86F, -5.815F, 0.0F, 0.0F),
                rotL(2.88F, -5.22F, 0.0F, 0.0F),
                rotL(2.9F, -4.643F, 0.0F, 0.0F),
                rotL(2.92F, -4.088F, 0.0F, 0.0F),
                rotL(2.94F, -3.559F, 0.0F, 0.0F),
                rotL(2.96F, -3.058F, 0.0F, 0.0F),
                rotL(2.98F, -2.59F, 0.0F, 0.0F),
                rotL(3.0F, -2.154F, 0.0F, 0.0F),
                rotL(3.02F, -1.755F, 0.0F, 0.0F),
                rotL(3.04F, -1.394F, 0.0F, 0.0F),
                rotL(3.06F, -1.072F, 0.0F, 0.0F),
                rotL(3.08F, -0.79F, 0.0F, 0.0F),
                rotL(3.1F, -0.551F, 0.0F, 0.0F),
                rotL(3.12F, -0.353F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11_p3(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(3.14F, -0.199F, 0.0F, 0.0F),
                rotL(3.16F, -0.089F, 0.0F, 0.0F),
                rotL(3.18F, -0.022F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(154);
            ch_11_p0(kfs);
            ch_11_p1(kfs);
            ch_11_p2(kfs);
            ch_11_p3(kfs);
            b.addAnimation("jaw_dr_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_12_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.04F, 0.005F, -0.001F, 0.0F),
                rotL(0.08F, 0.022F, -0.01F, 0.0F),
                rotL(0.12F, 0.048F, -0.032F, 0.0F),
                rotL(0.14F, 0.066F, -0.051F, 0.0F),
                rotL(0.16F, 0.086F, -0.076F, 0.0F),
                rotL(0.18F, 0.108F, -0.107F, 0.0F),
                rotL(0.2F, 0.133F, -0.146F, 0.0F),
                rotL(0.22F, 0.161F, -0.192F, 0.0F),
                rotL(0.24F, 0.191F, -0.247F, 0.0F),
                rotL(0.26F, 0.223F, -0.312F, 0.0F),
                rotL(0.28F, 0.258F, -0.385F, 0.0F),
                rotL(0.3F, 0.295F, -0.468F, 0.0F),
                rotL(0.32F, 0.334F, -0.561F, 0.0F),
                rotL(0.34F, 0.376F, -0.665F, 0.0F),
                rotL(0.36F, 0.419F, -0.778F, 0.0F),
                rotL(0.38F, 0.465F, -0.902F, 0.0F),
                rotL(0.4F, 0.513F, -1.036F, 0.0F),
                rotL(0.42F, 0.562F, -1.179F, 0.0F),
                rotL(0.44F, 0.613F, -1.333F, 0.0F),
                rotL(0.46F, 0.667F, -1.496F, 0.0F),
                rotL(0.48F, 0.721F, -1.667F, 0.0F),
                rotL(0.5F, 0.778F, -1.848F, 0.0F),
                rotL(0.52F, 0.836F, -2.036F, 0.0F),
                rotL(0.54F, 0.895F, -2.231F, 0.0F),
                rotL(0.56F, 0.956F, -2.432F, 0.0F),
                rotL(0.6F, 1.08F, -2.852F, 0.0F),
                rotL(0.72F, 1.476F, -4.166F, 0.0F),
                rotL(0.76F, 1.613F, -4.594F, 0.0F),
                rotL(0.78F, 1.681F, -4.8F, 0.0F),
                rotL(0.8F, 1.75F, -5.0F, 0.0F),
                rotL(0.82F, 1.819F, -5.192F, 0.0F),
                rotL(0.84F, 1.887F, -5.376F, 0.0F),
                rotL(0.86F, 1.956F, -5.549F, 0.0F),
                rotL(0.88F, 2.024F, -5.711F, 0.0F),
                rotL(0.9F, 2.091F, -5.861F, 0.0F),
                rotL(0.92F, 2.159F, -5.997F, 0.0F),
                rotL(0.94F, 2.225F, -6.119F, 0.0F),
                rotL(0.96F, 2.291F, -6.225F, 0.0F),
                rotL(0.98F, 2.356F, -6.315F, 0.0F),
                rotL(1.0F, 2.42F, -6.387F, 0.0F),
                rotL(1.02F, 2.483F, -6.442F, 0.0F),
                rotL(1.04F, 2.544F, -6.478F, 0.0F),
                rotL(1.06F, 2.605F, -6.494F, 0.0F),
                rotL(1.08F, 2.664F, -6.491F, 0.0F),
                rotL(1.1F, 2.722F, -6.467F, 0.0F),
                rotL(1.12F, 2.779F, -6.423F, 0.0F),
                rotL(1.14F, 2.833F, -6.358F, 0.0F),
                rotL(1.16F, 2.887F, -6.271F, 0.0F),
                rotL(1.18F, 2.938F, -6.164F, 0.0F)
            ));
        }
        private static void ch_12_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.2F, 2.987F, -6.036F, 0.0F),
                rotL(1.22F, 3.035F, -5.886F, 0.0F),
                rotL(1.24F, 3.081F, -5.716F, 0.0F),
                rotL(1.26F, 3.124F, -5.526F, 0.0F),
                rotL(1.28F, 3.166F, -5.317F, 0.0F),
                rotL(1.3F, 3.205F, -5.088F, 0.0F),
                rotL(1.32F, 3.242F, -4.84F, 0.0F),
                rotL(1.34F, 3.277F, -4.575F, 0.0F),
                rotL(1.36F, 3.309F, -4.292F, 0.0F),
                rotL(1.38F, 3.339F, -3.994F, 0.0F),
                rotL(1.4F, 3.367F, -3.681F, 0.0F),
                rotL(1.42F, 3.392F, -3.354F, 0.0F),
                rotL(1.44F, 3.414F, -3.015F, 0.0F),
                rotL(1.46F, 3.434F, -2.663F, 0.0F),
                rotL(1.48F, 3.452F, -2.302F, 0.0F),
                rotL(1.5F, 3.466F, -1.932F, 0.0F),
                rotL(1.52F, 3.478F, -1.555F, 0.0F),
                rotL(1.56F, 3.495F, -0.783F, 0.0F),
                rotL(1.62F, 3.499F, 0.392F, 0.0F),
                rotL(1.66F, 3.488F, 1.171F, 0.0F),
                rotL(1.68F, 3.478F, 1.555F, 0.0F),
                rotL(1.7F, 3.466F, 1.932F, 0.0F),
                rotL(1.72F, 3.452F, 2.302F, 0.0F),
                rotL(1.74F, 3.434F, 2.663F, 0.0F),
                rotL(1.76F, 3.414F, 3.015F, 0.0F),
                rotL(1.78F, 3.392F, 3.354F, 0.0F),
                rotL(1.8F, 3.367F, 3.681F, 0.0F),
                rotL(1.82F, 3.339F, 3.994F, 0.0F),
                rotL(1.84F, 3.309F, 4.292F, 0.0F),
                rotL(1.86F, 3.277F, 4.575F, 0.0F),
                rotL(1.88F, 3.242F, 4.84F, 0.0F),
                rotL(1.9F, 3.205F, 5.088F, 0.0F),
                rotL(1.92F, 3.166F, 5.317F, 0.0F),
                rotL(1.94F, 3.124F, 5.526F, 0.0F),
                rotL(1.96F, 3.081F, 5.716F, 0.0F),
                rotL(1.98F, 3.035F, 5.886F, 0.0F),
                rotL(2.0F, 2.987F, 6.036F, 0.0F),
                rotL(2.02F, 2.938F, 6.164F, 0.0F),
                rotL(2.04F, 2.887F, 6.271F, 0.0F),
                rotL(2.06F, 2.833F, 6.358F, 0.0F),
                rotL(2.08F, 2.779F, 6.423F, 0.0F),
                rotL(2.1F, 2.722F, 6.467F, 0.0F),
                rotL(2.12F, 2.664F, 6.491F, 0.0F),
                rotL(2.14F, 2.605F, 6.494F, 0.0F),
                rotL(2.16F, 2.544F, 6.478F, 0.0F),
                rotL(2.18F, 2.483F, 6.442F, 0.0F),
                rotL(2.2F, 2.42F, 6.387F, 0.0F),
                rotL(2.22F, 2.356F, 6.315F, 0.0F),
                rotL(2.24F, 2.291F, 6.225F, 0.0F),
                rotL(2.26F, 2.225F, 6.119F, 0.0F)
            ));
        }
        private static void ch_12_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.28F, 2.159F, 5.997F, 0.0F),
                rotL(2.3F, 2.091F, 5.861F, 0.0F),
                rotL(2.32F, 2.024F, 5.711F, 0.0F),
                rotL(2.34F, 1.956F, 5.549F, 0.0F),
                rotL(2.36F, 1.887F, 5.376F, 0.0F),
                rotL(2.38F, 1.819F, 5.192F, 0.0F),
                rotL(2.4F, 1.75F, 5.0F, 0.0F),
                rotL(2.42F, 1.681F, 4.8F, 0.0F),
                rotL(2.44F, 1.613F, 4.594F, 0.0F),
                rotL(2.48F, 1.476F, 4.166F, 0.0F),
                rotL(2.58F, 1.144F, 3.067F, 0.0F),
                rotL(2.62F, 1.017F, 2.64F, 0.0F),
                rotL(2.64F, 0.956F, 2.432F, 0.0F),
                rotL(2.66F, 0.895F, 2.231F, 0.0F),
                rotL(2.68F, 0.836F, 2.036F, 0.0F),
                rotL(2.7F, 0.778F, 1.848F, 0.0F),
                rotL(2.72F, 0.721F, 1.667F, 0.0F),
                rotL(2.74F, 0.667F, 1.496F, 0.0F),
                rotL(2.76F, 0.613F, 1.333F, 0.0F),
                rotL(2.78F, 0.562F, 1.179F, 0.0F),
                rotL(2.8F, 0.513F, 1.036F, 0.0F),
                rotL(2.82F, 0.465F, 0.902F, 0.0F),
                rotL(2.84F, 0.419F, 0.778F, 0.0F),
                rotL(2.86F, 0.376F, 0.665F, 0.0F),
                rotL(2.88F, 0.334F, 0.561F, 0.0F),
                rotL(2.9F, 0.295F, 0.468F, 0.0F),
                rotL(2.92F, 0.258F, 0.385F, 0.0F),
                rotL(2.94F, 0.223F, 0.312F, 0.0F),
                rotL(2.96F, 0.191F, 0.247F, 0.0F),
                rotL(2.98F, 0.161F, 0.192F, 0.0F),
                rotL(3.0F, 0.133F, 0.146F, 0.0F),
                rotL(3.02F, 0.108F, 0.107F, 0.0F),
                rotL(3.04F, 0.086F, 0.076F, 0.0F),
                rotL(3.06F, 0.066F, 0.051F, 0.0F),
                rotL(3.08F, 0.048F, 0.032F, 0.0F),
                rotL(3.12F, 0.022F, 0.01F, 0.0F),
                rotL(3.16F, 0.005F, 0.001F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_12(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(138);
            ch_12_p0(kfs);
            ch_12_p1(kfs);
            ch_12_p2(kfs);
            b.addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_13_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.04F, 0.003F, 0.009F, 0.0F),
                rotL(0.1F, 0.019F, 0.043F, 0.0F),
                rotL(0.16F, 0.049F, 0.074F, 0.0F),
                rotL(0.2F, 0.076F, 0.078F, 0.0F),
                rotL(0.22F, 0.092F, 0.07F, 0.0F),
                rotL(0.24F, 0.109F, 0.056F, 0.0F),
                rotL(0.26F, 0.128F, 0.033F, 0.0F),
                rotL(0.28F, 0.147F, 0.0F, 0.0F),
                rotL(0.3F, 0.169F, -0.043F, 0.0F),
                rotL(0.32F, 0.191F, -0.097F, 0.0F),
                rotL(0.34F, 0.215F, -0.164F, 0.0F),
                rotL(0.36F, 0.24F, -0.243F, 0.0F),
                rotL(0.38F, 0.266F, -0.337F, 0.0F),
                rotL(0.4F, 0.293F, -0.444F, 0.0F),
                rotL(0.42F, 0.321F, -0.566F, 0.0F),
                rotL(0.44F, 0.351F, -0.704F, 0.0F),
                rotL(0.46F, 0.381F, -0.856F, 0.0F),
                rotL(0.48F, 0.412F, -1.025F, 0.0F),
                rotL(0.5F, 0.444F, -1.209F, 0.0F),
                rotL(0.52F, 0.478F, -1.408F, 0.0F),
                rotL(0.54F, 0.511F, -1.624F, 0.0F),
                rotL(0.56F, 0.546F, -1.854F, 0.0F),
                rotL(0.58F, 0.581F, -2.099F, 0.0F),
                rotL(0.6F, 0.617F, -2.358F, 0.0F),
                rotL(0.62F, 0.654F, -2.631F, 0.0F),
                rotL(0.64F, 0.691F, -2.916F, 0.0F),
                rotL(0.66F, 0.729F, -3.214F, 0.0F),
                rotL(0.68F, 0.767F, -3.522F, 0.0F),
                rotL(0.7F, 0.805F, -3.841F, 0.0F),
                rotL(0.72F, 0.844F, -4.169F, 0.0F),
                rotL(0.74F, 0.882F, -4.504F, 0.0F),
                rotL(0.76F, 0.922F, -4.845F, 0.0F),
                rotL(0.8F, 1.0F, -5.541F, 0.0F),
                rotL(0.86F, 1.118F, -6.596F, 0.0F),
                rotL(0.88F, 1.156F, -6.944F, 0.0F),
                rotL(0.9F, 1.195F, -7.287F, 0.0F),
                rotL(0.92F, 1.233F, -7.624F, 0.0F),
                rotL(0.94F, 1.271F, -7.954F, 0.0F),
                rotL(0.96F, 1.309F, -8.273F, 0.0F),
                rotL(0.98F, 1.346F, -8.581F, 0.0F),
                rotL(1.0F, 1.383F, -8.876F, 0.0F),
                rotL(1.02F, 1.419F, -9.157F, 0.0F),
                rotL(1.04F, 1.454F, -9.422F, 0.0F),
                rotL(1.06F, 1.489F, -9.668F, 0.0F),
                rotL(1.08F, 1.522F, -9.896F, 0.0F),
                rotL(1.1F, 1.556F, -10.103F, 0.0F),
                rotL(1.12F, 1.588F, -10.289F, 0.0F),
                rotL(1.14F, 1.619F, -10.451F, 0.0F),
                rotL(1.16F, 1.649F, -10.59F, 0.0F)
            ));
        }
        private static void ch_13_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.18F, 1.679F, -10.703F, 0.0F),
                rotL(1.2F, 1.707F, -10.79F, 0.0F),
                rotL(1.22F, 1.734F, -10.851F, 0.0F),
                rotL(1.24F, 1.76F, -10.883F, 0.0F),
                rotL(1.26F, 1.785F, -10.888F, 0.0F),
                rotL(1.28F, 1.809F, -10.865F, 0.0F),
                rotL(1.3F, 1.831F, -10.812F, 0.0F),
                rotL(1.32F, 1.853F, -10.731F, 0.0F),
                rotL(1.34F, 1.872F, -10.621F, 0.0F),
                rotL(1.36F, 1.891F, -10.482F, 0.0F),
                rotL(1.38F, 1.908F, -10.314F, 0.0F),
                rotL(1.4F, 1.924F, -10.119F, 0.0F),
                rotL(1.42F, 1.938F, -9.895F, 0.0F),
                rotL(1.44F, 1.951F, -9.645F, 0.0F),
                rotL(1.46F, 1.962F, -9.369F, 0.0F),
                rotL(1.48F, 1.972F, -9.067F, 0.0F),
                rotL(1.5F, 1.981F, -8.742F, 0.0F),
                rotL(1.52F, 1.988F, -8.393F, 0.0F),
                rotL(1.54F, 1.993F, -8.023F, 0.0F),
                rotL(1.56F, 1.997F, -7.632F, 0.0F),
                rotL(1.58F, 1.999F, -7.222F, 0.0F),
                rotL(1.6F, 2.0F, -6.795F, 0.0F),
                rotL(1.62F, 1.999F, -6.352F, 0.0F),
                rotL(1.64F, 1.997F, -5.895F, 0.0F),
                rotL(1.66F, 1.993F, -5.426F, 0.0F),
                rotL(1.68F, 1.988F, -4.947F, 0.0F),
                rotL(1.7F, 1.981F, -4.459F, 0.0F),
                rotL(1.74F, 1.962F, -3.465F, 0.0F),
                rotL(1.8F, 1.924F, -1.959F, 0.0F),
                rotL(1.84F, 1.891F, -0.967F, 0.0F),
                rotL(1.86F, 1.872F, -0.481F, 0.0F),
                rotL(1.88F, 1.853F, -0.003F, 0.0F),
                rotL(1.9F, 1.831F, 0.465F, 0.0F),
                rotL(1.92F, 1.809F, 0.92F, 0.0F),
                rotL(1.94F, 1.785F, 1.361F, 0.0F),
                rotL(1.96F, 1.76F, 1.788F, 0.0F),
                rotL(1.98F, 1.734F, 2.197F, 0.0F),
                rotL(2.0F, 1.707F, 2.588F, 0.0F),
                rotL(2.02F, 1.679F, 2.96F, 0.0F),
                rotL(2.04F, 1.649F, 3.311F, 0.0F),
                rotL(2.06F, 1.619F, 3.64F, 0.0F),
                rotL(2.08F, 1.588F, 3.947F, 0.0F),
                rotL(2.1F, 1.556F, 4.231F, 0.0F),
                rotL(2.12F, 1.522F, 4.491F, 0.0F),
                rotL(2.14F, 1.489F, 4.726F, 0.0F),
                rotL(2.16F, 1.454F, 4.936F, 0.0F),
                rotL(2.18F, 1.419F, 5.121F, 0.0F),
                rotL(2.2F, 1.383F, 5.281F, 0.0F),
                rotL(2.22F, 1.346F, 5.415F, 0.0F),
                rotL(2.24F, 1.309F, 5.524F, 0.0F)
            ));
        }
        private static void ch_13_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.26F, 1.271F, 5.609F, 0.0F),
                rotL(2.28F, 1.233F, 5.668F, 0.0F),
                rotL(2.3F, 1.195F, 5.703F, 0.0F),
                rotL(2.32F, 1.156F, 5.715F, 0.0F),
                rotL(2.34F, 1.118F, 5.704F, 0.0F),
                rotL(2.36F, 1.078F, 5.67F, 0.0F),
                rotL(2.38F, 1.039F, 5.616F, 0.0F),
                rotL(2.4F, 1.0F, 5.541F, 0.0F),
                rotL(2.42F, 0.961F, 5.448F, 0.0F),
                rotL(2.44F, 0.922F, 5.337F, 0.0F),
                rotL(2.46F, 0.882F, 5.209F, 0.0F),
                rotL(2.48F, 0.844F, 5.065F, 0.0F),
                rotL(2.5F, 0.805F, 4.908F, 0.0F),
                rotL(2.52F, 0.767F, 4.738F, 0.0F),
                rotL(2.54F, 0.729F, 4.558F, 0.0F),
                rotL(2.56F, 0.691F, 4.367F, 0.0F),
                rotL(2.58F, 0.654F, 4.168F, 0.0F),
                rotL(2.6F, 0.617F, 3.963F, 0.0F),
                rotL(2.64F, 0.546F, 3.538F, 0.0F),
                rotL(2.72F, 0.412F, 2.671F, 0.0F),
                rotL(2.76F, 0.351F, 2.251F, 0.0F),
                rotL(2.78F, 0.321F, 2.048F, 0.0F),
                rotL(2.8F, 0.293F, 1.851F, 0.0F),
                rotL(2.82F, 0.266F, 1.662F, 0.0F),
                rotL(2.84F, 0.24F, 1.481F, 0.0F),
                rotL(2.86F, 0.215F, 1.309F, 0.0F),
                rotL(2.88F, 0.191F, 1.147F, 0.0F),
                rotL(2.9F, 0.169F, 0.995F, 0.0F),
                rotL(2.92F, 0.147F, 0.854F, 0.0F),
                rotL(2.94F, 0.128F, 0.723F, 0.0F),
                rotL(2.96F, 0.109F, 0.604F, 0.0F),
                rotL(2.98F, 0.092F, 0.497F, 0.0F),
                rotL(3.0F, 0.076F, 0.4F, 0.0F),
                rotL(3.02F, 0.062F, 0.316F, 0.0F),
                rotL(3.04F, 0.049F, 0.242F, 0.0F),
                rotL(3.06F, 0.038F, 0.179F, 0.0F),
                rotL(3.08F, 0.028F, 0.127F, 0.0F),
                rotL(3.1F, 0.019F, 0.085F, 0.0F),
                rotL(3.12F, 0.012F, 0.052F, 0.0F),
                rotL(3.14F, 0.007F, 0.028F, 0.0F),
                rotL(3.16F, 0.003F, 0.012F, 0.0F),
                rotL(3.18F, 0.001F, 0.003F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_13(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(143);
            ch_13_p0(kfs);
            ch_13_p1(kfs);
            ch_13_p2(kfs);
            b.addAnimation("tail_2_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_14_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, 0.0F, 0.005F, 0.0F),
                rotL(0.04F, 0.002F, 0.021F, 0.0F),
                rotL(0.06F, 0.003F, 0.046F, 0.0F),
                rotL(0.08F, 0.006F, 0.08F, 0.0F),
                rotL(0.1F, 0.01F, 0.121F, 0.0F),
                rotL(0.12F, 0.014F, 0.168F, 0.0F),
                rotL(0.16F, 0.024F, 0.277F, 0.0F),
                rotL(0.24F, 0.054F, 0.513F, 0.0F),
                rotL(0.28F, 0.074F, 0.616F, 0.0F),
                rotL(0.3F, 0.084F, 0.659F, 0.0F),
                rotL(0.32F, 0.095F, 0.694F, 0.0F),
                rotL(0.34F, 0.107F, 0.72F, 0.0F),
                rotL(0.36F, 0.12F, 0.734F, 0.0F),
                rotL(0.38F, 0.133F, 0.737F, 0.0F),
                rotL(0.4F, 0.146F, 0.725F, 0.0F),
                rotL(0.42F, 0.161F, 0.699F, 0.0F),
                rotL(0.44F, 0.175F, 0.656F, 0.0F),
                rotL(0.46F, 0.19F, 0.596F, 0.0F),
                rotL(0.48F, 0.206F, 0.517F, 0.0F),
                rotL(0.5F, 0.222F, 0.419F, 0.0F),
                rotL(0.52F, 0.239F, 0.301F, 0.0F),
                rotL(0.54F, 0.256F, 0.162F, 0.0F),
                rotL(0.56F, 0.273F, 0.002F, 0.0F),
                rotL(0.58F, 0.291F, -0.181F, 0.0F),
                rotL(0.6F, 0.309F, -0.385F, 0.0F),
                rotL(0.62F, 0.327F, -0.613F, 0.0F),
                rotL(0.64F, 0.345F, -0.862F, 0.0F),
                rotL(0.66F, 0.364F, -1.135F, 0.0F),
                rotL(0.68F, 0.383F, -1.429F, 0.0F),
                rotL(0.7F, 0.402F, -1.745F, 0.0F),
                rotL(0.72F, 0.422F, -2.083F, 0.0F),
                rotL(0.74F, 0.441F, -2.441F, 0.0F),
                rotL(0.76F, 0.461F, -2.818F, 0.0F),
                rotL(0.78F, 0.48F, -3.215F, 0.0F),
                rotL(0.8F, 0.5F, -3.629F, 0.0F),
                rotL(0.82F, 0.52F, -4.059F, 0.0F),
                rotL(0.84F, 0.539F, -4.505F, 0.0F),
                rotL(0.86F, 0.559F, -4.964F, 0.0F),
                rotL(0.88F, 0.578F, -5.435F, 0.0F),
                rotL(0.9F, 0.598F, -5.916F, 0.0F),
                rotL(0.92F, 0.617F, -6.405F, 0.0F),
                rotL(0.96F, 0.655F, -7.402F, 0.0F),
                rotL(1.02F, 0.709F, -8.91F, 0.0F),
                rotL(1.04F, 0.727F, -9.407F, 0.0F),
                rotL(1.06F, 0.744F, -9.899F, 0.0F),
                rotL(1.08F, 0.761F, -10.382F, 0.0F),
                rotL(1.1F, 0.778F, -10.855F, 0.0F),
                rotL(1.12F, 0.794F, -11.315F, 0.0F),
                rotL(1.14F, 0.81F, -11.761F, 0.0F)
            ));
        }
        private static void ch_14_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.16F, 0.825F, -12.189F, 0.0F),
                rotL(1.18F, 0.839F, -12.598F, 0.0F),
                rotL(1.2F, 0.854F, -12.987F, 0.0F),
                rotL(1.22F, 0.867F, -13.352F, 0.0F),
                rotL(1.24F, 0.88F, -13.693F, 0.0F),
                rotL(1.26F, 0.893F, -14.007F, 0.0F),
                rotL(1.28F, 0.905F, -14.293F, 0.0F),
                rotL(1.3F, 0.916F, -14.549F, 0.0F),
                rotL(1.32F, 0.926F, -14.775F, 0.0F),
                rotL(1.34F, 0.936F, -14.968F, 0.0F),
                rotL(1.36F, 0.946F, -15.128F, 0.0F),
                rotL(1.38F, 0.954F, -15.254F, 0.0F),
                rotL(1.4F, 0.962F, -15.344F, 0.0F),
                rotL(1.42F, 0.969F, -15.399F, 0.0F),
                rotL(1.44F, 0.976F, -15.417F, 0.0F),
                rotL(1.46F, 0.981F, -15.399F, 0.0F),
                rotL(1.48F, 0.986F, -15.345F, 0.0F),
                rotL(1.5F, 0.99F, -15.253F, 0.0F),
                rotL(1.52F, 0.994F, -15.125F, 0.0F),
                rotL(1.54F, 0.997F, -14.961F, 0.0F),
                rotL(1.56F, 0.998F, -14.762F, 0.0F),
                rotL(1.58F, 1.0F, -14.528F, 0.0F),
                rotL(1.6F, 1.0F, -14.259F, 0.0F),
                rotL(1.62F, 1.0F, -13.958F, 0.0F),
                rotL(1.64F, 0.998F, -13.625F, 0.0F),
                rotL(1.66F, 0.997F, -13.261F, 0.0F),
                rotL(1.68F, 0.994F, -12.869F, 0.0F),
                rotL(1.7F, 0.99F, -12.449F, 0.0F),
                rotL(1.72F, 0.986F, -12.003F, 0.0F),
                rotL(1.74F, 0.981F, -11.533F, 0.0F),
                rotL(1.76F, 0.976F, -11.042F, 0.0F),
                rotL(1.78F, 0.969F, -10.53F, 0.0F),
                rotL(1.8F, 0.962F, -10.001F, 0.0F),
                rotL(1.82F, 0.954F, -9.456F, 0.0F),
                rotL(1.84F, 0.946F, -8.897F, 0.0F),
                rotL(1.86F, 0.936F, -8.328F, 0.0F),
                rotL(1.88F, 0.926F, -7.75F, 0.0F),
                rotL(1.92F, 0.905F, -6.576F, 0.0F),
                rotL(1.98F, 0.867F, -4.808F, 0.0F),
                rotL(2.0F, 0.854F, -4.226F, 0.0F),
                rotL(2.02F, 0.839F, -3.651F, 0.0F),
                rotL(2.04F, 0.825F, -3.086F, 0.0F),
                rotL(2.06F, 0.81F, -2.533F, 0.0F),
                rotL(2.08F, 0.794F, -1.993F, 0.0F),
                rotL(2.1F, 0.778F, -1.468F, 0.0F),
                rotL(2.12F, 0.761F, -0.961F, 0.0F),
                rotL(2.14F, 0.744F, -0.473F, 0.0F),
                rotL(2.16F, 0.727F, -0.005F, 0.0F),
                rotL(2.18F, 0.709F, 0.441F, 0.0F),
                rotL(2.2F, 0.691F, 0.863F, 0.0F)
            ));
        }
        private static void ch_14_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.22F, 0.673F, 1.261F, 0.0F),
                rotL(2.24F, 0.655F, 1.634F, 0.0F),
                rotL(2.26F, 0.636F, 1.98F, 0.0F),
                rotL(2.28F, 0.617F, 2.299F, 0.0F),
                rotL(2.3F, 0.598F, 2.591F, 0.0F),
                rotL(2.32F, 0.578F, 2.855F, 0.0F),
                rotL(2.34F, 0.559F, 3.091F, 0.0F),
                rotL(2.36F, 0.539F, 3.298F, 0.0F),
                rotL(2.38F, 0.52F, 3.477F, 0.0F),
                rotL(2.4F, 0.5F, 3.629F, 0.0F),
                rotL(2.42F, 0.48F, 3.753F, 0.0F),
                rotL(2.44F, 0.461F, 3.849F, 0.0F),
                rotL(2.46F, 0.441F, 3.92F, 0.0F),
                rotL(2.48F, 0.422F, 3.964F, 0.0F),
                rotL(2.5F, 0.402F, 3.984F, 0.0F),
                rotL(2.52F, 0.383F, 3.981F, 0.0F),
                rotL(2.54F, 0.364F, 3.954F, 0.0F),
                rotL(2.56F, 0.345F, 3.907F, 0.0F),
                rotL(2.58F, 0.327F, 3.84F, 0.0F),
                rotL(2.6F, 0.309F, 3.754F, 0.0F),
                rotL(2.62F, 0.291F, 3.651F, 0.0F),
                rotL(2.64F, 0.273F, 3.533F, 0.0F),
                rotL(2.66F, 0.256F, 3.401F, 0.0F),
                rotL(2.68F, 0.239F, 3.256F, 0.0F),
                rotL(2.7F, 0.222F, 3.101F, 0.0F),
                rotL(2.72F, 0.206F, 2.938F, 0.0F),
                rotL(2.74F, 0.19F, 2.767F, 0.0F),
                rotL(2.86F, 0.107F, 1.684F, 0.0F),
                rotL(2.9F, 0.084F, 1.339F, 0.0F),
                rotL(2.92F, 0.074F, 1.175F, 0.0F),
                rotL(2.94F, 0.064F, 1.019F, 0.0F),
                rotL(2.96F, 0.054F, 0.872F, 0.0F),
                rotL(2.98F, 0.046F, 0.734F, 0.0F),
                rotL(3.0F, 0.038F, 0.607F, 0.0F),
                rotL(3.02F, 0.031F, 0.491F, 0.0F),
                rotL(3.04F, 0.024F, 0.387F, 0.0F),
                rotL(3.06F, 0.019F, 0.295F, 0.0F),
                rotL(3.08F, 0.014F, 0.215F, 0.0F),
                rotL(3.1F, 0.01F, 0.148F, 0.0F),
                rotL(3.12F, 0.006F, 0.094F, 0.0F),
                rotL(3.14F, 0.003F, 0.052F, 0.0F),
                rotL(3.16F, 0.002F, 0.023F, 0.0F),
                rotL(3.18F, 0.0F, 0.006F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_14(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(144);
            ch_14_p0(kfs);
            ch_14_p1(kfs);
            ch_14_p2(kfs);
            b.addAnimation("tail_3_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_15_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, 0.0F, 0.007F, 0.0F),
                rotL(0.04F, 0.0F, 0.029F, 0.0F),
                rotL(0.06F, 0.0F, 0.066F, 0.0F),
                rotL(0.08F, 0.0F, 0.117F, 0.0F),
                rotL(0.1F, 0.0F, 0.181F, 0.0F),
                rotL(0.12F, 0.0F, 0.259F, 0.0F),
                rotL(0.14F, 0.0F, 0.35F, 0.0F),
                rotL(0.16F, 0.0F, 0.452F, 0.0F),
                rotL(0.18F, 0.0F, 0.565F, 0.0F),
                rotL(0.2F, 0.0F, 0.688F, 0.0F),
                rotL(0.22F, 0.0F, 0.819F, 0.0F),
                rotL(0.26F, 0.0F, 1.1F, 0.0F),
                rotL(0.34F, 0.0F, 1.697F, 0.0F),
                rotL(0.38F, 0.0F, 1.983F, 0.0F),
                rotL(0.4F, 0.0F, 2.117F, 0.0F),
                rotL(0.42F, 0.0F, 2.242F, 0.0F),
                rotL(0.44F, 0.0F, 2.356F, 0.0F),
                rotL(0.46F, 0.0F, 2.458F, 0.0F),
                rotL(0.48F, 0.0F, 2.545F, 0.0F),
                rotL(0.5F, 0.0F, 2.616F, 0.0F),
                rotL(0.52F, 0.0F, 2.669F, 0.0F),
                rotL(0.54F, 0.0F, 2.702F, 0.0F),
                rotL(0.56F, 0.0F, 2.713F, 0.0F),
                rotL(0.58F, 0.0F, 2.702F, 0.0F),
                rotL(0.6F, 0.0F, 2.666F, 0.0F),
                rotL(0.62F, 0.0F, 2.604F, 0.0F),
                rotL(0.64F, 0.0F, 2.516F, 0.0F),
                rotL(0.66F, 0.0F, 2.4F, 0.0F),
                rotL(0.68F, 0.0F, 2.255F, 0.0F),
                rotL(0.7F, 0.0F, 2.08F, 0.0F),
                rotL(0.72F, 0.0F, 1.876F, 0.0F),
                rotL(0.74F, 0.0F, 1.641F, 0.0F),
                rotL(0.76F, 0.0F, 1.375F, 0.0F),
                rotL(0.78F, 0.0F, 1.079F, 0.0F),
                rotL(0.8F, 0.0F, 0.752F, 0.0F),
                rotL(0.82F, 0.0F, 0.394F, 0.0F),
                rotL(0.84F, 0.0F, 0.007F, 0.0F),
                rotL(0.86F, 0.0F, -0.41F, 0.0F),
                rotL(0.88F, 0.0F, -0.855F, 0.0F),
                rotL(0.9F, 0.0F, -1.327F, 0.0F),
                rotL(0.92F, 0.0F, -1.825F, 0.0F),
                rotL(0.94F, 0.0F, -2.349F, 0.0F),
                rotL(0.96F, 0.0F, -2.895F, 0.0F),
                rotL(0.98F, 0.0F, -3.463F, 0.0F),
                rotL(1.0F, 0.0F, -4.051F, 0.0F),
                rotL(1.02F, 0.0F, -4.656F, 0.0F),
                rotL(1.04F, 0.0F, -5.277F, 0.0F),
                rotL(1.06F, 0.0F, -5.912F, 0.0F),
                rotL(1.08F, 0.0F, -6.558F, 0.0F)
            ));
        }
        private static void ch_15_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.1F, 0.0F, -7.212F, 0.0F),
                rotL(1.18F, 0.0F, -9.865F, 0.0F),
                rotL(1.2F, 0.0F, -10.524F, 0.0F),
                rotL(1.22F, 0.0F, -11.176F, 0.0F),
                rotL(1.24F, 0.0F, -11.818F, 0.0F),
                rotL(1.26F, 0.0F, -12.447F, 0.0F),
                rotL(1.28F, 0.0F, -13.061F, 0.0F),
                rotL(1.3F, 0.0F, -13.657F, 0.0F),
                rotL(1.32F, 0.0F, -14.232F, 0.0F),
                rotL(1.34F, 0.0F, -14.784F, 0.0F),
                rotL(1.36F, 0.0F, -15.311F, 0.0F),
                rotL(1.38F, 0.0F, -15.81F, 0.0F),
                rotL(1.4F, 0.0F, -16.279F, 0.0F),
                rotL(1.42F, 0.0F, -16.716F, 0.0F),
                rotL(1.44F, 0.0F, -17.119F, 0.0F),
                rotL(1.46F, 0.0F, -17.487F, 0.0F),
                rotL(1.48F, 0.0F, -17.817F, 0.0F),
                rotL(1.5F, 0.0F, -18.108F, 0.0F),
                rotL(1.52F, 0.0F, -18.358F, 0.0F),
                rotL(1.54F, 0.0F, -18.568F, 0.0F),
                rotL(1.56F, 0.0F, -18.735F, 0.0F),
                rotL(1.58F, 0.0F, -18.86F, 0.0F),
                rotL(1.6F, 0.0F, -18.94F, 0.0F),
                rotL(1.62F, 0.0F, -18.978F, 0.0F),
                rotL(1.64F, 0.0F, -18.971F, 0.0F),
                rotL(1.66F, 0.0F, -18.92F, 0.0F),
                rotL(1.68F, 0.0F, -18.826F, 0.0F),
                rotL(1.7F, 0.0F, -18.688F, 0.0F),
                rotL(1.72F, 0.0F, -18.509F, 0.0F),
                rotL(1.74F, 0.0F, -18.288F, 0.0F),
                rotL(1.76F, 0.0F, -18.026F, 0.0F),
                rotL(1.78F, 0.0F, -17.725F, 0.0F),
                rotL(1.8F, 0.0F, -17.386F, 0.0F),
                rotL(1.82F, 0.0F, -17.011F, 0.0F),
                rotL(1.84F, 0.0F, -16.602F, 0.0F),
                rotL(1.86F, 0.0F, -16.16F, 0.0F),
                rotL(1.88F, 0.0F, -15.687F, 0.0F),
                rotL(1.9F, 0.0F, -15.186F, 0.0F),
                rotL(1.92F, 0.0F, -14.659F, 0.0F),
                rotL(1.94F, 0.0F, -14.108F, 0.0F),
                rotL(1.96F, 0.0F, -13.536F, 0.0F),
                rotL(1.98F, 0.0F, -12.946F, 0.0F),
                rotL(2.0F, 0.0F, -12.339F, 0.0F),
                rotL(2.02F, 0.0F, -11.719F, 0.0F),
                rotL(2.04F, 0.0F, -11.088F, 0.0F),
                rotL(2.08F, 0.0F, -9.804F, 0.0F),
                rotL(2.14F, 0.0F, -7.865F, 0.0F),
                rotL(2.16F, 0.0F, -7.225F, 0.0F),
                rotL(2.18F, 0.0F, -6.593F, 0.0F),
                rotL(2.2F, 0.0F, -5.971F, 0.0F)
            ));
        }
        private static void ch_15_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.22F, 0.0F, -5.362F, 0.0F),
                rotL(2.24F, 0.0F, -4.767F, 0.0F),
                rotL(2.26F, 0.0F, -4.188F, 0.0F),
                rotL(2.28F, 0.0F, -3.628F, 0.0F),
                rotL(2.3F, 0.0F, -3.089F, 0.0F),
                rotL(2.32F, 0.0F, -2.572F, 0.0F),
                rotL(2.34F, 0.0F, -2.078F, 0.0F),
                rotL(2.36F, 0.0F, -1.609F, 0.0F),
                rotL(2.38F, 0.0F, -1.167F, 0.0F),
                rotL(2.4F, 0.0F, -0.752F, 0.0F),
                rotL(2.42F, 0.0F, -0.364F, 0.0F),
                rotL(2.44F, 0.0F, -0.006F, 0.0F),
                rotL(2.46F, 0.0F, 0.324F, 0.0F),
                rotL(2.48F, 0.0F, 0.623F, 0.0F),
                rotL(2.5F, 0.0F, 0.894F, 0.0F),
                rotL(2.52F, 0.0F, 1.134F, 0.0F),
                rotL(2.54F, 0.0F, 1.346F, 0.0F),
                rotL(2.56F, 0.0F, 1.528F, 0.0F),
                rotL(2.58F, 0.0F, 1.682F, 0.0F),
                rotL(2.6F, 0.0F, 1.809F, 0.0F),
                rotL(2.62F, 0.0F, 1.908F, 0.0F),
                rotL(2.64F, 0.0F, 1.982F, 0.0F),
                rotL(2.66F, 0.0F, 2.031F, 0.0F),
                rotL(2.68F, 0.0F, 2.057F, 0.0F),
                rotL(2.7F, 0.0F, 2.061F, 0.0F),
                rotL(2.72F, 0.0F, 2.044F, 0.0F),
                rotL(2.74F, 0.0F, 2.008F, 0.0F),
                rotL(2.76F, 0.0F, 1.956F, 0.0F),
                rotL(2.78F, 0.0F, 1.888F, 0.0F),
                rotL(2.8F, 0.0F, 1.806F, 0.0F),
                rotL(2.82F, 0.0F, 1.712F, 0.0F),
                rotL(2.84F, 0.0F, 1.608F, 0.0F),
                rotL(2.86F, 0.0F, 1.497F, 0.0F),
                rotL(2.9F, 0.0F, 1.257F, 0.0F),
                rotL(2.96F, 0.0F, 0.882F, 0.0F),
                rotL(3.0F, 0.0F, 0.644F, 0.0F),
                rotL(3.02F, 0.0F, 0.533F, 0.0F),
                rotL(3.04F, 0.0F, 0.429F, 0.0F),
                rotL(3.06F, 0.0F, 0.335F, 0.0F),
                rotL(3.08F, 0.0F, 0.25F, 0.0F),
                rotL(3.1F, 0.0F, 0.176F, 0.0F),
                rotL(3.12F, 0.0F, 0.114F, 0.0F),
                rotL(3.14F, 0.0F, 0.065F, 0.0F),
                rotL(3.16F, 0.0F, 0.029F, 0.0F),
                rotL(3.18F, 0.0F, 0.007F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_15(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(146);
            ch_15_p0(kfs);
            ch_15_p1(kfs);
            ch_15_p2(kfs);
            b.addAnimation("tail_4_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_16_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, 0.0F, 0.007F, 0.0F),
                rotL(0.04F, 0.0F, 0.029F, 0.0F),
                rotL(0.06F, 0.0F, 0.066F, 0.0F),
                rotL(0.08F, 0.0F, 0.121F, 0.0F),
                rotL(0.1F, 0.0F, 0.192F, 0.0F),
                rotL(0.12F, 0.0F, 0.281F, 0.0F),
                rotL(0.14F, 0.0F, 0.387F, 0.0F),
                rotL(0.16F, 0.0F, 0.512F, 0.0F),
                rotL(0.18F, 0.0F, 0.654F, 0.0F),
                rotL(0.2F, 0.0F, 0.814F, 0.0F),
                rotL(0.22F, 0.0F, 0.991F, 0.0F),
                rotL(0.24F, 0.0F, 1.184F, 0.0F),
                rotL(0.26F, 0.0F, 1.393F, 0.0F),
                rotL(0.28F, 0.0F, 1.616F, 0.0F),
                rotL(0.3F, 0.0F, 1.852F, 0.0F),
                rotL(0.32F, 0.0F, 2.101F, 0.0F),
                rotL(0.34F, 0.0F, 2.36F, 0.0F),
                rotL(0.36F, 0.0F, 2.628F, 0.0F),
                rotL(0.38F, 0.0F, 2.902F, 0.0F),
                rotL(0.48F, 0.0F, 4.314F, 0.0F),
                rotL(0.5F, 0.0F, 4.588F, 0.0F),
                rotL(0.52F, 0.0F, 4.854F, 0.0F),
                rotL(0.54F, 0.0F, 5.111F, 0.0F),
                rotL(0.56F, 0.0F, 5.354F, 0.0F),
                rotL(0.58F, 0.0F, 5.582F, 0.0F),
                rotL(0.6F, 0.0F, 5.793F, 0.0F),
                rotL(0.62F, 0.0F, 5.984F, 0.0F),
                rotL(0.64F, 0.0F, 6.153F, 0.0F),
                rotL(0.66F, 0.0F, 6.298F, 0.0F),
                rotL(0.68F, 0.0F, 6.417F, 0.0F),
                rotL(0.7F, 0.0F, 6.507F, 0.0F),
                rotL(0.72F, 0.0F, 6.567F, 0.0F),
                rotL(0.74F, 0.0F, 6.595F, 0.0F),
                rotL(0.76F, 0.0F, 6.59F, 0.0F),
                rotL(0.78F, 0.0F, 6.55F, 0.0F),
                rotL(0.8F, 0.0F, 6.474F, 0.0F),
                rotL(0.82F, 0.0F, 6.36F, 0.0F),
                rotL(0.84F, 0.0F, 6.207F, 0.0F),
                rotL(0.86F, 0.0F, 6.016F, 0.0F),
                rotL(0.88F, 0.0F, 5.785F, 0.0F),
                rotL(0.9F, 0.0F, 5.514F, 0.0F),
                rotL(0.92F, 0.0F, 5.203F, 0.0F),
                rotL(0.94F, 0.0F, 4.852F, 0.0F),
                rotL(0.96F, 0.0F, 4.462F, 0.0F),
                rotL(0.98F, 0.0F, 4.032F, 0.0F),
                rotL(1.0F, 0.0F, 3.564F, 0.0F),
                rotL(1.02F, 0.0F, 3.058F, 0.0F),
                rotL(1.04F, 0.0F, 2.516F, 0.0F),
                rotL(1.06F, 0.0F, 1.939F, 0.0F)
            ));
        }
        private static void ch_16_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.08F, 0.0F, 1.329F, 0.0F),
                rotL(1.1F, 0.0F, 0.687F, 0.0F),
                rotL(1.12F, 0.0F, 0.015F, 0.0F),
                rotL(1.14F, 0.0F, -0.683F, 0.0F),
                rotL(1.16F, 0.0F, -1.408F, 0.0F),
                rotL(1.18F, 0.0F, -2.154F, 0.0F),
                rotL(1.2F, 0.0F, -2.921F, 0.0F),
                rotL(1.22F, 0.0F, -3.705F, 0.0F),
                rotL(1.24F, 0.0F, -4.504F, 0.0F),
                rotL(1.26F, 0.0F, -5.314F, 0.0F),
                rotL(1.28F, 0.0F, -6.132F, 0.0F),
                rotL(1.34F, 0.0F, -8.607F, 0.0F),
                rotL(1.36F, 0.0F, -9.427F, 0.0F),
                rotL(1.38F, 0.0F, -10.24F, 0.0F),
                rotL(1.4F, 0.0F, -11.041F, 0.0F),
                rotL(1.42F, 0.0F, -11.829F, 0.0F),
                rotL(1.44F, 0.0F, -12.599F, 0.0F),
                rotL(1.46F, 0.0F, -13.349F, 0.0F),
                rotL(1.48F, 0.0F, -14.076F, 0.0F),
                rotL(1.5F, 0.0F, -14.776F, 0.0F),
                rotL(1.52F, 0.0F, -15.447F, 0.0F),
                rotL(1.54F, 0.0F, -16.086F, 0.0F),
                rotL(1.56F, 0.0F, -16.691F, 0.0F),
                rotL(1.58F, 0.0F, -17.258F, 0.0F),
                rotL(1.6F, 0.0F, -17.787F, 0.0F),
                rotL(1.62F, 0.0F, -18.274F, 0.0F),
                rotL(1.64F, 0.0F, -18.719F, 0.0F),
                rotL(1.66F, 0.0F, -19.119F, 0.0F),
                rotL(1.68F, 0.0F, -19.473F, 0.0F),
                rotL(1.7F, 0.0F, -19.779F, 0.0F),
                rotL(1.72F, 0.0F, -20.037F, 0.0F),
                rotL(1.74F, 0.0F, -20.246F, 0.0F),
                rotL(1.76F, 0.0F, -20.405F, 0.0F),
                rotL(1.78F, 0.0F, -20.515F, 0.0F),
                rotL(1.8F, 0.0F, -20.574F, 0.0F),
                rotL(1.82F, 0.0F, -20.583F, 0.0F),
                rotL(1.84F, 0.0F, -20.542F, 0.0F),
                rotL(1.86F, 0.0F, -20.453F, 0.0F),
                rotL(1.88F, 0.0F, -20.315F, 0.0F),
                rotL(1.9F, 0.0F, -20.13F, 0.0F),
                rotL(1.92F, 0.0F, -19.899F, 0.0F),
                rotL(1.94F, 0.0F, -19.624F, 0.0F),
                rotL(1.96F, 0.0F, -19.306F, 0.0F),
                rotL(1.98F, 0.0F, -18.947F, 0.0F),
                rotL(2.0F, 0.0F, -18.55F, 0.0F),
                rotL(2.02F, 0.0F, -18.115F, 0.0F),
                rotL(2.04F, 0.0F, -17.646F, 0.0F),
                rotL(2.06F, 0.0F, -17.146F, 0.0F),
                rotL(2.08F, 0.0F, -16.616F, 0.0F),
                rotL(2.1F, 0.0F, -16.059F, 0.0F)
            ));
        }
        private static void ch_16_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.12F, 0.0F, -15.478F, 0.0F),
                rotL(2.14F, 0.0F, -14.877F, 0.0F),
                rotL(2.16F, 0.0F, -14.257F, 0.0F),
                rotL(2.18F, 0.0F, -13.622F, 0.0F),
                rotL(2.2F, 0.0F, -12.975F, 0.0F),
                rotL(2.22F, 0.0F, -12.319F, 0.0F),
                rotL(2.3F, 0.0F, -9.661F, 0.0F),
                rotL(2.32F, 0.0F, -9.003F, 0.0F),
                rotL(2.34F, 0.0F, -8.352F, 0.0F),
                rotL(2.36F, 0.0F, -7.712F, 0.0F),
                rotL(2.38F, 0.0F, -7.085F, 0.0F),
                rotL(2.4F, 0.0F, -6.474F, 0.0F),
                rotL(2.42F, 0.0F, -5.879F, 0.0F),
                rotL(2.44F, 0.0F, -5.304F, 0.0F),
                rotL(2.46F, 0.0F, -4.751F, 0.0F),
                rotL(2.48F, 0.0F, -4.22F, 0.0F),
                rotL(2.5F, 0.0F, -3.714F, 0.0F),
                rotL(2.52F, 0.0F, -3.234F, 0.0F),
                rotL(2.54F, 0.0F, -2.78F, 0.0F),
                rotL(2.56F, 0.0F, -2.355F, 0.0F),
                rotL(2.58F, 0.0F, -1.959F, 0.0F),
                rotL(2.6F, 0.0F, -1.591F, 0.0F),
                rotL(2.62F, 0.0F, -1.253F, 0.0F),
                rotL(2.64F, 0.0F, -0.945F, 0.0F),
                rotL(2.66F, 0.0F, -0.666F, 0.0F),
                rotL(2.68F, 0.0F, -0.417F, 0.0F),
                rotL(2.7F, 0.0F, -0.196F, 0.0F),
                rotL(2.72F, 0.0F, -0.004F, 0.0F),
                rotL(2.74F, 0.0F, 0.161F, 0.0F),
                rotL(2.76F, 0.0F, 0.299F, 0.0F),
                rotL(2.78F, 0.0F, 0.412F, 0.0F),
                rotL(2.8F, 0.0F, 0.501F, 0.0F),
                rotL(2.82F, 0.0F, 0.568F, 0.0F),
                rotL(2.84F, 0.0F, 0.613F, 0.0F),
                rotL(2.86F, 0.0F, 0.639F, 0.0F),
                rotL(2.88F, 0.0F, 0.647F, 0.0F),
                rotL(2.9F, 0.0F, 0.64F, 0.0F),
                rotL(2.92F, 0.0F, 0.619F, 0.0F),
                rotL(2.94F, 0.0F, 0.586F, 0.0F),
                rotL(2.96F, 0.0F, 0.543F, 0.0F),
                rotL(2.98F, 0.0F, 0.493F, 0.0F),
                rotL(3.08F, 0.0F, 0.197F, 0.0F),
                rotL(3.1F, 0.0F, 0.143F, 0.0F),
                rotL(3.12F, 0.0F, 0.096F, 0.0F),
                rotL(3.14F, 0.0F, 0.056F, 0.0F),
                rotL(3.16F, 0.0F, 0.026F, 0.0F),
                rotL(3.18F, 0.0F, 0.007F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_16(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(148);
            ch_16_p0(kfs);
            ch_16_p1(kfs);
            ch_16_p2(kfs);
            b.addAnimation("tail_5_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_17(AnimationDefinition.Builder b) {
            b.addAnimation("leg_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_18(AnimationDefinition.Builder b) {
            b.addAnimation("shin_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_19(AnimationDefinition.Builder b) {
            b.addAnimation("paw_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_20(AnimationDefinition.Builder b) {
            b.addAnimation("leg_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_21(AnimationDefinition.Builder b) {
            b.addAnimation("shin_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_22(AnimationDefinition.Builder b) {
            b.addAnimation("paw_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_23(AnimationDefinition.Builder b) {
            b.addAnimation("leg_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_24(AnimationDefinition.Builder b) {
            b.addAnimation("shin_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_25(AnimationDefinition.Builder b) {
            b.addAnimation("paw_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_26(AnimationDefinition.Builder b) {
            b.addAnimation("leg_br", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_27(AnimationDefinition.Builder b) {
            b.addAnimation("shin_br", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_28(AnimationDefinition.Builder b) {
            b.addAnimation("paw_br", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(3.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        static AnimationDefinition create() {
            AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(3.2F).looping();
            ch_0(b);
            ch_1(b);
            ch_2(b);
            ch_3(b);
            ch_4(b);
            ch_5(b);
            ch_6(b);
            ch_7(b);
            ch_8(b);
            ch_9(b);
            ch_10(b);
            ch_11(b);
            ch_12(b);
            ch_13(b);
            ch_14(b);
            ch_15(b);
            ch_16(b);
            ch_17(b);
            ch_18(b);
            ch_19(b);
            ch_20(b);
            ch_21(b);
            ch_22(b);
            ch_23(b);
            ch_24(b);
            ch_25(b);
            ch_26(b);
            ch_27(b);
            ch_28(b);
            return b.build();
        }
    }

    private static final class WalkAnimBuilder {
        private static void ch_0(AnimationDefinition.Builder b) {
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_1(AnimationDefinition.Builder b) {
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                posL(0.0F, 0.0F, -0.028F, 0.0F),
                posL(0.06F, 0.0F, -0.006F, 0.0F),
                posL(0.14F, 0.0F, 0.036F, 0.0F),
                posL(0.16F, 0.0F, 0.042F, 0.0F),
                posL(0.2F, 0.0F, 0.073F, 0.0F),
                posL(0.24F, 0.0F, 0.091F, 0.0F),
                posL(0.26F, 0.0F, 0.094F, 0.0F),
                posL(0.28F, 0.0F, 0.092F, 0.0F),
                posL(0.3F, 0.0F, 0.082F, 0.0F),
                posL(0.32F, 0.0F, 0.065F, 0.0F),
                posL(0.34F, 0.0F, 0.04F, 0.0F),
                posL(0.36F, 0.0F, 0.023F, 0.0F),
                posL(0.38F, 0.0F, 0.012F, 0.0F),
                posL(0.4F, 0.0F, -0.004F, 0.0F),
                posL(0.44F, 0.0F, -0.052F, 0.0F),
                posL(0.48F, 0.0F, -0.116F, 0.0F),
                posL(0.52F, 0.0F, -0.19F, 0.0F),
                posL(0.54F, 0.0F, -0.217F, 0.0F),
                posL(0.58F, 0.0F, -0.156F, 0.0F),
                posL(0.6F, 0.0F, -0.133F, 0.0F),
                posL(0.64F, 0.0F, -0.099F, 0.0F),
                posL(0.68F, 0.0F, -0.074F, 0.0F),
                posL(0.7F, 0.0F, -0.028F, 0.0F),
                posL(0.76F, 0.0F, -0.006F, 0.0F),
                posL(0.84F, 0.0F, 0.036F, 0.0F),
                posL(0.86F, 0.0F, 0.042F, 0.0F),
                posL(0.9F, 0.0F, 0.073F, 0.0F),
                posL(0.94F, 0.0F, 0.091F, 0.0F),
                posL(0.96F, 0.0F, 0.094F, 0.0F),
                posL(0.98F, 0.0F, 0.092F, 0.0F),
                posL(1.0F, 0.0F, 0.082F, 0.0F),
                posL(1.02F, 0.0F, 0.065F, 0.0F),
                posL(1.04F, 0.0F, 0.04F, 0.0F),
                posL(1.06F, 0.0F, 0.023F, 0.0F),
                posL(1.08F, 0.0F, 0.012F, 0.0F),
                posL(1.1F, 0.0F, -0.004F, 0.0F),
                posL(1.14F, 0.0F, -0.052F, 0.0F),
                posL(1.18F, 0.0F, -0.116F, 0.0F),
                posL(1.22F, 0.0F, -0.19F, 0.0F),
                posL(1.24F, 0.0F, -0.217F, 0.0F),
                posL(1.26F, 0.0F, -0.184F, 0.0F),
                posL(1.28F, 0.0F, -0.156F, 0.0F),
                posL(1.3F, 0.0F, -0.133F, 0.0F),
                posL(1.34F, 0.0F, -0.099F, 0.0F),
                posL(1.38F, 0.0F, -0.074F, 0.0F),
                posL(1.4F, 0.0F, -0.028F, 0.0F)
            ));
        }
        private static void ch_2_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 2.5F),
                rotL(0.02F, 0.0F, -0.852F, 2.49F),
                rotL(0.04F, 0.0F, -1.696F, 2.46F),
                rotL(0.06F, 0.0F, -2.527F, 2.41F),
                rotL(0.08F, 0.0F, -3.338F, 2.341F),
                rotL(0.1F, 0.0F, -4.122F, 2.252F),
                rotL(0.12F, 0.0F, -4.873F, 2.146F),
                rotL(0.14F, 0.0F, -5.584F, 2.023F),
                rotL(0.16F, 0.0F, -6.25F, 1.883F),
                rotL(0.18F, 0.0F, -6.867F, 1.728F),
                rotL(0.2F, 0.0F, -7.427F, 1.559F),
                rotL(0.22F, 0.0F, -7.928F, 1.377F),
                rotL(0.24F, 0.0F, -8.366F, 1.185F),
                rotL(0.26F, 0.0F, -8.736F, 0.983F),
                rotL(0.28F, 0.0F, -9.035F, 0.773F),
                rotL(0.3F, 0.0F, -9.262F, 0.556F),
                rotL(0.32F, 0.0F, -9.414F, 0.336F),
                rotL(0.34F, 0.0F, -9.49F, 0.112F),
                rotL(0.36F, 0.0F, -9.49F, -0.112F),
                rotL(0.38F, 0.0F, -9.414F, -0.336F),
                rotL(0.4F, 0.0F, -9.262F, -0.556F),
                rotL(0.42F, 0.0F, -9.035F, -0.773F),
                rotL(0.44F, 0.0F, -8.736F, -0.983F),
                rotL(0.46F, 0.0F, -8.366F, -1.185F),
                rotL(0.48F, 0.0F, -7.928F, -1.377F),
                rotL(0.5F, 0.0F, -7.427F, -1.559F),
                rotL(0.52F, 0.0F, -6.867F, -1.728F),
                rotL(0.54F, 0.0F, -6.25F, -1.883F),
                rotL(0.56F, 0.0F, -5.584F, -2.023F),
                rotL(0.58F, 0.0F, -4.873F, -2.146F),
                rotL(0.6F, 0.0F, -4.122F, -2.252F),
                rotL(0.62F, 0.0F, -3.338F, -2.341F),
                rotL(0.64F, 0.0F, -2.527F, -2.41F),
                rotL(0.66F, 0.0F, -1.696F, -2.46F),
                rotL(0.68F, 0.0F, -0.852F, -2.49F),
                rotL(0.7F, 0.0F, 0.0F, -2.5F),
                rotL(0.72F, 0.0F, 0.852F, -2.49F),
                rotL(0.74F, 0.0F, 1.696F, -2.46F),
                rotL(0.76F, 0.0F, 2.527F, -2.41F),
                rotL(0.78F, 0.0F, 3.338F, -2.341F),
                rotL(0.8F, 0.0F, 4.122F, -2.252F),
                rotL(0.82F, 0.0F, 4.873F, -2.146F),
                rotL(0.84F, 0.0F, 5.584F, -2.023F),
                rotL(0.86F, 0.0F, 6.25F, -1.883F),
                rotL(0.88F, 0.0F, 6.867F, -1.728F),
                rotL(0.9F, 0.0F, 7.427F, -1.559F),
                rotL(0.92F, 0.0F, 7.928F, -1.377F),
                rotL(0.94F, 0.0F, 8.366F, -1.185F),
                rotL(0.96F, 0.0F, 8.736F, -0.983F),
                rotL(0.98F, 0.0F, 9.035F, -0.773F)
            ));
        }
        private static void ch_2_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 0.0F, 9.262F, -0.556F),
                rotL(1.02F, 0.0F, 9.414F, -0.336F),
                rotL(1.04F, 0.0F, 9.49F, -0.112F),
                rotL(1.06F, 0.0F, 9.49F, 0.112F),
                rotL(1.08F, 0.0F, 9.414F, 0.336F),
                rotL(1.1F, 0.0F, 9.262F, 0.556F),
                rotL(1.12F, 0.0F, 9.035F, 0.773F),
                rotL(1.14F, 0.0F, 8.736F, 0.983F),
                rotL(1.16F, 0.0F, 8.366F, 1.185F),
                rotL(1.18F, 0.0F, 7.928F, 1.377F),
                rotL(1.2F, 0.0F, 7.427F, 1.559F),
                rotL(1.22F, 0.0F, 6.867F, 1.728F),
                rotL(1.24F, 0.0F, 6.25F, 1.883F),
                rotL(1.26F, 0.0F, 5.584F, 2.023F),
                rotL(1.28F, 0.0F, 4.873F, 2.146F),
                rotL(1.3F, 0.0F, 4.122F, 2.252F),
                rotL(1.32F, 0.0F, 3.338F, 2.341F),
                rotL(1.34F, 0.0F, 2.527F, 2.41F),
                rotL(1.36F, 0.0F, 1.696F, 2.46F),
                rotL(1.38F, 0.0F, 0.852F, 2.49F),
                rotL(1.4F, 0.0F, 0.0F, 2.5F)
            ));
        }
        private static void ch_2(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(71);
            ch_2_p0(kfs);
            ch_2_p1(kfs);
            b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_3(AnimationDefinition.Builder b) {
            b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.POSITION,
                posL(0.0F, 0.0F, 0.0F, 0.0F),
                posL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_4_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, -6.354F, -1.5F),
                rotL(0.02F, 0.0F, -5.58F, -1.494F),
                rotL(0.04F, 0.0F, -4.76F, -1.476F),
                rotL(0.06F, 0.0F, -3.902F, -1.446F),
                rotL(0.08F, 0.0F, -3.012F, -1.404F),
                rotL(0.1F, 0.0F, -2.098F, -1.351F),
                rotL(0.12F, 0.0F, -1.168F, -1.288F),
                rotL(0.14F, 0.0F, -0.228F, -1.214F),
                rotL(0.16F, 0.0F, 0.714F, -1.13F),
                rotL(0.18F, 0.0F, 1.65F, -1.037F),
                rotL(0.2F, 0.0F, 2.573F, -0.935F),
                rotL(0.22F, 0.0F, 3.475F, -0.826F),
                rotL(0.24F, 0.0F, 4.35F, -0.711F),
                rotL(0.26F, 0.0F, 5.189F, -0.59F),
                rotL(0.28F, 0.0F, 5.986F, -0.464F),
                rotL(0.3F, 0.0F, 6.735F, -0.334F),
                rotL(0.32F, 0.0F, 7.43F, -0.201F),
                rotL(0.34F, 0.0F, 8.065F, -0.067F),
                rotL(0.36F, 0.0F, 8.636F, 0.067F),
                rotL(0.38F, 0.0F, 9.136F, 0.201F),
                rotL(0.4F, 0.0F, 9.563F, 0.334F),
                rotL(0.42F, 0.0F, 9.913F, 0.464F),
                rotL(0.44F, 0.0F, 10.184F, 0.59F),
                rotL(0.46F, 0.0F, 10.372F, 0.711F),
                rotL(0.48F, 0.0F, 10.477F, 0.826F),
                rotL(0.5F, 0.0F, 10.497F, 0.935F),
                rotL(0.52F, 0.0F, 10.433F, 1.037F),
                rotL(0.54F, 0.0F, 10.285F, 1.13F),
                rotL(0.56F, 0.0F, 10.054F, 1.214F),
                rotL(0.58F, 0.0F, 9.742F, 1.288F),
                rotL(0.6F, 0.0F, 9.352F, 1.351F),
                rotL(0.62F, 0.0F, 8.886F, 1.404F),
                rotL(0.64F, 0.0F, 8.349F, 1.446F),
                rotL(0.66F, 0.0F, 7.745F, 1.476F),
                rotL(0.68F, 0.0F, 7.078F, 1.494F),
                rotL(0.7F, 0.0F, 6.354F, 1.5F),
                rotL(0.72F, 0.0F, 5.58F, 1.494F),
                rotL(0.74F, 0.0F, 4.76F, 1.476F),
                rotL(0.76F, 0.0F, 3.902F, 1.446F),
                rotL(0.78F, 0.0F, 3.012F, 1.404F),
                rotL(0.8F, 0.0F, 2.098F, 1.351F),
                rotL(0.82F, 0.0F, 1.168F, 1.288F),
                rotL(0.84F, 0.0F, 0.228F, 1.214F),
                rotL(0.86F, 0.0F, -0.714F, 1.13F),
                rotL(0.88F, 0.0F, -1.65F, 1.037F),
                rotL(0.9F, 0.0F, -2.573F, 0.935F),
                rotL(0.92F, 0.0F, -3.475F, 0.826F),
                rotL(0.94F, 0.0F, -4.35F, 0.711F),
                rotL(0.96F, 0.0F, -5.189F, 0.59F),
                rotL(0.98F, 0.0F, -5.986F, 0.464F)
            ));
        }
        private static void ch_4_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 0.0F, -6.735F, 0.334F),
                rotL(1.02F, 0.0F, -7.43F, 0.201F),
                rotL(1.04F, 0.0F, -8.065F, 0.067F),
                rotL(1.06F, 0.0F, -8.636F, -0.067F),
                rotL(1.08F, 0.0F, -9.136F, -0.201F),
                rotL(1.1F, 0.0F, -9.563F, -0.334F),
                rotL(1.12F, 0.0F, -9.913F, -0.464F),
                rotL(1.14F, 0.0F, -10.184F, -0.59F),
                rotL(1.16F, 0.0F, -10.372F, -0.711F),
                rotL(1.18F, 0.0F, -10.477F, -0.826F),
                rotL(1.2F, 0.0F, -10.497F, -0.935F),
                rotL(1.22F, 0.0F, -10.433F, -1.037F),
                rotL(1.24F, 0.0F, -10.285F, -1.13F),
                rotL(1.26F, 0.0F, -10.054F, -1.214F),
                rotL(1.28F, 0.0F, -9.742F, -1.288F),
                rotL(1.3F, 0.0F, -9.352F, -1.351F),
                rotL(1.32F, 0.0F, -8.886F, -1.404F),
                rotL(1.34F, 0.0F, -8.349F, -1.446F),
                rotL(1.36F, 0.0F, -7.745F, -1.476F),
                rotL(1.38F, 0.0F, -7.078F, -1.494F),
                rotL(1.4F, 0.0F, -6.354F, -1.5F)
            ));
        }
        private static void ch_4(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(71);
            ch_4_p0(kfs);
            ch_4_p1(kfs);
            b.addAnimation("mid_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_5_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, -11.081F, -2.5F),
                rotL(0.02F, 0.0F, -10.761F, -2.49F),
                rotL(0.04F, 0.0F, -10.354F, -2.46F),
                rotL(0.06F, 0.0F, -9.863F, -2.41F),
                rotL(0.08F, 0.0F, -9.293F, -2.341F),
                rotL(0.1F, 0.0F, -8.649F, -2.252F),
                rotL(0.12F, 0.0F, -7.935F, -2.146F),
                rotL(0.14F, 0.0F, -7.156F, -2.023F),
                rotL(0.16F, 0.0F, -6.321F, -1.883F),
                rotL(0.18F, 0.0F, -5.434F, -1.728F),
                rotL(0.2F, 0.0F, -4.504F, -1.559F),
                rotL(0.22F, 0.0F, -3.537F, -1.377F),
                rotL(0.24F, 0.0F, -2.542F, -1.185F),
                rotL(0.26F, 0.0F, -1.526F, -0.983F),
                rotL(0.28F, 0.0F, -0.499F, -0.773F),
                rotL(0.32F, 0.0F, 1.561F, -0.336F),
                rotL(0.34F, 0.0F, 2.576F, -0.112F),
                rotL(0.36F, 0.0F, 3.57F, 0.112F),
                rotL(0.38F, 0.0F, 4.536F, 0.336F),
                rotL(0.4F, 0.0F, 5.465F, 0.556F),
                rotL(0.42F, 0.0F, 6.35F, 0.773F),
                rotL(0.44F, 0.0F, 7.184F, 0.983F),
                rotL(0.46F, 0.0F, 7.96F, 1.185F),
                rotL(0.48F, 0.0F, 8.672F, 1.377F),
                rotL(0.5F, 0.0F, 9.314F, 1.559F),
                rotL(0.52F, 0.0F, 9.881F, 1.728F),
                rotL(0.54F, 0.0F, 10.369F, 1.883F),
                rotL(0.56F, 0.0F, 10.773F, 2.023F),
                rotL(0.58F, 0.0F, 11.09F, 2.146F),
                rotL(0.6F, 0.0F, 11.318F, 2.252F),
                rotL(0.62F, 0.0F, 11.455F, 2.341F),
                rotL(0.64F, 0.0F, 11.5F, 2.41F),
                rotL(0.66F, 0.0F, 11.452F, 2.46F),
                rotL(0.68F, 0.0F, 11.312F, 2.49F),
                rotL(0.7F, 0.0F, 11.081F, 2.5F),
                rotL(0.72F, 0.0F, 10.761F, 2.49F),
                rotL(0.74F, 0.0F, 10.354F, 2.46F),
                rotL(0.76F, 0.0F, 9.863F, 2.41F),
                rotL(0.78F, 0.0F, 9.293F, 2.341F),
                rotL(0.8F, 0.0F, 8.649F, 2.252F),
                rotL(0.82F, 0.0F, 7.935F, 2.146F),
                rotL(0.84F, 0.0F, 7.156F, 2.023F),
                rotL(0.86F, 0.0F, 6.321F, 1.883F),
                rotL(0.88F, 0.0F, 5.434F, 1.728F),
                rotL(0.9F, 0.0F, 4.504F, 1.559F),
                rotL(0.92F, 0.0F, 3.537F, 1.377F),
                rotL(0.94F, 0.0F, 2.542F, 1.185F),
                rotL(0.96F, 0.0F, 1.526F, 0.983F),
                rotL(0.98F, 0.0F, 0.499F, 0.773F),
                rotL(1.02F, 0.0F, -1.561F, 0.336F)
            ));
        }
        private static void ch_5_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.04F, 0.0F, -2.576F, 0.112F),
                rotL(1.06F, 0.0F, -3.57F, -0.112F),
                rotL(1.08F, 0.0F, -4.536F, -0.336F),
                rotL(1.1F, 0.0F, -5.465F, -0.556F),
                rotL(1.12F, 0.0F, -6.35F, -0.773F),
                rotL(1.14F, 0.0F, -7.184F, -0.983F),
                rotL(1.16F, 0.0F, -7.96F, -1.185F),
                rotL(1.18F, 0.0F, -8.672F, -1.377F),
                rotL(1.2F, 0.0F, -9.314F, -1.559F),
                rotL(1.22F, 0.0F, -9.881F, -1.728F),
                rotL(1.24F, 0.0F, -10.369F, -1.883F),
                rotL(1.26F, 0.0F, -10.773F, -2.023F),
                rotL(1.28F, 0.0F, -11.09F, -2.146F),
                rotL(1.3F, 0.0F, -11.318F, -2.252F),
                rotL(1.32F, 0.0F, -11.455F, -2.341F),
                rotL(1.34F, 0.0F, -11.5F, -2.41F),
                rotL(1.36F, 0.0F, -11.452F, -2.46F),
                rotL(1.38F, 0.0F, -11.312F, -2.49F),
                rotL(1.4F, 0.0F, -11.081F, -2.5F)
            ));
        }
        private static void ch_5(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(69);
            ch_5_p0(kfs);
            ch_5_p1(kfs);
            b.addAnimation("pelvis_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_6_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.04F, 0.0F, 0.933F, 0.0F),
                rotL(0.06F, 0.0F, 1.39F, 0.0F),
                rotL(0.08F, 0.0F, 1.836F, 0.0F),
                rotL(0.1F, 0.0F, 2.267F, 0.0F),
                rotL(0.12F, 0.0F, 2.68F, 0.0F),
                rotL(0.14F, 0.0F, 3.071F, 0.0F),
                rotL(0.16F, 0.0F, 3.438F, 0.0F),
                rotL(0.18F, 0.0F, 3.777F, 0.0F),
                rotL(0.2F, 0.0F, 4.085F, 0.0F),
                rotL(0.22F, 0.0F, 4.361F, 0.0F),
                rotL(0.24F, 0.0F, 4.601F, 0.0F),
                rotL(0.26F, 0.0F, 4.805F, 0.0F),
                rotL(0.28F, 0.0F, 4.969F, 0.0F),
                rotL(0.3F, 0.0F, 5.094F, 0.0F),
                rotL(0.32F, 0.0F, 5.178F, 0.0F),
                rotL(0.34F, 0.0F, 5.22F, 0.0F),
                rotL(0.36F, 0.0F, 5.22F, 0.0F),
                rotL(0.38F, 0.0F, 5.178F, 0.0F),
                rotL(0.4F, 0.0F, 5.094F, 0.0F),
                rotL(0.42F, 0.0F, 4.969F, 0.0F),
                rotL(0.44F, 0.0F, 4.805F, 0.0F),
                rotL(0.46F, 0.0F, 4.601F, 0.0F),
                rotL(0.48F, 0.0F, 4.361F, 0.0F),
                rotL(0.5F, 0.0F, 4.085F, 0.0F),
                rotL(0.52F, 0.0F, 3.777F, 0.0F),
                rotL(0.54F, 0.0F, 3.438F, 0.0F),
                rotL(0.56F, 0.0F, 3.071F, 0.0F),
                rotL(0.58F, 0.0F, 2.68F, 0.0F),
                rotL(0.6F, 0.0F, 2.267F, 0.0F),
                rotL(0.62F, 0.0F, 1.836F, 0.0F),
                rotL(0.64F, 0.0F, 1.39F, 0.0F),
                rotL(0.66F, 0.0F, 0.933F, 0.0F),
                rotL(0.74F, 0.0F, -0.933F, 0.0F),
                rotL(0.76F, 0.0F, -1.39F, 0.0F),
                rotL(0.78F, 0.0F, -1.836F, 0.0F),
                rotL(0.8F, 0.0F, -2.267F, 0.0F),
                rotL(0.82F, 0.0F, -2.68F, 0.0F),
                rotL(0.84F, 0.0F, -3.071F, 0.0F),
                rotL(0.86F, 0.0F, -3.438F, 0.0F),
                rotL(0.88F, 0.0F, -3.777F, 0.0F),
                rotL(0.9F, 0.0F, -4.085F, 0.0F),
                rotL(0.92F, 0.0F, -4.361F, 0.0F),
                rotL(0.94F, 0.0F, -4.601F, 0.0F),
                rotL(0.96F, 0.0F, -4.805F, 0.0F),
                rotL(0.98F, 0.0F, -4.969F, 0.0F),
                rotL(1.0F, 0.0F, -5.094F, 0.0F),
                rotL(1.02F, 0.0F, -5.178F, 0.0F),
                rotL(1.04F, 0.0F, -5.22F, 0.0F),
                rotL(1.06F, 0.0F, -5.22F, 0.0F)
            ));
        }
        private static void ch_6_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.08F, 0.0F, -5.178F, 0.0F),
                rotL(1.1F, 0.0F, -5.094F, 0.0F),
                rotL(1.12F, 0.0F, -4.969F, 0.0F),
                rotL(1.14F, 0.0F, -4.805F, 0.0F),
                rotL(1.16F, 0.0F, -4.601F, 0.0F),
                rotL(1.18F, 0.0F, -4.361F, 0.0F),
                rotL(1.2F, 0.0F, -4.085F, 0.0F),
                rotL(1.22F, 0.0F, -3.777F, 0.0F),
                rotL(1.24F, 0.0F, -3.438F, 0.0F),
                rotL(1.26F, 0.0F, -3.071F, 0.0F),
                rotL(1.28F, 0.0F, -2.68F, 0.0F),
                rotL(1.3F, 0.0F, -2.267F, 0.0F),
                rotL(1.32F, 0.0F, -1.836F, 0.0F),
                rotL(1.34F, 0.0F, -1.39F, 0.0F),
                rotL(1.36F, 0.0F, -0.933F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_6(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(66);
            ch_6_p0(kfs);
            ch_6_p1(kfs);
            b.addAnimation("neck_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_7_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 1.5F, 0.0F, -1.5F),
                rotL(0.02F, 1.476F, 0.383F, -1.494F),
                rotL(0.04F, 1.404F, 0.763F, -1.476F),
                rotL(0.06F, 1.288F, 1.137F, -1.446F),
                rotL(0.08F, 1.13F, 1.502F, -1.404F),
                rotL(0.1F, 0.935F, 1.855F, -1.351F),
                rotL(0.12F, 0.711F, 2.193F, -1.288F),
                rotL(0.14F, 0.464F, 2.513F, -1.214F),
                rotL(0.16F, 0.201F, 2.813F, -1.13F),
                rotL(0.18F, -0.067F, 3.09F, -1.037F),
                rotL(0.2F, -0.334F, 3.342F, -0.935F),
                rotL(0.22F, -0.59F, 3.568F, -0.826F),
                rotL(0.24F, -0.826F, 3.765F, -0.711F),
                rotL(0.26F, -1.037F, 3.931F, -0.59F),
                rotL(0.28F, -1.214F, 4.066F, -0.464F),
                rotL(0.3F, -1.351F, 4.168F, -0.334F),
                rotL(0.32F, -1.446F, 4.236F, -0.201F),
                rotL(0.34F, -1.494F, 4.271F, -0.067F),
                rotL(0.36F, -1.494F, 4.271F, 0.067F),
                rotL(0.38F, -1.446F, 4.236F, 0.201F),
                rotL(0.4F, -1.351F, 4.168F, 0.334F),
                rotL(0.42F, -1.214F, 4.066F, 0.464F),
                rotL(0.44F, -1.037F, 3.931F, 0.59F),
                rotL(0.46F, -0.826F, 3.765F, 0.711F),
                rotL(0.48F, -0.59F, 3.568F, 0.826F),
                rotL(0.5F, -0.334F, 3.342F, 0.935F),
                rotL(0.52F, -0.067F, 3.09F, 1.037F),
                rotL(0.54F, 0.201F, 2.813F, 1.13F),
                rotL(0.56F, 0.464F, 2.513F, 1.214F),
                rotL(0.58F, 0.711F, 2.193F, 1.288F),
                rotL(0.6F, 0.935F, 1.855F, 1.351F),
                rotL(0.62F, 1.13F, 1.502F, 1.404F),
                rotL(0.64F, 1.288F, 1.137F, 1.446F),
                rotL(0.66F, 1.404F, 0.763F, 1.476F),
                rotL(0.68F, 1.476F, 0.383F, 1.494F),
                rotL(0.7F, 1.5F, 0.0F, 1.5F),
                rotL(0.72F, 1.476F, -0.383F, 1.494F),
                rotL(0.74F, 1.404F, -0.763F, 1.476F),
                rotL(0.76F, 1.288F, -1.137F, 1.446F),
                rotL(0.78F, 1.13F, -1.502F, 1.404F),
                rotL(0.8F, 0.935F, -1.855F, 1.351F),
                rotL(0.82F, 0.711F, -2.193F, 1.288F),
                rotL(0.84F, 0.464F, -2.513F, 1.214F),
                rotL(0.86F, 0.201F, -2.813F, 1.13F),
                rotL(0.88F, -0.067F, -3.09F, 1.037F),
                rotL(0.9F, -0.334F, -3.342F, 0.935F),
                rotL(0.92F, -0.59F, -3.568F, 0.826F),
                rotL(0.94F, -0.826F, -3.765F, 0.711F),
                rotL(0.96F, -1.037F, -3.931F, 0.59F),
                rotL(0.98F, -1.214F, -4.066F, 0.464F)
            ));
        }
        private static void ch_7_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -1.351F, -4.168F, 0.334F),
                rotL(1.02F, -1.446F, -4.236F, 0.201F),
                rotL(1.04F, -1.494F, -4.271F, 0.067F),
                rotL(1.06F, -1.494F, -4.271F, -0.067F),
                rotL(1.08F, -1.446F, -4.236F, -0.201F),
                rotL(1.1F, -1.351F, -4.168F, -0.334F),
                rotL(1.12F, -1.214F, -4.066F, -0.464F),
                rotL(1.14F, -1.037F, -3.931F, -0.59F),
                rotL(1.16F, -0.826F, -3.765F, -0.711F),
                rotL(1.18F, -0.59F, -3.568F, -0.826F),
                rotL(1.2F, -0.334F, -3.342F, -0.935F),
                rotL(1.22F, -0.067F, -3.09F, -1.037F),
                rotL(1.24F, 0.201F, -2.813F, -1.13F),
                rotL(1.26F, 0.464F, -2.513F, -1.214F),
                rotL(1.28F, 0.711F, -2.193F, -1.288F),
                rotL(1.3F, 0.935F, -1.855F, -1.351F),
                rotL(1.32F, 1.13F, -1.502F, -1.404F),
                rotL(1.34F, 1.288F, -1.137F, -1.446F),
                rotL(1.36F, 1.404F, -0.763F, -1.476F),
                rotL(1.38F, 1.476F, -0.383F, -1.494F),
                rotL(1.4F, 1.5F, 0.0F, -1.5F)
            ));
        }
        private static void ch_7(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(71);
            ch_7_p0(kfs);
            ch_7_p1(kfs);
            b.addAnimation("head_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_8_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -2.5F, 0.0F, 0.0F),
                rotL(0.02F, -2.946F, 0.0F, 0.0F),
                rotL(0.04F, -3.378F, 0.0F, 0.0F),
                rotL(0.06F, -3.782F, 0.0F, 0.0F),
                rotL(0.08F, -4.145F, 0.0F, 0.0F),
                rotL(0.1F, -4.455F, 0.0F, 0.0F),
                rotL(0.12F, -4.701F, 0.0F, 0.0F),
                rotL(0.14F, -4.878F, 0.0F, 0.0F),
                rotL(0.16F, -4.977F, 0.0F, 0.0F),
                rotL(0.18F, -4.997F, 0.0F, 0.0F),
                rotL(0.2F, -4.937F, 0.0F, 0.0F),
                rotL(0.22F, -4.799F, 0.0F, 0.0F),
                rotL(0.24F, -4.586F, 0.0F, 0.0F),
                rotL(0.26F, -4.307F, 0.0F, 0.0F),
                rotL(0.28F, -3.969F, 0.0F, 0.0F),
                rotL(0.3F, -3.585F, 0.0F, 0.0F),
                rotL(0.32F, -3.165F, 0.0F, 0.0F),
                rotL(0.34F, -2.724F, 0.0F, 0.0F),
                rotL(0.36F, -2.276F, 0.0F, 0.0F),
                rotL(0.38F, -1.835F, 0.0F, 0.0F),
                rotL(0.4F, -1.415F, 0.0F, 0.0F),
                rotL(0.42F, -1.031F, 0.0F, 0.0F),
                rotL(0.44F, -0.693F, 0.0F, 0.0F),
                rotL(0.46F, -0.414F, 0.0F, 0.0F),
                rotL(0.48F, -0.201F, 0.0F, 0.0F),
                rotL(0.5F, -0.063F, 0.0F, 0.0F),
                rotL(0.52F, -0.003F, 0.0F, 0.0F),
                rotL(0.54F, -0.023F, 0.0F, 0.0F),
                rotL(0.56F, -0.122F, 0.0F, 0.0F),
                rotL(0.58F, -0.299F, 0.0F, 0.0F),
                rotL(0.6F, -0.545F, 0.0F, 0.0F),
                rotL(0.62F, -0.855F, 0.0F, 0.0F),
                rotL(0.64F, -1.218F, 0.0F, 0.0F),
                rotL(0.66F, -1.622F, 0.0F, 0.0F),
                rotL(0.68F, -2.054F, 0.0F, 0.0F),
                rotL(0.72F, -2.946F, 0.0F, 0.0F),
                rotL(0.74F, -3.378F, 0.0F, 0.0F),
                rotL(0.76F, -3.782F, 0.0F, 0.0F),
                rotL(0.78F, -4.145F, 0.0F, 0.0F),
                rotL(0.8F, -4.455F, 0.0F, 0.0F),
                rotL(0.82F, -4.701F, 0.0F, 0.0F),
                rotL(0.84F, -4.878F, 0.0F, 0.0F),
                rotL(0.86F, -4.977F, 0.0F, 0.0F),
                rotL(0.88F, -4.997F, 0.0F, 0.0F),
                rotL(0.9F, -4.937F, 0.0F, 0.0F),
                rotL(0.92F, -4.799F, 0.0F, 0.0F),
                rotL(0.94F, -4.586F, 0.0F, 0.0F),
                rotL(0.96F, -4.307F, 0.0F, 0.0F),
                rotL(0.98F, -3.969F, 0.0F, 0.0F),
                rotL(1.0F, -3.585F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.02F, -3.165F, 0.0F, 0.0F),
                rotL(1.04F, -2.724F, 0.0F, 0.0F),
                rotL(1.06F, -2.276F, 0.0F, 0.0F),
                rotL(1.08F, -1.835F, 0.0F, 0.0F),
                rotL(1.1F, -1.415F, 0.0F, 0.0F),
                rotL(1.12F, -1.031F, 0.0F, 0.0F),
                rotL(1.14F, -0.693F, 0.0F, 0.0F),
                rotL(1.16F, -0.414F, 0.0F, 0.0F),
                rotL(1.18F, -0.201F, 0.0F, 0.0F),
                rotL(1.2F, -0.063F, 0.0F, 0.0F),
                rotL(1.22F, -0.003F, 0.0F, 0.0F),
                rotL(1.24F, -0.023F, 0.0F, 0.0F),
                rotL(1.26F, -0.122F, 0.0F, 0.0F),
                rotL(1.28F, -0.299F, 0.0F, 0.0F),
                rotL(1.3F, -0.545F, 0.0F, 0.0F),
                rotL(1.32F, -0.855F, 0.0F, 0.0F),
                rotL(1.34F, -1.218F, 0.0F, 0.0F),
                rotL(1.36F, -1.622F, 0.0F, 0.0F),
                rotL(1.38F, -2.054F, 0.0F, 0.0F),
                rotL(1.4F, -2.5F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(70);
            ch_8_p0(kfs);
            ch_8_p1(kfs);
            b.addAnimation("jaw_ul_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_9_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -2.5F, 0.0F, 0.0F),
                rotL(0.02F, -2.946F, 0.0F, 0.0F),
                rotL(0.04F, -3.378F, 0.0F, 0.0F),
                rotL(0.06F, -3.782F, 0.0F, 0.0F),
                rotL(0.08F, -4.145F, 0.0F, 0.0F),
                rotL(0.1F, -4.455F, 0.0F, 0.0F),
                rotL(0.12F, -4.701F, 0.0F, 0.0F),
                rotL(0.14F, -4.878F, 0.0F, 0.0F),
                rotL(0.16F, -4.977F, 0.0F, 0.0F),
                rotL(0.18F, -4.997F, 0.0F, 0.0F),
                rotL(0.2F, -4.937F, 0.0F, 0.0F),
                rotL(0.22F, -4.799F, 0.0F, 0.0F),
                rotL(0.24F, -4.586F, 0.0F, 0.0F),
                rotL(0.26F, -4.307F, 0.0F, 0.0F),
                rotL(0.28F, -3.969F, 0.0F, 0.0F),
                rotL(0.3F, -3.585F, 0.0F, 0.0F),
                rotL(0.32F, -3.165F, 0.0F, 0.0F),
                rotL(0.34F, -2.724F, 0.0F, 0.0F),
                rotL(0.36F, -2.276F, 0.0F, 0.0F),
                rotL(0.38F, -1.835F, 0.0F, 0.0F),
                rotL(0.4F, -1.415F, 0.0F, 0.0F),
                rotL(0.42F, -1.031F, 0.0F, 0.0F),
                rotL(0.44F, -0.693F, 0.0F, 0.0F),
                rotL(0.46F, -0.414F, 0.0F, 0.0F),
                rotL(0.48F, -0.201F, 0.0F, 0.0F),
                rotL(0.5F, -0.063F, 0.0F, 0.0F),
                rotL(0.52F, -0.003F, 0.0F, 0.0F),
                rotL(0.54F, -0.023F, 0.0F, 0.0F),
                rotL(0.56F, -0.122F, 0.0F, 0.0F),
                rotL(0.58F, -0.299F, 0.0F, 0.0F),
                rotL(0.6F, -0.545F, 0.0F, 0.0F),
                rotL(0.62F, -0.855F, 0.0F, 0.0F),
                rotL(0.64F, -1.218F, 0.0F, 0.0F),
                rotL(0.66F, -1.622F, 0.0F, 0.0F),
                rotL(0.68F, -2.054F, 0.0F, 0.0F),
                rotL(0.72F, -2.946F, 0.0F, 0.0F),
                rotL(0.74F, -3.378F, 0.0F, 0.0F),
                rotL(0.76F, -3.782F, 0.0F, 0.0F),
                rotL(0.78F, -4.145F, 0.0F, 0.0F),
                rotL(0.8F, -4.455F, 0.0F, 0.0F),
                rotL(0.82F, -4.701F, 0.0F, 0.0F),
                rotL(0.84F, -4.878F, 0.0F, 0.0F),
                rotL(0.86F, -4.977F, 0.0F, 0.0F),
                rotL(0.88F, -4.997F, 0.0F, 0.0F),
                rotL(0.9F, -4.937F, 0.0F, 0.0F),
                rotL(0.92F, -4.799F, 0.0F, 0.0F),
                rotL(0.94F, -4.586F, 0.0F, 0.0F),
                rotL(0.96F, -4.307F, 0.0F, 0.0F),
                rotL(0.98F, -3.969F, 0.0F, 0.0F),
                rotL(1.0F, -3.585F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.02F, -3.165F, 0.0F, 0.0F),
                rotL(1.04F, -2.724F, 0.0F, 0.0F),
                rotL(1.06F, -2.276F, 0.0F, 0.0F),
                rotL(1.08F, -1.835F, 0.0F, 0.0F),
                rotL(1.1F, -1.415F, 0.0F, 0.0F),
                rotL(1.12F, -1.031F, 0.0F, 0.0F),
                rotL(1.14F, -0.693F, 0.0F, 0.0F),
                rotL(1.16F, -0.414F, 0.0F, 0.0F),
                rotL(1.18F, -0.201F, 0.0F, 0.0F),
                rotL(1.2F, -0.063F, 0.0F, 0.0F),
                rotL(1.22F, -0.003F, 0.0F, 0.0F),
                rotL(1.24F, -0.023F, 0.0F, 0.0F),
                rotL(1.26F, -0.122F, 0.0F, 0.0F),
                rotL(1.28F, -0.299F, 0.0F, 0.0F),
                rotL(1.3F, -0.545F, 0.0F, 0.0F),
                rotL(1.32F, -0.855F, 0.0F, 0.0F),
                rotL(1.34F, -1.218F, 0.0F, 0.0F),
                rotL(1.36F, -1.622F, 0.0F, 0.0F),
                rotL(1.38F, -2.054F, 0.0F, 0.0F),
                rotL(1.4F, -2.5F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(70);
            ch_9_p0(kfs);
            ch_9_p1(kfs);
            b.addAnimation("jaw_ur_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_10_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -2.5F, 0.0F, 0.0F),
                rotL(0.02F, -2.946F, 0.0F, 0.0F),
                rotL(0.04F, -3.378F, 0.0F, 0.0F),
                rotL(0.06F, -3.782F, 0.0F, 0.0F),
                rotL(0.08F, -4.145F, 0.0F, 0.0F),
                rotL(0.1F, -4.455F, 0.0F, 0.0F),
                rotL(0.12F, -4.701F, 0.0F, 0.0F),
                rotL(0.14F, -4.878F, 0.0F, 0.0F),
                rotL(0.16F, -4.977F, 0.0F, 0.0F),
                rotL(0.18F, -4.997F, 0.0F, 0.0F),
                rotL(0.2F, -4.937F, 0.0F, 0.0F),
                rotL(0.22F, -4.799F, 0.0F, 0.0F),
                rotL(0.24F, -4.586F, 0.0F, 0.0F),
                rotL(0.26F, -4.307F, 0.0F, 0.0F),
                rotL(0.28F, -3.969F, 0.0F, 0.0F),
                rotL(0.3F, -3.585F, 0.0F, 0.0F),
                rotL(0.32F, -3.165F, 0.0F, 0.0F),
                rotL(0.34F, -2.724F, 0.0F, 0.0F),
                rotL(0.36F, -2.276F, 0.0F, 0.0F),
                rotL(0.38F, -1.835F, 0.0F, 0.0F),
                rotL(0.4F, -1.415F, 0.0F, 0.0F),
                rotL(0.42F, -1.031F, 0.0F, 0.0F),
                rotL(0.44F, -0.693F, 0.0F, 0.0F),
                rotL(0.46F, -0.414F, 0.0F, 0.0F),
                rotL(0.48F, -0.201F, 0.0F, 0.0F),
                rotL(0.5F, -0.063F, 0.0F, 0.0F),
                rotL(0.52F, -0.003F, 0.0F, 0.0F),
                rotL(0.54F, -0.023F, 0.0F, 0.0F),
                rotL(0.56F, -0.122F, 0.0F, 0.0F),
                rotL(0.58F, -0.299F, 0.0F, 0.0F),
                rotL(0.6F, -0.545F, 0.0F, 0.0F),
                rotL(0.62F, -0.855F, 0.0F, 0.0F),
                rotL(0.64F, -1.218F, 0.0F, 0.0F),
                rotL(0.66F, -1.622F, 0.0F, 0.0F),
                rotL(0.68F, -2.054F, 0.0F, 0.0F),
                rotL(0.72F, -2.946F, 0.0F, 0.0F),
                rotL(0.74F, -3.378F, 0.0F, 0.0F),
                rotL(0.76F, -3.782F, 0.0F, 0.0F),
                rotL(0.78F, -4.145F, 0.0F, 0.0F),
                rotL(0.8F, -4.455F, 0.0F, 0.0F),
                rotL(0.82F, -4.701F, 0.0F, 0.0F),
                rotL(0.84F, -4.878F, 0.0F, 0.0F),
                rotL(0.86F, -4.977F, 0.0F, 0.0F),
                rotL(0.88F, -4.997F, 0.0F, 0.0F),
                rotL(0.9F, -4.937F, 0.0F, 0.0F),
                rotL(0.92F, -4.799F, 0.0F, 0.0F),
                rotL(0.94F, -4.586F, 0.0F, 0.0F),
                rotL(0.96F, -4.307F, 0.0F, 0.0F),
                rotL(0.98F, -3.969F, 0.0F, 0.0F),
                rotL(1.0F, -3.585F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.02F, -3.165F, 0.0F, 0.0F),
                rotL(1.04F, -2.724F, 0.0F, 0.0F),
                rotL(1.06F, -2.276F, 0.0F, 0.0F),
                rotL(1.08F, -1.835F, 0.0F, 0.0F),
                rotL(1.1F, -1.415F, 0.0F, 0.0F),
                rotL(1.12F, -1.031F, 0.0F, 0.0F),
                rotL(1.14F, -0.693F, 0.0F, 0.0F),
                rotL(1.16F, -0.414F, 0.0F, 0.0F),
                rotL(1.18F, -0.201F, 0.0F, 0.0F),
                rotL(1.2F, -0.063F, 0.0F, 0.0F),
                rotL(1.22F, -0.003F, 0.0F, 0.0F),
                rotL(1.24F, -0.023F, 0.0F, 0.0F),
                rotL(1.26F, -0.122F, 0.0F, 0.0F),
                rotL(1.28F, -0.299F, 0.0F, 0.0F),
                rotL(1.3F, -0.545F, 0.0F, 0.0F),
                rotL(1.32F, -0.855F, 0.0F, 0.0F),
                rotL(1.34F, -1.218F, 0.0F, 0.0F),
                rotL(1.36F, -1.622F, 0.0F, 0.0F),
                rotL(1.38F, -2.054F, 0.0F, 0.0F),
                rotL(1.4F, -2.5F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(70);
            ch_10_p0(kfs);
            ch_10_p1(kfs);
            b.addAnimation("jaw_dl_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_11_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -2.5F, 0.0F, 0.0F),
                rotL(0.02F, -2.946F, 0.0F, 0.0F),
                rotL(0.04F, -3.378F, 0.0F, 0.0F),
                rotL(0.06F, -3.782F, 0.0F, 0.0F),
                rotL(0.08F, -4.145F, 0.0F, 0.0F),
                rotL(0.1F, -4.455F, 0.0F, 0.0F),
                rotL(0.12F, -4.701F, 0.0F, 0.0F),
                rotL(0.14F, -4.878F, 0.0F, 0.0F),
                rotL(0.16F, -4.977F, 0.0F, 0.0F),
                rotL(0.18F, -4.997F, 0.0F, 0.0F),
                rotL(0.2F, -4.937F, 0.0F, 0.0F),
                rotL(0.22F, -4.799F, 0.0F, 0.0F),
                rotL(0.24F, -4.586F, 0.0F, 0.0F),
                rotL(0.26F, -4.307F, 0.0F, 0.0F),
                rotL(0.28F, -3.969F, 0.0F, 0.0F),
                rotL(0.3F, -3.585F, 0.0F, 0.0F),
                rotL(0.32F, -3.165F, 0.0F, 0.0F),
                rotL(0.34F, -2.724F, 0.0F, 0.0F),
                rotL(0.36F, -2.276F, 0.0F, 0.0F),
                rotL(0.38F, -1.835F, 0.0F, 0.0F),
                rotL(0.4F, -1.415F, 0.0F, 0.0F),
                rotL(0.42F, -1.031F, 0.0F, 0.0F),
                rotL(0.44F, -0.693F, 0.0F, 0.0F),
                rotL(0.46F, -0.414F, 0.0F, 0.0F),
                rotL(0.48F, -0.201F, 0.0F, 0.0F),
                rotL(0.5F, -0.063F, 0.0F, 0.0F),
                rotL(0.52F, -0.003F, 0.0F, 0.0F),
                rotL(0.54F, -0.023F, 0.0F, 0.0F),
                rotL(0.56F, -0.122F, 0.0F, 0.0F),
                rotL(0.58F, -0.299F, 0.0F, 0.0F),
                rotL(0.6F, -0.545F, 0.0F, 0.0F),
                rotL(0.62F, -0.855F, 0.0F, 0.0F),
                rotL(0.64F, -1.218F, 0.0F, 0.0F),
                rotL(0.66F, -1.622F, 0.0F, 0.0F),
                rotL(0.68F, -2.054F, 0.0F, 0.0F),
                rotL(0.72F, -2.946F, 0.0F, 0.0F),
                rotL(0.74F, -3.378F, 0.0F, 0.0F),
                rotL(0.76F, -3.782F, 0.0F, 0.0F),
                rotL(0.78F, -4.145F, 0.0F, 0.0F),
                rotL(0.8F, -4.455F, 0.0F, 0.0F),
                rotL(0.82F, -4.701F, 0.0F, 0.0F),
                rotL(0.84F, -4.878F, 0.0F, 0.0F),
                rotL(0.86F, -4.977F, 0.0F, 0.0F),
                rotL(0.88F, -4.997F, 0.0F, 0.0F),
                rotL(0.9F, -4.937F, 0.0F, 0.0F),
                rotL(0.92F, -4.799F, 0.0F, 0.0F),
                rotL(0.94F, -4.586F, 0.0F, 0.0F),
                rotL(0.96F, -4.307F, 0.0F, 0.0F),
                rotL(0.98F, -3.969F, 0.0F, 0.0F),
                rotL(1.0F, -3.585F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.02F, -3.165F, 0.0F, 0.0F),
                rotL(1.04F, -2.724F, 0.0F, 0.0F),
                rotL(1.06F, -2.276F, 0.0F, 0.0F),
                rotL(1.08F, -1.835F, 0.0F, 0.0F),
                rotL(1.1F, -1.415F, 0.0F, 0.0F),
                rotL(1.12F, -1.031F, 0.0F, 0.0F),
                rotL(1.14F, -0.693F, 0.0F, 0.0F),
                rotL(1.16F, -0.414F, 0.0F, 0.0F),
                rotL(1.18F, -0.201F, 0.0F, 0.0F),
                rotL(1.2F, -0.063F, 0.0F, 0.0F),
                rotL(1.22F, -0.003F, 0.0F, 0.0F),
                rotL(1.24F, -0.023F, 0.0F, 0.0F),
                rotL(1.26F, -0.122F, 0.0F, 0.0F),
                rotL(1.28F, -0.299F, 0.0F, 0.0F),
                rotL(1.3F, -0.545F, 0.0F, 0.0F),
                rotL(1.32F, -0.855F, 0.0F, 0.0F),
                rotL(1.34F, -1.218F, 0.0F, 0.0F),
                rotL(1.36F, -1.622F, 0.0F, 0.0F),
                rotL(1.38F, -2.054F, 0.0F, 0.0F),
                rotL(1.4F, -2.5F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(70);
            ch_11_p0(kfs);
            ch_11_p1(kfs);
            b.addAnimation("jaw_dr_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_12_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 5.0F, 12.497F, 0.0F),
                rotL(0.02F, 5.0F, 12.767F, 0.0F),
                rotL(0.04F, 5.0F, 12.935F, 0.0F),
                rotL(0.06F, 5.0F, 12.999F, 0.0F),
                rotL(0.08F, 5.0F, 12.959F, 0.0F),
                rotL(0.1F, 5.0F, 12.813F, 0.0F),
                rotL(0.12F, 5.0F, 12.565F, 0.0F),
                rotL(0.14F, 5.0F, 12.216F, 0.0F),
                rotL(0.16F, 5.0F, 11.768F, 0.0F),
                rotL(0.18F, 5.0F, 11.225F, 0.0F),
                rotL(0.2F, 5.0F, 10.593F, 0.0F),
                rotL(0.22F, 5.0F, 9.874F, 0.0F),
                rotL(0.24F, 5.0F, 9.077F, 0.0F),
                rotL(0.26F, 5.0F, 8.206F, 0.0F),
                rotL(0.28F, 5.0F, 7.269F, 0.0F),
                rotL(0.3F, 5.0F, 6.274F, 0.0F),
                rotL(0.32F, 5.0F, 5.228F, 0.0F),
                rotL(0.34F, 5.0F, 4.14F, 0.0F),
                rotL(0.36F, 5.0F, 3.018F, 0.0F),
                rotL(0.38F, 5.0F, 1.873F, 0.0F),
                rotL(0.4F, 5.0F, 0.712F, 0.0F),
                rotL(0.44F, 5.0F, -1.617F, 0.0F),
                rotL(0.46F, 5.0F, -2.767F, 0.0F),
                rotL(0.48F, 5.0F, -3.894F, 0.0F),
                rotL(0.5F, 5.0F, -4.99F, 0.0F),
                rotL(0.52F, 5.0F, -6.046F, 0.0F),
                rotL(0.54F, 5.0F, -7.054F, 0.0F),
                rotL(0.56F, 5.0F, -8.004F, 0.0F),
                rotL(0.58F, 5.0F, -8.89F, 0.0F),
                rotL(0.6F, 5.0F, -9.705F, 0.0F),
                rotL(0.62F, 5.0F, -10.441F, 0.0F),
                rotL(0.64F, 5.0F, -11.093F, 0.0F),
                rotL(0.66F, 5.0F, -11.656F, 0.0F),
                rotL(0.68F, 5.0F, -12.125F, 0.0F),
                rotL(0.7F, 5.0F, -12.497F, 0.0F),
                rotL(0.72F, 5.0F, -12.767F, 0.0F),
                rotL(0.74F, 5.0F, -12.935F, 0.0F),
                rotL(0.76F, 5.0F, -12.999F, 0.0F),
                rotL(0.78F, 5.0F, -12.959F, 0.0F),
                rotL(0.8F, 5.0F, -12.813F, 0.0F),
                rotL(0.82F, 5.0F, -12.565F, 0.0F),
                rotL(0.84F, 5.0F, -12.216F, 0.0F),
                rotL(0.86F, 5.0F, -11.768F, 0.0F),
                rotL(0.88F, 5.0F, -11.225F, 0.0F),
                rotL(0.9F, 5.0F, -10.593F, 0.0F),
                rotL(0.92F, 5.0F, -9.874F, 0.0F),
                rotL(0.94F, 5.0F, -9.077F, 0.0F),
                rotL(0.96F, 5.0F, -8.206F, 0.0F),
                rotL(0.98F, 5.0F, -7.269F, 0.0F),
                rotL(1.0F, 5.0F, -6.274F, 0.0F)
            ));
        }
        private static void ch_12_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.02F, 5.0F, -5.228F, 0.0F),
                rotL(1.04F, 5.0F, -4.14F, 0.0F),
                rotL(1.06F, 5.0F, -3.018F, 0.0F),
                rotL(1.08F, 5.0F, -1.873F, 0.0F),
                rotL(1.14F, 5.0F, 1.617F, 0.0F),
                rotL(1.16F, 5.0F, 2.767F, 0.0F),
                rotL(1.18F, 5.0F, 3.894F, 0.0F),
                rotL(1.2F, 5.0F, 4.99F, 0.0F),
                rotL(1.22F, 5.0F, 6.046F, 0.0F),
                rotL(1.24F, 5.0F, 7.054F, 0.0F),
                rotL(1.26F, 5.0F, 8.004F, 0.0F),
                rotL(1.28F, 5.0F, 8.89F, 0.0F),
                rotL(1.3F, 5.0F, 9.705F, 0.0F),
                rotL(1.32F, 5.0F, 10.441F, 0.0F),
                rotL(1.34F, 5.0F, 11.093F, 0.0F),
                rotL(1.36F, 5.0F, 11.656F, 0.0F),
                rotL(1.38F, 5.0F, 12.125F, 0.0F),
                rotL(1.4F, 5.0F, 12.497F, 0.0F)
            ));
        }
        private static void ch_12(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(68);
            ch_12_p0(kfs);
            ch_12_p1(kfs);
            b.addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_13_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 2.0F, 10.132F, 0.0F),
                rotL(0.02F, 2.0F, 11.083F, 0.0F),
                rotL(0.04F, 2.0F, 11.944F, 0.0F),
                rotL(0.06F, 2.0F, 12.709F, 0.0F),
                rotL(0.08F, 2.0F, 13.372F, 0.0F),
                rotL(0.1F, 2.0F, 13.928F, 0.0F),
                rotL(0.12F, 2.0F, 14.371F, 0.0F),
                rotL(0.14F, 2.0F, 14.698F, 0.0F),
                rotL(0.16F, 2.0F, 14.907F, 0.0F),
                rotL(0.18F, 2.0F, 14.997F, 0.0F),
                rotL(0.2F, 2.0F, 14.965F, 0.0F),
                rotL(0.22F, 2.0F, 14.813F, 0.0F),
                rotL(0.24F, 2.0F, 14.541F, 0.0F),
                rotL(0.26F, 2.0F, 14.153F, 0.0F),
                rotL(0.28F, 2.0F, 13.65F, 0.0F),
                rotL(0.3F, 2.0F, 13.038F, 0.0F),
                rotL(0.32F, 2.0F, 12.321F, 0.0F),
                rotL(0.34F, 2.0F, 11.504F, 0.0F),
                rotL(0.36F, 2.0F, 10.595F, 0.0F),
                rotL(0.38F, 2.0F, 9.601F, 0.0F),
                rotL(0.4F, 2.0F, 8.529F, 0.0F),
                rotL(0.42F, 2.0F, 7.389F, 0.0F),
                rotL(0.44F, 2.0F, 6.189F, 0.0F),
                rotL(0.46F, 2.0F, 4.939F, 0.0F),
                rotL(0.48F, 2.0F, 3.649F, 0.0F),
                rotL(0.5F, 2.0F, 2.331F, 0.0F),
                rotL(0.52F, 2.0F, 0.993F, 0.0F),
                rotL(0.56F, 2.0F, -1.695F, 0.0F),
                rotL(0.58F, 2.0F, -3.025F, 0.0F),
                rotL(0.6F, 2.0F, -4.329F, 0.0F),
                rotL(0.62F, 2.0F, -5.599F, 0.0F),
                rotL(0.64F, 2.0F, -6.824F, 0.0F),
                rotL(0.66F, 2.0F, -7.994F, 0.0F),
                rotL(0.68F, 2.0F, -9.1F, 0.0F),
                rotL(0.7F, 2.0F, -10.132F, 0.0F),
                rotL(0.72F, 2.0F, -11.083F, 0.0F),
                rotL(0.74F, 2.0F, -11.944F, 0.0F),
                rotL(0.76F, 2.0F, -12.709F, 0.0F),
                rotL(0.78F, 2.0F, -13.372F, 0.0F),
                rotL(0.8F, 2.0F, -13.928F, 0.0F),
                rotL(0.82F, 2.0F, -14.371F, 0.0F),
                rotL(0.84F, 2.0F, -14.698F, 0.0F),
                rotL(0.86F, 2.0F, -14.907F, 0.0F),
                rotL(0.88F, 2.0F, -14.997F, 0.0F),
                rotL(0.9F, 2.0F, -14.965F, 0.0F),
                rotL(0.92F, 2.0F, -14.813F, 0.0F),
                rotL(0.94F, 2.0F, -14.541F, 0.0F),
                rotL(0.96F, 2.0F, -14.153F, 0.0F),
                rotL(0.98F, 2.0F, -13.65F, 0.0F),
                rotL(1.0F, 2.0F, -13.038F, 0.0F)
            ));
        }
        private static void ch_13_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.02F, 2.0F, -12.321F, 0.0F),
                rotL(1.04F, 2.0F, -11.504F, 0.0F),
                rotL(1.06F, 2.0F, -10.595F, 0.0F),
                rotL(1.08F, 2.0F, -9.601F, 0.0F),
                rotL(1.1F, 2.0F, -8.529F, 0.0F),
                rotL(1.12F, 2.0F, -7.389F, 0.0F),
                rotL(1.14F, 2.0F, -6.189F, 0.0F),
                rotL(1.16F, 2.0F, -4.939F, 0.0F),
                rotL(1.18F, 2.0F, -3.649F, 0.0F),
                rotL(1.2F, 2.0F, -2.331F, 0.0F),
                rotL(1.22F, 2.0F, -0.993F, 0.0F),
                rotL(1.26F, 2.0F, 1.695F, 0.0F),
                rotL(1.28F, 2.0F, 3.025F, 0.0F),
                rotL(1.3F, 2.0F, 4.329F, 0.0F),
                rotL(1.32F, 2.0F, 5.599F, 0.0F),
                rotL(1.34F, 2.0F, 6.824F, 0.0F),
                rotL(1.36F, 2.0F, 7.994F, 0.0F),
                rotL(1.38F, 2.0F, 9.1F, 0.0F),
                rotL(1.4F, 2.0F, 10.132F, 0.0F)
            ));
        }
        private static void ch_13(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(69);
            ch_13_p0(kfs);
            ch_13_p1(kfs);
            b.addAnimation("tail_2_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_14_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 1.0F, 3.237F, 0.0F),
                rotL(0.02F, 1.0F, 4.72F, 0.0F),
                rotL(0.04F, 1.0F, 6.165F, 0.0F),
                rotL(0.06F, 1.0F, 7.56F, 0.0F),
                rotL(0.08F, 1.0F, 8.895F, 0.0F),
                rotL(0.1F, 1.0F, 10.158F, 0.0F),
                rotL(0.12F, 1.0F, 11.339F, 0.0F),
                rotL(0.14F, 1.0F, 12.428F, 0.0F),
                rotL(0.16F, 1.0F, 13.418F, 0.0F),
                rotL(0.18F, 1.0F, 14.3F, 0.0F),
                rotL(0.2F, 1.0F, 15.066F, 0.0F),
                rotL(0.22F, 1.0F, 15.711F, 0.0F),
                rotL(0.24F, 1.0F, 16.23F, 0.0F),
                rotL(0.26F, 1.0F, 16.618F, 0.0F),
                rotL(0.28F, 1.0F, 16.872F, 0.0F),
                rotL(0.3F, 1.0F, 16.991F, 0.0F),
                rotL(0.32F, 1.0F, 16.972F, 0.0F),
                rotL(0.34F, 1.0F, 16.817F, 0.0F),
                rotL(0.36F, 1.0F, 16.527F, 0.0F),
                rotL(0.38F, 1.0F, 16.103F, 0.0F),
                rotL(0.4F, 1.0F, 15.55F, 0.0F),
                rotL(0.42F, 1.0F, 14.872F, 0.0F),
                rotL(0.44F, 1.0F, 14.074F, 0.0F),
                rotL(0.46F, 1.0F, 13.162F, 0.0F),
                rotL(0.48F, 1.0F, 12.145F, 0.0F),
                rotL(0.5F, 1.0F, 11.03F, 0.0F),
                rotL(0.52F, 1.0F, 9.826F, 0.0F),
                rotL(0.54F, 1.0F, 8.542F, 0.0F),
                rotL(0.56F, 1.0F, 7.191F, 0.0F),
                rotL(0.58F, 1.0F, 5.781F, 0.0F),
                rotL(0.6F, 1.0F, 4.324F, 0.0F),
                rotL(0.62F, 1.0F, 2.833F, 0.0F),
                rotL(0.64F, 1.0F, 1.319F, 0.0F),
                rotL(0.68F, 1.0F, -1.728F, 0.0F),
                rotL(0.7F, 1.0F, -3.237F, 0.0F),
                rotL(0.72F, 1.0F, -4.72F, 0.0F),
                rotL(0.74F, 1.0F, -6.165F, 0.0F),
                rotL(0.76F, 1.0F, -7.56F, 0.0F),
                rotL(0.78F, 1.0F, -8.895F, 0.0F),
                rotL(0.8F, 1.0F, -10.158F, 0.0F),
                rotL(0.82F, 1.0F, -11.339F, 0.0F),
                rotL(0.84F, 1.0F, -12.428F, 0.0F),
                rotL(0.86F, 1.0F, -13.418F, 0.0F),
                rotL(0.88F, 1.0F, -14.3F, 0.0F),
                rotL(0.9F, 1.0F, -15.066F, 0.0F),
                rotL(0.92F, 1.0F, -15.711F, 0.0F),
                rotL(0.94F, 1.0F, -16.23F, 0.0F),
                rotL(0.96F, 1.0F, -16.618F, 0.0F),
                rotL(0.98F, 1.0F, -16.872F, 0.0F),
                rotL(1.0F, 1.0F, -16.991F, 0.0F)
            ));
        }
        private static void ch_14_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.02F, 1.0F, -16.972F, 0.0F),
                rotL(1.04F, 1.0F, -16.817F, 0.0F),
                rotL(1.06F, 1.0F, -16.527F, 0.0F),
                rotL(1.08F, 1.0F, -16.103F, 0.0F),
                rotL(1.1F, 1.0F, -15.55F, 0.0F),
                rotL(1.12F, 1.0F, -14.872F, 0.0F),
                rotL(1.14F, 1.0F, -14.074F, 0.0F),
                rotL(1.16F, 1.0F, -13.162F, 0.0F),
                rotL(1.18F, 1.0F, -12.145F, 0.0F),
                rotL(1.2F, 1.0F, -11.03F, 0.0F),
                rotL(1.22F, 1.0F, -9.826F, 0.0F),
                rotL(1.24F, 1.0F, -8.542F, 0.0F),
                rotL(1.26F, 1.0F, -7.191F, 0.0F),
                rotL(1.28F, 1.0F, -5.781F, 0.0F),
                rotL(1.3F, 1.0F, -4.324F, 0.0F),
                rotL(1.32F, 1.0F, -2.833F, 0.0F),
                rotL(1.34F, 1.0F, -1.319F, 0.0F),
                rotL(1.38F, 1.0F, 1.728F, 0.0F),
                rotL(1.4F, 1.0F, 3.237F, 0.0F)
            ));
        }
        private static void ch_14(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(69);
            ch_14_p0(kfs);
            ch_14_p1(kfs);
            b.addAnimation("tail_3_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_15_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, -6.665F, 0.0F),
                rotL(0.02F, 0.0F, -5.043F, 0.0F),
                rotL(0.04F, 0.0F, -3.381F, 0.0F),
                rotL(0.06F, 0.0F, -1.691F, 0.0F),
                rotL(0.1F, 0.0F, 1.715F, 0.0F),
                rotL(0.12F, 0.0F, 3.404F, 0.0F),
                rotL(0.14F, 0.0F, 5.066F, 0.0F),
                rotL(0.16F, 0.0F, 6.687F, 0.0F),
                rotL(0.18F, 0.0F, 8.255F, 0.0F),
                rotL(0.2F, 0.0F, 9.755F, 0.0F),
                rotL(0.22F, 0.0F, 11.178F, 0.0F),
                rotL(0.24F, 0.0F, 12.51F, 0.0F),
                rotL(0.26F, 0.0F, 13.741F, 0.0F),
                rotL(0.28F, 0.0F, 14.862F, 0.0F),
                rotL(0.3F, 0.0F, 15.864F, 0.0F),
                rotL(0.32F, 0.0F, 16.737F, 0.0F),
                rotL(0.34F, 0.0F, 17.476F, 0.0F),
                rotL(0.36F, 0.0F, 18.074F, 0.0F),
                rotL(0.38F, 0.0F, 18.526F, 0.0F),
                rotL(0.4F, 0.0F, 18.83F, 0.0F),
                rotL(0.42F, 0.0F, 18.981F, 0.0F),
                rotL(0.44F, 0.0F, 18.98F, 0.0F),
                rotL(0.46F, 0.0F, 18.826F, 0.0F),
                rotL(0.48F, 0.0F, 18.521F, 0.0F),
                rotL(0.5F, 0.0F, 18.066F, 0.0F),
                rotL(0.52F, 0.0F, 17.466F, 0.0F),
                rotL(0.54F, 0.0F, 16.726F, 0.0F),
                rotL(0.56F, 0.0F, 15.85F, 0.0F),
                rotL(0.58F, 0.0F, 14.847F, 0.0F),
                rotL(0.6F, 0.0F, 13.725F, 0.0F),
                rotL(0.62F, 0.0F, 12.492F, 0.0F),
                rotL(0.64F, 0.0F, 11.158F, 0.0F),
                rotL(0.66F, 0.0F, 9.735F, 0.0F),
                rotL(0.68F, 0.0F, 8.233F, 0.0F),
                rotL(0.7F, 0.0F, 6.665F, 0.0F),
                rotL(0.72F, 0.0F, 5.043F, 0.0F),
                rotL(0.74F, 0.0F, 3.381F, 0.0F),
                rotL(0.76F, 0.0F, 1.691F, 0.0F),
                rotL(0.8F, 0.0F, -1.715F, 0.0F),
                rotL(0.82F, 0.0F, -3.404F, 0.0F),
                rotL(0.84F, 0.0F, -5.066F, 0.0F),
                rotL(0.86F, 0.0F, -6.687F, 0.0F),
                rotL(0.88F, 0.0F, -8.255F, 0.0F),
                rotL(0.9F, 0.0F, -9.755F, 0.0F),
                rotL(0.92F, 0.0F, -11.178F, 0.0F),
                rotL(0.94F, 0.0F, -12.51F, 0.0F),
                rotL(0.96F, 0.0F, -13.741F, 0.0F),
                rotL(0.98F, 0.0F, -14.862F, 0.0F),
                rotL(1.0F, 0.0F, -15.864F, 0.0F),
                rotL(1.02F, 0.0F, -16.737F, 0.0F)
            ));
        }
        private static void ch_15_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.04F, 0.0F, -17.476F, 0.0F),
                rotL(1.06F, 0.0F, -18.074F, 0.0F),
                rotL(1.08F, 0.0F, -18.526F, 0.0F),
                rotL(1.1F, 0.0F, -18.83F, 0.0F),
                rotL(1.12F, 0.0F, -18.981F, 0.0F),
                rotL(1.14F, 0.0F, -18.98F, 0.0F),
                rotL(1.16F, 0.0F, -18.826F, 0.0F),
                rotL(1.18F, 0.0F, -18.521F, 0.0F),
                rotL(1.2F, 0.0F, -18.066F, 0.0F),
                rotL(1.22F, 0.0F, -17.466F, 0.0F),
                rotL(1.24F, 0.0F, -16.726F, 0.0F),
                rotL(1.26F, 0.0F, -15.85F, 0.0F),
                rotL(1.28F, 0.0F, -14.847F, 0.0F),
                rotL(1.3F, 0.0F, -13.725F, 0.0F),
                rotL(1.32F, 0.0F, -12.492F, 0.0F),
                rotL(1.34F, 0.0F, -11.158F, 0.0F),
                rotL(1.36F, 0.0F, -9.735F, 0.0F),
                rotL(1.38F, 0.0F, -8.233F, 0.0F),
                rotL(1.4F, 0.0F, -6.665F, 0.0F)
            ));
        }
        private static void ch_15(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(69);
            ch_15_p0(kfs);
            ch_15_p1(kfs);
            b.addAnimation("tail_4_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_16_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, -16.559F, 0.0F),
                rotL(0.02F, 0.0F, -15.335F, 0.0F),
                rotL(0.04F, 0.0F, -13.987F, 0.0F),
                rotL(0.06F, 0.0F, -12.526F, 0.0F),
                rotL(0.08F, 0.0F, -10.965F, 0.0F),
                rotL(0.1F, 0.0F, -9.316F, 0.0F),
                rotL(0.12F, 0.0F, -7.591F, 0.0F),
                rotL(0.14F, 0.0F, -5.805F, 0.0F),
                rotL(0.16F, 0.0F, -3.973F, 0.0F),
                rotL(0.18F, 0.0F, -2.108F, 0.0F),
                rotL(0.22F, 0.0F, 1.656F, 0.0F),
                rotL(0.24F, 0.0F, 3.526F, 0.0F),
                rotL(0.26F, 0.0F, 5.368F, 0.0F),
                rotL(0.28F, 0.0F, 7.166F, 0.0F),
                rotL(0.3F, 0.0F, 8.907F, 0.0F),
                rotL(0.32F, 0.0F, 10.575F, 0.0F),
                rotL(0.34F, 0.0F, 12.159F, 0.0F),
                rotL(0.36F, 0.0F, 13.645F, 0.0F),
                rotL(0.38F, 0.0F, 15.021F, 0.0F),
                rotL(0.4F, 0.0F, 16.276F, 0.0F),
                rotL(0.42F, 0.0F, 17.4F, 0.0F),
                rotL(0.44F, 0.0F, 18.384F, 0.0F),
                rotL(0.46F, 0.0F, 19.22F, 0.0F),
                rotL(0.48F, 0.0F, 19.901F, 0.0F),
                rotL(0.5F, 0.0F, 20.422F, 0.0F),
                rotL(0.52F, 0.0F, 20.778F, 0.0F),
                rotL(0.54F, 0.0F, 20.967F, 0.0F),
                rotL(0.56F, 0.0F, 20.988F, 0.0F),
                rotL(0.58F, 0.0F, 20.839F, 0.0F),
                rotL(0.6F, 0.0F, 20.523F, 0.0F),
                rotL(0.62F, 0.0F, 20.041F, 0.0F),
                rotL(0.64F, 0.0F, 19.398F, 0.0F),
                rotL(0.66F, 0.0F, 18.599F, 0.0F),
                rotL(0.68F, 0.0F, 17.65F, 0.0F),
                rotL(0.7F, 0.0F, 16.559F, 0.0F),
                rotL(0.72F, 0.0F, 15.335F, 0.0F),
                rotL(0.74F, 0.0F, 13.987F, 0.0F),
                rotL(0.76F, 0.0F, 12.526F, 0.0F),
                rotL(0.78F, 0.0F, 10.965F, 0.0F),
                rotL(0.8F, 0.0F, 9.316F, 0.0F),
                rotL(0.82F, 0.0F, 7.591F, 0.0F),
                rotL(0.84F, 0.0F, 5.805F, 0.0F),
                rotL(0.86F, 0.0F, 3.973F, 0.0F),
                rotL(0.88F, 0.0F, 2.108F, 0.0F),
                rotL(0.92F, 0.0F, -1.656F, 0.0F),
                rotL(0.94F, 0.0F, -3.526F, 0.0F),
                rotL(0.96F, 0.0F, -5.368F, 0.0F),
                rotL(0.98F, 0.0F, -7.166F, 0.0F),
                rotL(1.0F, 0.0F, -8.907F, 0.0F),
                rotL(1.02F, 0.0F, -10.575F, 0.0F)
            ));
        }
        private static void ch_16_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.04F, 0.0F, -12.159F, 0.0F),
                rotL(1.06F, 0.0F, -13.645F, 0.0F),
                rotL(1.08F, 0.0F, -15.021F, 0.0F),
                rotL(1.1F, 0.0F, -16.276F, 0.0F),
                rotL(1.12F, 0.0F, -17.4F, 0.0F),
                rotL(1.14F, 0.0F, -18.384F, 0.0F),
                rotL(1.16F, 0.0F, -19.22F, 0.0F),
                rotL(1.18F, 0.0F, -19.901F, 0.0F),
                rotL(1.2F, 0.0F, -20.422F, 0.0F),
                rotL(1.22F, 0.0F, -20.778F, 0.0F),
                rotL(1.24F, 0.0F, -20.967F, 0.0F),
                rotL(1.26F, 0.0F, -20.988F, 0.0F),
                rotL(1.28F, 0.0F, -20.839F, 0.0F),
                rotL(1.3F, 0.0F, -20.523F, 0.0F),
                rotL(1.32F, 0.0F, -20.041F, 0.0F),
                rotL(1.34F, 0.0F, -19.398F, 0.0F),
                rotL(1.36F, 0.0F, -18.599F, 0.0F),
                rotL(1.38F, 0.0F, -17.65F, 0.0F),
                rotL(1.4F, 0.0F, -16.559F, 0.0F)
            ));
        }
        private static void ch_16(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(69);
            ch_16_p0(kfs);
            ch_16_p1(kfs);
            b.addAnimation("tail_5_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_17_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 20.0F, 0.0F, 0.0F),
                rotL(0.02F, 19.919F, 0.0F, 0.0F),
                rotL(0.04F, 19.679F, 0.0F, 0.0F),
                rotL(0.06F, 19.279F, 0.0F, 0.0F),
                rotL(0.08F, 18.725F, 0.0F, 0.0F),
                rotL(0.1F, 18.019F, 0.0F, 0.0F),
                rotL(0.12F, 17.169F, 0.0F, 0.0F),
                rotL(0.14F, 16.18F, 0.0F, 0.0F),
                rotL(0.16F, 15.061F, 0.0F, 0.0F),
                rotL(0.18F, 13.821F, 0.0F, 0.0F),
                rotL(0.2F, 12.47F, 0.0F, 0.0F),
                rotL(0.22F, 11.018F, 0.0F, 0.0F),
                rotL(0.24F, 9.477F, 0.0F, 0.0F),
                rotL(0.26F, 7.861F, 0.0F, 0.0F),
                rotL(0.28F, 6.18F, 0.0F, 0.0F),
                rotL(0.3F, 4.45F, 0.0F, 0.0F),
                rotL(0.32F, 2.685F, 0.0F, 0.0F),
                rotL(0.34F, 0.897F, 0.0F, 0.0F),
                rotL(0.36F, -0.897F, 0.0F, 0.0F),
                rotL(0.38F, -2.685F, 0.0F, 0.0F),
                rotL(0.4F, -4.45F, 0.0F, 0.0F),
                rotL(0.42F, -6.18F, 0.0F, 0.0F),
                rotL(0.44F, -7.861F, 0.0F, 0.0F),
                rotL(0.46F, -9.477F, 0.0F, 0.0F),
                rotL(0.48F, -11.018F, 0.0F, 0.0F),
                rotL(0.5F, -12.47F, 0.0F, 0.0F),
                rotL(0.52F, -13.821F, 0.0F, 0.0F),
                rotL(0.54F, -15.061F, 0.0F, 0.0F),
                rotL(0.56F, -16.18F, 0.0F, 0.0F),
                rotL(0.58F, -17.169F, 0.0F, 0.0F),
                rotL(0.6F, -18.019F, 0.0F, 0.0F),
                rotL(0.62F, -18.725F, 0.0F, 0.0F),
                rotL(0.64F, -19.279F, 0.0F, 0.0F),
                rotL(0.66F, -19.679F, 0.0F, 0.0F),
                rotL(0.68F, -19.919F, 0.0F, 0.0F),
                rotL(0.7F, -20.0F, 0.0F, 0.0F),
                rotL(0.72F, -19.919F, 0.0F, 0.0F),
                rotL(0.74F, -19.679F, 0.0F, 0.0F),
                rotL(0.76F, -19.279F, 0.0F, 0.0F),
                rotL(0.78F, -18.725F, 0.0F, 0.0F),
                rotL(0.8F, -18.019F, 0.0F, 0.0F),
                rotL(0.82F, -17.169F, 0.0F, 0.0F),
                rotL(0.84F, -16.18F, 0.0F, 0.0F),
                rotL(0.86F, -15.061F, 0.0F, 0.0F),
                rotL(0.88F, -13.821F, 0.0F, 0.0F),
                rotL(0.9F, -12.47F, 0.0F, 0.0F),
                rotL(0.92F, -11.018F, 0.0F, 0.0F),
                rotL(0.94F, -9.477F, 0.0F, 0.0F),
                rotL(0.96F, -7.861F, 0.0F, 0.0F),
                rotL(0.98F, -6.18F, 0.0F, 0.0F)
            ));
        }
        private static void ch_17_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -4.45F, 0.0F, 0.0F),
                rotL(1.02F, -2.685F, 0.0F, 0.0F),
                rotL(1.04F, -0.897F, 0.0F, 0.0F),
                rotL(1.06F, 0.897F, 0.0F, 0.0F),
                rotL(1.08F, 2.685F, 0.0F, 0.0F),
                rotL(1.1F, 4.45F, 0.0F, 0.0F),
                rotL(1.12F, 6.18F, 0.0F, 0.0F),
                rotL(1.14F, 7.861F, 0.0F, 0.0F),
                rotL(1.16F, 9.477F, 0.0F, 0.0F),
                rotL(1.18F, 11.018F, 0.0F, 0.0F),
                rotL(1.2F, 12.47F, 0.0F, 0.0F),
                rotL(1.22F, 13.821F, 0.0F, 0.0F),
                rotL(1.24F, 15.061F, 0.0F, 0.0F),
                rotL(1.26F, 16.18F, 0.0F, 0.0F),
                rotL(1.28F, 17.169F, 0.0F, 0.0F),
                rotL(1.3F, 18.019F, 0.0F, 0.0F),
                rotL(1.32F, 18.725F, 0.0F, 0.0F),
                rotL(1.34F, 19.279F, 0.0F, 0.0F),
                rotL(1.36F, 19.679F, 0.0F, 0.0F),
                rotL(1.38F, 19.919F, 0.0F, 0.0F),
                rotL(1.4F, 20.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_17(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(71);
            ch_17_p0(kfs);
            ch_17_p1(kfs);
            b.addAnimation("leg_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_18(AnimationDefinition.Builder b) {
            b.addAnimation("shin_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -1.793F, 0.0F, 0.0F),
                rotL(0.04F, -3.571F, 0.0F, 0.0F),
                rotL(0.06F, -5.321F, 0.0F, 0.0F),
                rotL(0.08F, -7.027F, 0.0F, 0.0F),
                rotL(0.1F, -8.678F, 0.0F, 0.0F),
                rotL(0.12F, -10.258F, 0.0F, 0.0F),
                rotL(0.14F, -11.756F, 0.0F, 0.0F),
                rotL(0.16F, -13.159F, 0.0F, 0.0F),
                rotL(0.18F, -14.456F, 0.0F, 0.0F),
                rotL(0.2F, -15.637F, 0.0F, 0.0F),
                rotL(0.22F, -16.691F, 0.0F, 0.0F),
                rotL(0.24F, -17.612F, 0.0F, 0.0F),
                rotL(0.26F, -18.391F, 0.0F, 0.0F),
                rotL(0.28F, -19.021F, 0.0F, 0.0F),
                rotL(0.3F, -19.499F, 0.0F, 0.0F),
                rotL(0.32F, -19.819F, 0.0F, 0.0F),
                rotL(0.34F, -19.98F, 0.0F, 0.0F),
                rotL(0.36F, -19.98F, 0.0F, 0.0F),
                rotL(0.38F, -19.819F, 0.0F, 0.0F),
                rotL(0.4F, -19.499F, 0.0F, 0.0F),
                rotL(0.42F, -19.021F, 0.0F, 0.0F),
                rotL(0.44F, -18.391F, 0.0F, 0.0F),
                rotL(0.46F, -17.612F, 0.0F, 0.0F),
                rotL(0.48F, -16.691F, 0.0F, 0.0F),
                rotL(0.5F, -15.637F, 0.0F, 0.0F),
                rotL(0.52F, -14.456F, 0.0F, 0.0F),
                rotL(0.54F, -13.159F, 0.0F, 0.0F),
                rotL(0.56F, -11.756F, 0.0F, 0.0F),
                rotL(0.58F, -10.258F, 0.0F, 0.0F),
                rotL(0.6F, -8.678F, 0.0F, 0.0F),
                rotL(0.62F, -7.027F, 0.0F, 0.0F),
                rotL(0.64F, -5.321F, 0.0F, 0.0F),
                rotL(0.66F, -3.571F, 0.0F, 0.0F),
                rotL(0.68F, -1.793F, 0.0F, 0.0F),
                rotL(0.7F, 0.0F, 0.0F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_19_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -20.0F, 0.0F, 0.0F),
                rotL(0.02F, -18.127F, 0.0F, 0.0F),
                rotL(0.04F, -16.107F, 0.0F, 0.0F),
                rotL(0.06F, -13.959F, 0.0F, 0.0F),
                rotL(0.08F, -11.697F, 0.0F, 0.0F),
                rotL(0.1F, -9.342F, 0.0F, 0.0F),
                rotL(0.12F, -6.911F, 0.0F, 0.0F),
                rotL(0.14F, -4.425F, 0.0F, 0.0F),
                rotL(0.16F, -1.903F, 0.0F, 0.0F),
                rotL(0.18F, 0.635F, 0.0F, 0.0F),
                rotL(0.2F, 3.167F, 0.0F, 0.0F),
                rotL(0.22F, 5.674F, 0.0F, 0.0F),
                rotL(0.24F, 8.135F, 0.0F, 0.0F),
                rotL(0.26F, 10.53F, 0.0F, 0.0F),
                rotL(0.28F, 12.841F, 0.0F, 0.0F),
                rotL(0.3F, 15.048F, 0.0F, 0.0F),
                rotL(0.32F, 17.134F, 0.0F, 0.0F),
                rotL(0.34F, 19.083F, 0.0F, 0.0F),
                rotL(0.36F, 20.877F, 0.0F, 0.0F),
                rotL(0.38F, 22.504F, 0.0F, 0.0F),
                rotL(0.4F, 23.949F, 0.0F, 0.0F),
                rotL(0.42F, 25.201F, 0.0F, 0.0F),
                rotL(0.44F, 26.251F, 0.0F, 0.0F),
                rotL(0.46F, 27.089F, 0.0F, 0.0F),
                rotL(0.48F, 27.709F, 0.0F, 0.0F),
                rotL(0.5F, 28.106F, 0.0F, 0.0F),
                rotL(0.52F, 28.277F, 0.0F, 0.0F),
                rotL(0.54F, 28.22F, 0.0F, 0.0F),
                rotL(0.56F, 27.936F, 0.0F, 0.0F),
                rotL(0.58F, 27.427F, 0.0F, 0.0F),
                rotL(0.6F, 26.697F, 0.0F, 0.0F),
                rotL(0.62F, 25.752F, 0.0F, 0.0F),
                rotL(0.64F, 24.6F, 0.0F, 0.0F),
                rotL(0.66F, 23.25F, 0.0F, 0.0F),
                rotL(0.68F, 21.712F, 0.0F, 0.0F),
                rotL(0.7F, 20.0F, 0.0F, 0.0F),
                rotL(0.72F, 19.919F, 0.0F, 0.0F),
                rotL(0.74F, 19.679F, 0.0F, 0.0F),
                rotL(0.76F, 19.279F, 0.0F, 0.0F),
                rotL(0.78F, 18.725F, 0.0F, 0.0F),
                rotL(0.8F, 18.019F, 0.0F, 0.0F),
                rotL(0.82F, 17.169F, 0.0F, 0.0F),
                rotL(0.84F, 16.18F, 0.0F, 0.0F),
                rotL(0.86F, 15.061F, 0.0F, 0.0F),
                rotL(0.88F, 13.821F, 0.0F, 0.0F),
                rotL(0.9F, 12.47F, 0.0F, 0.0F),
                rotL(0.92F, 11.018F, 0.0F, 0.0F),
                rotL(0.94F, 9.477F, 0.0F, 0.0F),
                rotL(0.96F, 7.861F, 0.0F, 0.0F),
                rotL(0.98F, 6.18F, 0.0F, 0.0F)
            ));
        }
        private static void ch_19_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 4.45F, 0.0F, 0.0F),
                rotL(1.02F, 2.685F, 0.0F, 0.0F),
                rotL(1.04F, 0.897F, 0.0F, 0.0F),
                rotL(1.06F, -0.897F, 0.0F, 0.0F),
                rotL(1.08F, -2.685F, 0.0F, 0.0F),
                rotL(1.1F, -4.45F, 0.0F, 0.0F),
                rotL(1.12F, -6.18F, 0.0F, 0.0F),
                rotL(1.14F, -7.861F, 0.0F, 0.0F),
                rotL(1.16F, -9.477F, 0.0F, 0.0F),
                rotL(1.18F, -11.018F, 0.0F, 0.0F),
                rotL(1.2F, -12.47F, 0.0F, 0.0F),
                rotL(1.22F, -13.821F, 0.0F, 0.0F),
                rotL(1.24F, -15.061F, 0.0F, 0.0F),
                rotL(1.26F, -16.18F, 0.0F, 0.0F),
                rotL(1.28F, -17.169F, 0.0F, 0.0F),
                rotL(1.3F, -18.019F, 0.0F, 0.0F),
                rotL(1.32F, -18.725F, 0.0F, 0.0F),
                rotL(1.34F, -19.279F, 0.0F, 0.0F),
                rotL(1.36F, -19.679F, 0.0F, 0.0F),
                rotL(1.38F, -19.919F, 0.0F, 0.0F),
                rotL(1.4F, -20.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_19(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(71);
            ch_19_p0(kfs);
            ch_19_p1(kfs);
            b.addAnimation("paw_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_20_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -20.0F, 0.0F, 0.0F),
                rotL(0.02F, -19.919F, 0.0F, 0.0F),
                rotL(0.04F, -19.679F, 0.0F, 0.0F),
                rotL(0.06F, -19.279F, 0.0F, 0.0F),
                rotL(0.08F, -18.725F, 0.0F, 0.0F),
                rotL(0.1F, -18.019F, 0.0F, 0.0F),
                rotL(0.12F, -17.169F, 0.0F, 0.0F),
                rotL(0.14F, -16.18F, 0.0F, 0.0F),
                rotL(0.16F, -15.061F, 0.0F, 0.0F),
                rotL(0.18F, -13.821F, 0.0F, 0.0F),
                rotL(0.2F, -12.47F, 0.0F, 0.0F),
                rotL(0.22F, -11.018F, 0.0F, 0.0F),
                rotL(0.24F, -9.477F, 0.0F, 0.0F),
                rotL(0.26F, -7.861F, 0.0F, 0.0F),
                rotL(0.28F, -6.18F, 0.0F, 0.0F),
                rotL(0.3F, -4.45F, 0.0F, 0.0F),
                rotL(0.32F, -2.685F, 0.0F, 0.0F),
                rotL(0.34F, -0.897F, 0.0F, 0.0F),
                rotL(0.36F, 0.897F, 0.0F, 0.0F),
                rotL(0.38F, 2.685F, 0.0F, 0.0F),
                rotL(0.4F, 4.45F, 0.0F, 0.0F),
                rotL(0.42F, 6.18F, 0.0F, 0.0F),
                rotL(0.44F, 7.861F, 0.0F, 0.0F),
                rotL(0.46F, 9.477F, 0.0F, 0.0F),
                rotL(0.48F, 11.018F, 0.0F, 0.0F),
                rotL(0.5F, 12.47F, 0.0F, 0.0F),
                rotL(0.52F, 13.821F, 0.0F, 0.0F),
                rotL(0.54F, 15.061F, 0.0F, 0.0F),
                rotL(0.56F, 16.18F, 0.0F, 0.0F),
                rotL(0.58F, 17.169F, 0.0F, 0.0F),
                rotL(0.6F, 18.019F, 0.0F, 0.0F),
                rotL(0.62F, 18.725F, 0.0F, 0.0F),
                rotL(0.64F, 19.279F, 0.0F, 0.0F),
                rotL(0.66F, 19.679F, 0.0F, 0.0F),
                rotL(0.68F, 19.919F, 0.0F, 0.0F),
                rotL(0.7F, 20.0F, 0.0F, 0.0F),
                rotL(0.72F, 19.919F, 0.0F, 0.0F),
                rotL(0.74F, 19.679F, 0.0F, 0.0F),
                rotL(0.76F, 19.279F, 0.0F, 0.0F),
                rotL(0.78F, 18.725F, 0.0F, 0.0F),
                rotL(0.8F, 18.019F, 0.0F, 0.0F),
                rotL(0.82F, 17.169F, 0.0F, 0.0F),
                rotL(0.84F, 16.18F, 0.0F, 0.0F),
                rotL(0.86F, 15.061F, 0.0F, 0.0F),
                rotL(0.88F, 13.821F, 0.0F, 0.0F),
                rotL(0.9F, 12.47F, 0.0F, 0.0F),
                rotL(0.92F, 11.018F, 0.0F, 0.0F),
                rotL(0.94F, 9.477F, 0.0F, 0.0F),
                rotL(0.96F, 7.861F, 0.0F, 0.0F),
                rotL(0.98F, 6.18F, 0.0F, 0.0F)
            ));
        }
        private static void ch_20_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 4.45F, 0.0F, 0.0F),
                rotL(1.02F, 2.685F, 0.0F, 0.0F),
                rotL(1.04F, 0.897F, 0.0F, 0.0F),
                rotL(1.06F, -0.897F, 0.0F, 0.0F),
                rotL(1.08F, -2.685F, 0.0F, 0.0F),
                rotL(1.1F, -4.45F, 0.0F, 0.0F),
                rotL(1.12F, -6.18F, 0.0F, 0.0F),
                rotL(1.14F, -7.861F, 0.0F, 0.0F),
                rotL(1.16F, -9.477F, 0.0F, 0.0F),
                rotL(1.18F, -11.018F, 0.0F, 0.0F),
                rotL(1.2F, -12.47F, 0.0F, 0.0F),
                rotL(1.22F, -13.821F, 0.0F, 0.0F),
                rotL(1.24F, -15.061F, 0.0F, 0.0F),
                rotL(1.26F, -16.18F, 0.0F, 0.0F),
                rotL(1.28F, -17.169F, 0.0F, 0.0F),
                rotL(1.3F, -18.019F, 0.0F, 0.0F),
                rotL(1.32F, -18.725F, 0.0F, 0.0F),
                rotL(1.34F, -19.279F, 0.0F, 0.0F),
                rotL(1.36F, -19.679F, 0.0F, 0.0F),
                rotL(1.38F, -19.919F, 0.0F, 0.0F),
                rotL(1.4F, -20.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_20(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(71);
            ch_20_p0(kfs);
            ch_20_p1(kfs);
            b.addAnimation("leg_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_21(AnimationDefinition.Builder b) {
            b.addAnimation("shin_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.7F, 0.0F, 0.0F, 0.0F),
                rotL(0.72F, -1.793F, 0.0F, 0.0F),
                rotL(0.74F, -3.571F, 0.0F, 0.0F),
                rotL(0.76F, -5.321F, 0.0F, 0.0F),
                rotL(0.78F, -7.027F, 0.0F, 0.0F),
                rotL(0.8F, -8.678F, 0.0F, 0.0F),
                rotL(0.82F, -10.258F, 0.0F, 0.0F),
                rotL(0.84F, -11.756F, 0.0F, 0.0F),
                rotL(0.86F, -13.159F, 0.0F, 0.0F),
                rotL(0.88F, -14.456F, 0.0F, 0.0F),
                rotL(0.9F, -15.637F, 0.0F, 0.0F),
                rotL(0.92F, -16.691F, 0.0F, 0.0F),
                rotL(0.94F, -17.612F, 0.0F, 0.0F),
                rotL(0.96F, -18.391F, 0.0F, 0.0F),
                rotL(0.98F, -19.021F, 0.0F, 0.0F),
                rotL(1.0F, -19.499F, 0.0F, 0.0F),
                rotL(1.02F, -19.819F, 0.0F, 0.0F),
                rotL(1.04F, -19.98F, 0.0F, 0.0F),
                rotL(1.06F, -19.98F, 0.0F, 0.0F),
                rotL(1.08F, -19.819F, 0.0F, 0.0F),
                rotL(1.1F, -19.499F, 0.0F, 0.0F),
                rotL(1.12F, -19.021F, 0.0F, 0.0F),
                rotL(1.14F, -18.391F, 0.0F, 0.0F),
                rotL(1.16F, -17.612F, 0.0F, 0.0F),
                rotL(1.18F, -16.691F, 0.0F, 0.0F),
                rotL(1.2F, -15.637F, 0.0F, 0.0F),
                rotL(1.22F, -14.456F, 0.0F, 0.0F),
                rotL(1.24F, -13.159F, 0.0F, 0.0F),
                rotL(1.26F, -11.756F, 0.0F, 0.0F),
                rotL(1.28F, -10.258F, 0.0F, 0.0F),
                rotL(1.3F, -8.678F, 0.0F, 0.0F),
                rotL(1.32F, -7.027F, 0.0F, 0.0F),
                rotL(1.34F, -5.321F, 0.0F, 0.0F),
                rotL(1.36F, -3.571F, 0.0F, 0.0F),
                rotL(1.38F, -1.793F, 0.0F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_22_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 20.0F, 0.0F, 0.0F),
                rotL(0.02F, 19.919F, 0.0F, 0.0F),
                rotL(0.04F, 19.679F, 0.0F, 0.0F),
                rotL(0.06F, 19.279F, 0.0F, 0.0F),
                rotL(0.08F, 18.725F, 0.0F, 0.0F),
                rotL(0.1F, 18.019F, 0.0F, 0.0F),
                rotL(0.12F, 17.169F, 0.0F, 0.0F),
                rotL(0.14F, 16.18F, 0.0F, 0.0F),
                rotL(0.16F, 15.061F, 0.0F, 0.0F),
                rotL(0.18F, 13.821F, 0.0F, 0.0F),
                rotL(0.2F, 12.47F, 0.0F, 0.0F),
                rotL(0.22F, 11.018F, 0.0F, 0.0F),
                rotL(0.24F, 9.477F, 0.0F, 0.0F),
                rotL(0.26F, 7.861F, 0.0F, 0.0F),
                rotL(0.28F, 6.18F, 0.0F, 0.0F),
                rotL(0.3F, 4.45F, 0.0F, 0.0F),
                rotL(0.32F, 2.685F, 0.0F, 0.0F),
                rotL(0.34F, 0.897F, 0.0F, 0.0F),
                rotL(0.36F, -0.897F, 0.0F, 0.0F),
                rotL(0.38F, -2.685F, 0.0F, 0.0F),
                rotL(0.4F, -4.45F, 0.0F, 0.0F),
                rotL(0.42F, -6.18F, 0.0F, 0.0F),
                rotL(0.44F, -7.861F, 0.0F, 0.0F),
                rotL(0.46F, -9.477F, 0.0F, 0.0F),
                rotL(0.48F, -11.018F, 0.0F, 0.0F),
                rotL(0.5F, -12.47F, 0.0F, 0.0F),
                rotL(0.52F, -13.821F, 0.0F, 0.0F),
                rotL(0.54F, -15.061F, 0.0F, 0.0F),
                rotL(0.56F, -16.18F, 0.0F, 0.0F),
                rotL(0.58F, -17.169F, 0.0F, 0.0F),
                rotL(0.6F, -18.019F, 0.0F, 0.0F),
                rotL(0.62F, -18.725F, 0.0F, 0.0F),
                rotL(0.64F, -19.279F, 0.0F, 0.0F),
                rotL(0.66F, -19.679F, 0.0F, 0.0F),
                rotL(0.68F, -19.919F, 0.0F, 0.0F),
                rotL(0.7F, -20.0F, 0.0F, 0.0F),
                rotL(0.72F, -18.127F, 0.0F, 0.0F),
                rotL(0.74F, -16.107F, 0.0F, 0.0F),
                rotL(0.76F, -13.959F, 0.0F, 0.0F),
                rotL(0.78F, -11.697F, 0.0F, 0.0F),
                rotL(0.8F, -9.342F, 0.0F, 0.0F),
                rotL(0.82F, -6.911F, 0.0F, 0.0F),
                rotL(0.84F, -4.425F, 0.0F, 0.0F),
                rotL(0.86F, -1.903F, 0.0F, 0.0F),
                rotL(0.88F, 0.635F, 0.0F, 0.0F),
                rotL(0.9F, 3.167F, 0.0F, 0.0F),
                rotL(0.92F, 5.674F, 0.0F, 0.0F),
                rotL(0.94F, 8.135F, 0.0F, 0.0F),
                rotL(0.96F, 10.53F, 0.0F, 0.0F),
                rotL(0.98F, 12.841F, 0.0F, 0.0F)
            ));
        }
        private static void ch_22_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 15.048F, 0.0F, 0.0F),
                rotL(1.02F, 17.134F, 0.0F, 0.0F),
                rotL(1.04F, 19.083F, 0.0F, 0.0F),
                rotL(1.06F, 20.877F, 0.0F, 0.0F),
                rotL(1.08F, 22.504F, 0.0F, 0.0F),
                rotL(1.1F, 23.949F, 0.0F, 0.0F),
                rotL(1.12F, 25.201F, 0.0F, 0.0F),
                rotL(1.14F, 26.251F, 0.0F, 0.0F),
                rotL(1.16F, 27.089F, 0.0F, 0.0F),
                rotL(1.18F, 27.709F, 0.0F, 0.0F),
                rotL(1.2F, 28.106F, 0.0F, 0.0F),
                rotL(1.22F, 28.277F, 0.0F, 0.0F),
                rotL(1.24F, 28.22F, 0.0F, 0.0F),
                rotL(1.26F, 27.936F, 0.0F, 0.0F),
                rotL(1.28F, 27.427F, 0.0F, 0.0F),
                rotL(1.3F, 26.697F, 0.0F, 0.0F),
                rotL(1.32F, 25.752F, 0.0F, 0.0F),
                rotL(1.34F, 24.6F, 0.0F, 0.0F),
                rotL(1.36F, 23.25F, 0.0F, 0.0F),
                rotL(1.38F, 21.712F, 0.0F, 0.0F),
                rotL(1.4F, 20.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_22(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(71);
            ch_22_p0(kfs);
            ch_22_p1(kfs);
            b.addAnimation("paw_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_23_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -20.0F, 0.0F, 0.0F),
                rotL(0.02F, -19.919F, 0.0F, 0.0F),
                rotL(0.04F, -19.679F, 0.0F, 0.0F),
                rotL(0.06F, -19.279F, 0.0F, 0.0F),
                rotL(0.08F, -18.725F, 0.0F, 0.0F),
                rotL(0.1F, -18.019F, 0.0F, 0.0F),
                rotL(0.12F, -17.169F, 0.0F, 0.0F),
                rotL(0.14F, -16.18F, 0.0F, 0.0F),
                rotL(0.16F, -15.061F, 0.0F, 0.0F),
                rotL(0.18F, -13.821F, 0.0F, 0.0F),
                rotL(0.2F, -12.47F, 0.0F, 0.0F),
                rotL(0.22F, -11.018F, 0.0F, 0.0F),
                rotL(0.24F, -9.477F, 0.0F, 0.0F),
                rotL(0.26F, -7.861F, 0.0F, 0.0F),
                rotL(0.28F, -6.18F, 0.0F, 0.0F),
                rotL(0.3F, -4.45F, 0.0F, 0.0F),
                rotL(0.32F, -2.685F, 0.0F, 0.0F),
                rotL(0.34F, -0.897F, 0.0F, 0.0F),
                rotL(0.36F, 0.897F, 0.0F, 0.0F),
                rotL(0.38F, 2.685F, 0.0F, 0.0F),
                rotL(0.4F, 4.45F, 0.0F, 0.0F),
                rotL(0.42F, 6.18F, 0.0F, 0.0F),
                rotL(0.44F, 7.861F, 0.0F, 0.0F),
                rotL(0.46F, 9.477F, 0.0F, 0.0F),
                rotL(0.48F, 11.018F, 0.0F, 0.0F),
                rotL(0.5F, 12.47F, 0.0F, 0.0F),
                rotL(0.52F, 13.821F, 0.0F, 0.0F),
                rotL(0.54F, 15.061F, 0.0F, 0.0F),
                rotL(0.56F, 16.18F, 0.0F, 0.0F),
                rotL(0.58F, 17.169F, 0.0F, 0.0F),
                rotL(0.6F, 18.019F, 0.0F, 0.0F),
                rotL(0.62F, 18.725F, 0.0F, 0.0F),
                rotL(0.64F, 19.279F, 0.0F, 0.0F),
                rotL(0.66F, 19.679F, 0.0F, 0.0F),
                rotL(0.68F, 19.919F, 0.0F, 0.0F),
                rotL(0.7F, 20.0F, 0.0F, 0.0F),
                rotL(0.72F, 19.919F, 0.0F, 0.0F),
                rotL(0.74F, 19.679F, 0.0F, 0.0F),
                rotL(0.76F, 19.279F, 0.0F, 0.0F),
                rotL(0.78F, 18.725F, 0.0F, 0.0F),
                rotL(0.8F, 18.019F, 0.0F, 0.0F),
                rotL(0.82F, 17.169F, 0.0F, 0.0F),
                rotL(0.84F, 16.18F, 0.0F, 0.0F),
                rotL(0.86F, 15.061F, 0.0F, 0.0F),
                rotL(0.88F, 13.821F, 0.0F, 0.0F),
                rotL(0.9F, 12.47F, 0.0F, 0.0F),
                rotL(0.92F, 11.018F, 0.0F, 0.0F),
                rotL(0.94F, 9.477F, 0.0F, 0.0F),
                rotL(0.96F, 7.861F, 0.0F, 0.0F),
                rotL(0.98F, 6.18F, 0.0F, 0.0F)
            ));
        }
        private static void ch_23_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 4.45F, 0.0F, 0.0F),
                rotL(1.02F, 2.685F, 0.0F, 0.0F),
                rotL(1.04F, 0.897F, 0.0F, 0.0F),
                rotL(1.06F, -0.897F, 0.0F, 0.0F),
                rotL(1.08F, -2.685F, 0.0F, 0.0F),
                rotL(1.1F, -4.45F, 0.0F, 0.0F),
                rotL(1.12F, -6.18F, 0.0F, 0.0F),
                rotL(1.14F, -7.861F, 0.0F, 0.0F),
                rotL(1.16F, -9.477F, 0.0F, 0.0F),
                rotL(1.18F, -11.018F, 0.0F, 0.0F),
                rotL(1.2F, -12.47F, 0.0F, 0.0F),
                rotL(1.22F, -13.821F, 0.0F, 0.0F),
                rotL(1.24F, -15.061F, 0.0F, 0.0F),
                rotL(1.26F, -16.18F, 0.0F, 0.0F),
                rotL(1.28F, -17.169F, 0.0F, 0.0F),
                rotL(1.3F, -18.019F, 0.0F, 0.0F),
                rotL(1.32F, -18.725F, 0.0F, 0.0F),
                rotL(1.34F, -19.279F, 0.0F, 0.0F),
                rotL(1.36F, -19.679F, 0.0F, 0.0F),
                rotL(1.38F, -19.919F, 0.0F, 0.0F),
                rotL(1.4F, -20.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_23(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(71);
            ch_23_p0(kfs);
            ch_23_p1(kfs);
            b.addAnimation("leg_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_24(AnimationDefinition.Builder b) {
            b.addAnimation("shin_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.7F, 0.0F, 0.0F, 0.0F),
                rotL(0.72F, 1.793F, 0.0F, 0.0F),
                rotL(0.74F, 3.571F, 0.0F, 0.0F),
                rotL(0.76F, 5.321F, 0.0F, 0.0F),
                rotL(0.78F, 7.027F, 0.0F, 0.0F),
                rotL(0.8F, 8.678F, 0.0F, 0.0F),
                rotL(0.82F, 10.258F, 0.0F, 0.0F),
                rotL(0.84F, 11.756F, 0.0F, 0.0F),
                rotL(0.86F, 13.159F, 0.0F, 0.0F),
                rotL(0.88F, 14.456F, 0.0F, 0.0F),
                rotL(0.9F, 15.637F, 0.0F, 0.0F),
                rotL(0.92F, 16.691F, 0.0F, 0.0F),
                rotL(0.94F, 17.612F, 0.0F, 0.0F),
                rotL(0.96F, 18.391F, 0.0F, 0.0F),
                rotL(0.98F, 19.021F, 0.0F, 0.0F),
                rotL(1.0F, 19.499F, 0.0F, 0.0F),
                rotL(1.02F, 19.819F, 0.0F, 0.0F),
                rotL(1.04F, 19.98F, 0.0F, 0.0F),
                rotL(1.06F, 19.98F, 0.0F, 0.0F),
                rotL(1.08F, 19.819F, 0.0F, 0.0F),
                rotL(1.1F, 19.499F, 0.0F, 0.0F),
                rotL(1.12F, 19.021F, 0.0F, 0.0F),
                rotL(1.14F, 18.391F, 0.0F, 0.0F),
                rotL(1.16F, 17.612F, 0.0F, 0.0F),
                rotL(1.18F, 16.691F, 0.0F, 0.0F),
                rotL(1.2F, 15.637F, 0.0F, 0.0F),
                rotL(1.22F, 14.456F, 0.0F, 0.0F),
                rotL(1.24F, 13.159F, 0.0F, 0.0F),
                rotL(1.26F, 11.756F, 0.0F, 0.0F),
                rotL(1.28F, 10.258F, 0.0F, 0.0F),
                rotL(1.3F, 8.678F, 0.0F, 0.0F),
                rotL(1.32F, 7.027F, 0.0F, 0.0F),
                rotL(1.34F, 5.321F, 0.0F, 0.0F),
                rotL(1.36F, 3.571F, 0.0F, 0.0F),
                rotL(1.38F, 1.793F, 0.0F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_25_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 20.0F, 0.0F, 0.0F),
                rotL(0.02F, 19.919F, 0.0F, 0.0F),
                rotL(0.04F, 19.679F, 0.0F, 0.0F),
                rotL(0.06F, 19.279F, 0.0F, 0.0F),
                rotL(0.08F, 18.725F, 0.0F, 0.0F),
                rotL(0.1F, 18.019F, 0.0F, 0.0F),
                rotL(0.12F, 17.169F, 0.0F, 0.0F),
                rotL(0.14F, 16.18F, 0.0F, 0.0F),
                rotL(0.16F, 15.061F, 0.0F, 0.0F),
                rotL(0.18F, 13.821F, 0.0F, 0.0F),
                rotL(0.2F, 12.47F, 0.0F, 0.0F),
                rotL(0.22F, 11.018F, 0.0F, 0.0F),
                rotL(0.24F, 9.477F, 0.0F, 0.0F),
                rotL(0.26F, 7.861F, 0.0F, 0.0F),
                rotL(0.28F, 6.18F, 0.0F, 0.0F),
                rotL(0.3F, 4.45F, 0.0F, 0.0F),
                rotL(0.32F, 2.685F, 0.0F, 0.0F),
                rotL(0.34F, 0.897F, 0.0F, 0.0F),
                rotL(0.36F, -0.897F, 0.0F, 0.0F),
                rotL(0.38F, -2.685F, 0.0F, 0.0F),
                rotL(0.4F, -4.45F, 0.0F, 0.0F),
                rotL(0.42F, -6.18F, 0.0F, 0.0F),
                rotL(0.44F, -7.861F, 0.0F, 0.0F),
                rotL(0.46F, -9.477F, 0.0F, 0.0F),
                rotL(0.48F, -11.018F, 0.0F, 0.0F),
                rotL(0.5F, -12.47F, 0.0F, 0.0F),
                rotL(0.52F, -13.821F, 0.0F, 0.0F),
                rotL(0.54F, -15.061F, 0.0F, 0.0F),
                rotL(0.56F, -16.18F, 0.0F, 0.0F),
                rotL(0.58F, -17.169F, 0.0F, 0.0F),
                rotL(0.6F, -18.019F, 0.0F, 0.0F),
                rotL(0.62F, -18.725F, 0.0F, 0.0F),
                rotL(0.64F, -19.279F, 0.0F, 0.0F),
                rotL(0.66F, -19.679F, 0.0F, 0.0F),
                rotL(0.68F, -19.919F, 0.0F, 0.0F),
                rotL(0.7F, -20.0F, 0.0F, 0.0F),
                rotL(0.72F, -21.712F, 0.0F, 0.0F),
                rotL(0.74F, -23.25F, 0.0F, 0.0F),
                rotL(0.76F, -24.6F, 0.0F, 0.0F),
                rotL(0.78F, -25.752F, 0.0F, 0.0F),
                rotL(0.8F, -26.697F, 0.0F, 0.0F),
                rotL(0.82F, -27.427F, 0.0F, 0.0F),
                rotL(0.84F, -27.936F, 0.0F, 0.0F),
                rotL(0.86F, -28.22F, 0.0F, 0.0F),
                rotL(0.88F, -28.277F, 0.0F, 0.0F),
                rotL(0.9F, -28.106F, 0.0F, 0.0F),
                rotL(0.92F, -27.709F, 0.0F, 0.0F),
                rotL(0.94F, -27.089F, 0.0F, 0.0F),
                rotL(0.96F, -26.251F, 0.0F, 0.0F),
                rotL(0.98F, -25.201F, 0.0F, 0.0F)
            ));
        }
        private static void ch_25_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -23.949F, 0.0F, 0.0F),
                rotL(1.02F, -22.504F, 0.0F, 0.0F),
                rotL(1.04F, -20.877F, 0.0F, 0.0F),
                rotL(1.06F, -19.083F, 0.0F, 0.0F),
                rotL(1.08F, -17.134F, 0.0F, 0.0F),
                rotL(1.1F, -15.048F, 0.0F, 0.0F),
                rotL(1.12F, -12.841F, 0.0F, 0.0F),
                rotL(1.14F, -10.53F, 0.0F, 0.0F),
                rotL(1.16F, -8.135F, 0.0F, 0.0F),
                rotL(1.18F, -5.674F, 0.0F, 0.0F),
                rotL(1.2F, -3.167F, 0.0F, 0.0F),
                rotL(1.22F, -0.635F, 0.0F, 0.0F),
                rotL(1.24F, 1.903F, 0.0F, 0.0F),
                rotL(1.26F, 4.425F, 0.0F, 0.0F),
                rotL(1.28F, 6.911F, 0.0F, 0.0F),
                rotL(1.3F, 9.342F, 0.0F, 0.0F),
                rotL(1.32F, 11.697F, 0.0F, 0.0F),
                rotL(1.34F, 13.959F, 0.0F, 0.0F),
                rotL(1.36F, 16.107F, 0.0F, 0.0F),
                rotL(1.38F, 18.127F, 0.0F, 0.0F),
                rotL(1.4F, 20.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_25(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(71);
            ch_25_p0(kfs);
            ch_25_p1(kfs);
            b.addAnimation("paw_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_26_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 20.0F, 0.0F, 0.0F),
                rotL(0.02F, 19.919F, 0.0F, 0.0F),
                rotL(0.04F, 19.679F, 0.0F, 0.0F),
                rotL(0.06F, 19.279F, 0.0F, 0.0F),
                rotL(0.08F, 18.725F, 0.0F, 0.0F),
                rotL(0.1F, 18.019F, 0.0F, 0.0F),
                rotL(0.12F, 17.169F, 0.0F, 0.0F),
                rotL(0.14F, 16.18F, 0.0F, 0.0F),
                rotL(0.16F, 15.061F, 0.0F, 0.0F),
                rotL(0.18F, 13.821F, 0.0F, 0.0F),
                rotL(0.2F, 12.47F, 0.0F, 0.0F),
                rotL(0.22F, 11.018F, 0.0F, 0.0F),
                rotL(0.24F, 9.477F, 0.0F, 0.0F),
                rotL(0.26F, 7.861F, 0.0F, 0.0F),
                rotL(0.28F, 6.18F, 0.0F, 0.0F),
                rotL(0.3F, 4.45F, 0.0F, 0.0F),
                rotL(0.32F, 2.685F, 0.0F, 0.0F),
                rotL(0.34F, 0.897F, 0.0F, 0.0F),
                rotL(0.36F, -0.897F, 0.0F, 0.0F),
                rotL(0.38F, -2.685F, 0.0F, 0.0F),
                rotL(0.4F, -4.45F, 0.0F, 0.0F),
                rotL(0.42F, -6.18F, 0.0F, 0.0F),
                rotL(0.44F, -7.861F, 0.0F, 0.0F),
                rotL(0.46F, -9.477F, 0.0F, 0.0F),
                rotL(0.48F, -11.018F, 0.0F, 0.0F),
                rotL(0.5F, -12.47F, 0.0F, 0.0F),
                rotL(0.52F, -13.821F, 0.0F, 0.0F),
                rotL(0.54F, -15.061F, 0.0F, 0.0F),
                rotL(0.56F, -16.18F, 0.0F, 0.0F),
                rotL(0.58F, -17.169F, 0.0F, 0.0F),
                rotL(0.6F, -18.019F, 0.0F, 0.0F),
                rotL(0.62F, -18.725F, 0.0F, 0.0F),
                rotL(0.64F, -19.279F, 0.0F, 0.0F),
                rotL(0.66F, -19.679F, 0.0F, 0.0F),
                rotL(0.68F, -19.919F, 0.0F, 0.0F),
                rotL(0.7F, -20.0F, 0.0F, 0.0F),
                rotL(0.72F, -19.919F, 0.0F, 0.0F),
                rotL(0.74F, -19.679F, 0.0F, 0.0F),
                rotL(0.76F, -19.279F, 0.0F, 0.0F),
                rotL(0.78F, -18.725F, 0.0F, 0.0F),
                rotL(0.8F, -18.019F, 0.0F, 0.0F),
                rotL(0.82F, -17.169F, 0.0F, 0.0F),
                rotL(0.84F, -16.18F, 0.0F, 0.0F),
                rotL(0.86F, -15.061F, 0.0F, 0.0F),
                rotL(0.88F, -13.821F, 0.0F, 0.0F),
                rotL(0.9F, -12.47F, 0.0F, 0.0F),
                rotL(0.92F, -11.018F, 0.0F, 0.0F),
                rotL(0.94F, -9.477F, 0.0F, 0.0F),
                rotL(0.96F, -7.861F, 0.0F, 0.0F),
                rotL(0.98F, -6.18F, 0.0F, 0.0F)
            ));
        }
        private static void ch_26_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -4.45F, 0.0F, 0.0F),
                rotL(1.02F, -2.685F, 0.0F, 0.0F),
                rotL(1.04F, -0.897F, 0.0F, 0.0F),
                rotL(1.06F, 0.897F, 0.0F, 0.0F),
                rotL(1.08F, 2.685F, 0.0F, 0.0F),
                rotL(1.1F, 4.45F, 0.0F, 0.0F),
                rotL(1.12F, 6.18F, 0.0F, 0.0F),
                rotL(1.14F, 7.861F, 0.0F, 0.0F),
                rotL(1.16F, 9.477F, 0.0F, 0.0F),
                rotL(1.18F, 11.018F, 0.0F, 0.0F),
                rotL(1.2F, 12.47F, 0.0F, 0.0F),
                rotL(1.22F, 13.821F, 0.0F, 0.0F),
                rotL(1.24F, 15.061F, 0.0F, 0.0F),
                rotL(1.26F, 16.18F, 0.0F, 0.0F),
                rotL(1.28F, 17.169F, 0.0F, 0.0F),
                rotL(1.3F, 18.019F, 0.0F, 0.0F),
                rotL(1.32F, 18.725F, 0.0F, 0.0F),
                rotL(1.34F, 19.279F, 0.0F, 0.0F),
                rotL(1.36F, 19.679F, 0.0F, 0.0F),
                rotL(1.38F, 19.919F, 0.0F, 0.0F),
                rotL(1.4F, 20.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_26(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(71);
            ch_26_p0(kfs);
            ch_26_p1(kfs);
            b.addAnimation("leg_br", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_27(AnimationDefinition.Builder b) {
            b.addAnimation("shin_br", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, 1.793F, 0.0F, 0.0F),
                rotL(0.04F, 3.571F, 0.0F, 0.0F),
                rotL(0.06F, 5.321F, 0.0F, 0.0F),
                rotL(0.08F, 7.027F, 0.0F, 0.0F),
                rotL(0.1F, 8.678F, 0.0F, 0.0F),
                rotL(0.12F, 10.258F, 0.0F, 0.0F),
                rotL(0.14F, 11.756F, 0.0F, 0.0F),
                rotL(0.16F, 13.159F, 0.0F, 0.0F),
                rotL(0.18F, 14.456F, 0.0F, 0.0F),
                rotL(0.2F, 15.637F, 0.0F, 0.0F),
                rotL(0.22F, 16.691F, 0.0F, 0.0F),
                rotL(0.24F, 17.612F, 0.0F, 0.0F),
                rotL(0.26F, 18.391F, 0.0F, 0.0F),
                rotL(0.28F, 19.021F, 0.0F, 0.0F),
                rotL(0.3F, 19.499F, 0.0F, 0.0F),
                rotL(0.32F, 19.819F, 0.0F, 0.0F),
                rotL(0.34F, 19.98F, 0.0F, 0.0F),
                rotL(0.36F, 19.98F, 0.0F, 0.0F),
                rotL(0.38F, 19.819F, 0.0F, 0.0F),
                rotL(0.4F, 19.499F, 0.0F, 0.0F),
                rotL(0.42F, 19.021F, 0.0F, 0.0F),
                rotL(0.44F, 18.391F, 0.0F, 0.0F),
                rotL(0.46F, 17.612F, 0.0F, 0.0F),
                rotL(0.48F, 16.691F, 0.0F, 0.0F),
                rotL(0.5F, 15.637F, 0.0F, 0.0F),
                rotL(0.52F, 14.456F, 0.0F, 0.0F),
                rotL(0.54F, 13.159F, 0.0F, 0.0F),
                rotL(0.56F, 11.756F, 0.0F, 0.0F),
                rotL(0.58F, 10.258F, 0.0F, 0.0F),
                rotL(0.6F, 8.678F, 0.0F, 0.0F),
                rotL(0.62F, 7.027F, 0.0F, 0.0F),
                rotL(0.64F, 5.321F, 0.0F, 0.0F),
                rotL(0.66F, 3.571F, 0.0F, 0.0F),
                rotL(0.68F, 1.793F, 0.0F, 0.0F),
                rotL(0.7F, 0.0F, 0.0F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_28_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -20.0F, 0.0F, 0.0F),
                rotL(0.02F, -21.712F, 0.0F, 0.0F),
                rotL(0.04F, -23.25F, 0.0F, 0.0F),
                rotL(0.06F, -24.6F, 0.0F, 0.0F),
                rotL(0.08F, -25.752F, 0.0F, 0.0F),
                rotL(0.1F, -26.697F, 0.0F, 0.0F),
                rotL(0.12F, -27.427F, 0.0F, 0.0F),
                rotL(0.14F, -27.936F, 0.0F, 0.0F),
                rotL(0.16F, -28.22F, 0.0F, 0.0F),
                rotL(0.18F, -28.277F, 0.0F, 0.0F),
                rotL(0.2F, -28.106F, 0.0F, 0.0F),
                rotL(0.22F, -27.709F, 0.0F, 0.0F),
                rotL(0.24F, -27.089F, 0.0F, 0.0F),
                rotL(0.26F, -26.251F, 0.0F, 0.0F),
                rotL(0.28F, -25.201F, 0.0F, 0.0F),
                rotL(0.3F, -23.949F, 0.0F, 0.0F),
                rotL(0.32F, -22.504F, 0.0F, 0.0F),
                rotL(0.34F, -20.877F, 0.0F, 0.0F),
                rotL(0.36F, -19.083F, 0.0F, 0.0F),
                rotL(0.38F, -17.134F, 0.0F, 0.0F),
                rotL(0.4F, -15.048F, 0.0F, 0.0F),
                rotL(0.42F, -12.841F, 0.0F, 0.0F),
                rotL(0.44F, -10.53F, 0.0F, 0.0F),
                rotL(0.46F, -8.135F, 0.0F, 0.0F),
                rotL(0.48F, -5.674F, 0.0F, 0.0F),
                rotL(0.5F, -3.167F, 0.0F, 0.0F),
                rotL(0.52F, -0.635F, 0.0F, 0.0F),
                rotL(0.54F, 1.903F, 0.0F, 0.0F),
                rotL(0.56F, 4.425F, 0.0F, 0.0F),
                rotL(0.58F, 6.911F, 0.0F, 0.0F),
                rotL(0.6F, 9.342F, 0.0F, 0.0F),
                rotL(0.62F, 11.697F, 0.0F, 0.0F),
                rotL(0.64F, 13.959F, 0.0F, 0.0F),
                rotL(0.66F, 16.107F, 0.0F, 0.0F),
                rotL(0.68F, 18.127F, 0.0F, 0.0F),
                rotL(0.7F, 20.0F, 0.0F, 0.0F),
                rotL(0.72F, 19.919F, 0.0F, 0.0F),
                rotL(0.74F, 19.679F, 0.0F, 0.0F),
                rotL(0.76F, 19.279F, 0.0F, 0.0F),
                rotL(0.78F, 18.725F, 0.0F, 0.0F),
                rotL(0.8F, 18.019F, 0.0F, 0.0F),
                rotL(0.82F, 17.169F, 0.0F, 0.0F),
                rotL(0.84F, 16.18F, 0.0F, 0.0F),
                rotL(0.86F, 15.061F, 0.0F, 0.0F),
                rotL(0.88F, 13.821F, 0.0F, 0.0F),
                rotL(0.9F, 12.47F, 0.0F, 0.0F),
                rotL(0.92F, 11.018F, 0.0F, 0.0F),
                rotL(0.94F, 9.477F, 0.0F, 0.0F),
                rotL(0.96F, 7.861F, 0.0F, 0.0F),
                rotL(0.98F, 6.18F, 0.0F, 0.0F)
            ));
        }
        private static void ch_28_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 4.45F, 0.0F, 0.0F),
                rotL(1.02F, 2.685F, 0.0F, 0.0F),
                rotL(1.04F, 0.897F, 0.0F, 0.0F),
                rotL(1.06F, -0.897F, 0.0F, 0.0F),
                rotL(1.08F, -2.685F, 0.0F, 0.0F),
                rotL(1.1F, -4.45F, 0.0F, 0.0F),
                rotL(1.12F, -6.18F, 0.0F, 0.0F),
                rotL(1.14F, -7.861F, 0.0F, 0.0F),
                rotL(1.16F, -9.477F, 0.0F, 0.0F),
                rotL(1.18F, -11.018F, 0.0F, 0.0F),
                rotL(1.2F, -12.47F, 0.0F, 0.0F),
                rotL(1.22F, -13.821F, 0.0F, 0.0F),
                rotL(1.24F, -15.061F, 0.0F, 0.0F),
                rotL(1.26F, -16.18F, 0.0F, 0.0F),
                rotL(1.28F, -17.169F, 0.0F, 0.0F),
                rotL(1.3F, -18.019F, 0.0F, 0.0F),
                rotL(1.32F, -18.725F, 0.0F, 0.0F),
                rotL(1.34F, -19.279F, 0.0F, 0.0F),
                rotL(1.36F, -19.679F, 0.0F, 0.0F),
                rotL(1.38F, -19.919F, 0.0F, 0.0F),
                rotL(1.4F, -20.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_28(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(71);
            ch_28_p0(kfs);
            ch_28_p1(kfs);
            b.addAnimation("paw_br", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        static AnimationDefinition create() {
            AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(1.4F).looping();
            ch_0(b);
            ch_1(b);
            ch_2(b);
            ch_3(b);
            ch_4(b);
            ch_5(b);
            ch_6(b);
            ch_7(b);
            ch_8(b);
            ch_9(b);
            ch_10(b);
            ch_11(b);
            ch_12(b);
            ch_13(b);
            ch_14(b);
            ch_15(b);
            ch_16(b);
            ch_17(b);
            ch_18(b);
            ch_19(b);
            ch_20(b);
            ch_21(b);
            ch_22(b);
            ch_23(b);
            ch_24(b);
            ch_25(b);
            ch_26(b);
            ch_27(b);
            ch_28(b);
            return b.build();
        }
    }

    private static final class AttackAnimBuilder {
        private static void ch_0(AnimationDefinition.Builder b) {
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_1_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                posL(0.0F, 0.0F, 0.0F, 0.0F),
                posL(0.01F, 0.0F, 0.022F, 0.0F),
                posL(0.02F, 0.0F, 0.025F, 0.003F),
                posL(0.04F, 0.0F, 0.039F, 0.024F),
                posL(0.05F, 0.0F, 0.054F, 0.045F),
                posL(0.06F, 0.0F, 0.076F, 0.075F),
                posL(0.07F, 0.0F, 0.102F, 0.113F),
                posL(0.08F, 0.0F, 0.136F, 0.16F),
                posL(0.09F, 0.0F, 0.176F, 0.215F),
                posL(0.1F, 0.0F, 0.222F, 0.28F),
                posL(0.11F, 0.0F, 0.273F, 0.352F),
                posL(0.13F, 0.0F, 0.39F, 0.517F),
                posL(0.15F, 0.0F, 0.548F, 0.703F),
                posL(0.19F, 0.0F, 0.88F, 1.097F),
                posL(0.21F, 0.0F, 1.034F, 1.283F),
                posL(0.22F, 0.0F, 1.105F, 1.368F),
                posL(0.23F, 0.0F, 1.17F, 1.448F),
                posL(0.24F, 0.0F, 1.23F, 1.52F),
                posL(0.25F, 0.0F, 1.282F, 1.585F),
                posL(0.26F, 0.0F, 1.328F, 1.64F),
                posL(0.27F, 0.0F, 1.366F, 1.687F),
                posL(0.28F, 0.0F, 1.396F, 1.725F),
                posL(0.29F, 0.0F, 1.421F, 1.755F),
                posL(0.3F, 0.0F, 1.437F, 1.776F),
                posL(0.32F, 0.0F, 1.454F, 1.797F),
                posL(0.34F, 0.0F, 1.457F, 1.8F),
                posL(0.35F, 0.0F, 1.452F, 1.791F),
                posL(0.36F, 0.0F, 1.43F, 1.737F),
                posL(0.37F, 0.0F, 1.377F, 1.603F),
                posL(0.38F, 0.0F, 1.272F, 1.371F),
                posL(0.39F, 0.0F, 1.088F, 1.034F),
                posL(0.4F, 0.0F, 0.801F, 0.593F),
                posL(0.41F, 0.0F, 0.557F, 0.06F),
                posL(0.42F, 0.0F, 0.28F, -0.549F),
                posL(0.43F, 0.0F, 0.486F, -1.211F),
                posL(0.45F, 0.0F, 0.914F, -2.589F),
                posL(0.46F, 0.0F, 1.12F, -3.251F),
                posL(0.47F, 0.0F, 1.309F, -3.86F),
                posL(0.48F, 0.0F, 1.475F, -4.393F),
                posL(0.49F, 0.0F, 1.612F, -4.834F),
                posL(0.5F, 0.0F, 1.717F, -5.171F),
                posL(0.51F, 0.0F, 1.789F, -5.403F),
                posL(0.52F, 0.0F, 1.83F, -5.537F),
                posL(0.53F, 0.0F, 1.847F, -5.591F),
                posL(0.54F, 0.0F, 1.85F, -5.6F),
                posL(0.55F, 0.0F, 1.849F, -5.598F),
                posL(0.56F, 0.0F, 1.839F, -5.586F),
                posL(0.57F, 0.0F, 1.816F, -5.555F),
                posL(0.58F, 0.0F, 1.775F, -5.501F),
                posL(0.59F, 0.0F, 1.715F, -5.419F)
            ));
        }
        private static void ch_1_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                posL(0.6F, 0.0F, 1.633F, -5.31F),
                posL(0.61F, 0.0F, 1.53F, -5.174F),
                posL(0.62F, 0.0F, 1.409F, -5.012F),
                posL(0.63F, 0.0F, 1.272F, -4.829F),
                posL(0.64F, 0.0F, 1.122F, -4.629F),
                posL(0.65F, 0.0F, 0.963F, -4.418F),
                posL(0.67F, 0.0F, 0.637F, -3.982F),
                posL(0.68F, 0.0F, 0.478F, -3.771F),
                posL(0.69F, 0.0F, 0.328F, -3.571F),
                posL(0.7F, 0.0F, 0.191F, -3.388F),
                posL(0.71F, 0.0F, 0.07F, -3.226F),
                posL(0.72F, 0.0F, -0.033F, -3.09F),
                posL(0.73F, 0.0F, -0.115F, -2.981F),
                posL(0.74F, 0.0F, -0.175F, -2.899F),
                posL(0.75F, 0.0F, -0.216F, -2.845F),
                posL(0.76F, 0.0F, -0.239F, -2.814F),
                posL(0.77F, 0.0F, -0.249F, -2.802F),
                posL(0.8F, 0.0F, -0.25F, -2.797F),
                posL(0.81F, 0.0F, -0.249F, -2.791F),
                posL(0.82F, 0.0F, -0.248F, -2.779F),
                posL(0.83F, 0.0F, -0.246F, -2.761F),
                posL(0.84F, 0.0F, -0.244F, -2.735F),
                posL(0.85F, 0.0F, -0.241F, -2.701F),
                posL(0.86F, 0.0F, -0.237F, -2.658F),
                posL(0.87F, 0.0F, -0.233F, -2.605F),
                posL(0.88F, 0.0F, -0.227F, -2.544F),
                posL(0.89F, 0.0F, -0.221F, -2.474F),
                posL(0.9F, 0.0F, -0.214F, -2.395F),
                posL(0.91F, 0.0F, -0.206F, -2.307F),
                posL(0.92F, 0.0F, -0.198F, -2.212F),
                posL(0.93F, 0.0F, -0.188F, -2.11F),
                posL(0.94F, 0.0F, -0.179F, -2.002F),
                posL(0.96F, 0.0F, -0.158F, -1.77F),
                posL(1.02F, 0.0F, -0.092F, -1.03F),
                posL(1.04F, 0.0F, -0.071F, -0.798F),
                posL(1.05F, 0.0F, -0.062F, -0.69F),
                posL(1.06F, 0.0F, -0.052F, -0.588F),
                posL(1.07F, 0.0F, -0.044F, -0.493F),
                posL(1.08F, 0.0F, -0.036F, -0.405F),
                posL(1.09F, 0.0F, -0.029F, -0.326F),
                posL(1.1F, 0.0F, -0.023F, -0.256F),
                posL(1.11F, 0.0F, -0.017F, -0.195F),
                posL(1.12F, 0.0F, 0.006F, -0.142F),
                posL(1.13F, 0.0F, 0.011F, -0.099F),
                posL(1.14F, 0.0F, 0.015F, -0.065F),
                posL(1.15F, 0.0F, 0.018F, -0.039F),
                posL(1.16F, 0.0F, 0.02F, -0.021F),
                posL(1.17F, 0.0F, 0.021F, -0.009F),
                posL(1.19F, 0.0F, 0.022F, 0.0F),
                posL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_1(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(100);
            ch_1_p0(kfs);
            ch_1_p1(kfs);
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.POSITION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_2_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.002F, 0.0F, 0.0F),
                rotL(0.02F, 0.017F, 0.0F, 0.0F),
                rotL(0.03F, 0.054F, 0.0F, 0.0F),
                rotL(0.04F, 0.122F, 0.0F, 0.0F),
                rotL(0.05F, 0.227F, 0.0F, 0.0F),
                rotL(0.06F, 0.373F, 0.0F, 0.0F),
                rotL(0.07F, 0.563F, 0.0F, 0.0F),
                rotL(0.08F, 0.798F, 0.0F, 0.0F),
                rotL(0.09F, 1.077F, 0.0F, 0.0F),
                rotL(0.1F, 1.398F, 0.0F, 0.0F),
                rotL(0.11F, 1.76F, 0.0F, 0.0F),
                rotL(0.12F, 2.158F, 0.0F, 0.0F),
                rotL(0.13F, 2.587F, 0.0F, 0.0F),
                rotL(0.14F, 3.042F, 0.0F, 0.0F),
                rotL(0.15F, 3.516F, 0.0F, 0.0F),
                rotL(0.16F, 4.005F, 0.0F, 0.0F),
                rotL(0.18F, 4.995F, 0.0F, 0.0F),
                rotL(0.19F, 5.484F, 0.0F, 0.0F),
                rotL(0.2F, 5.958F, 0.0F, 0.0F),
                rotL(0.21F, 6.413F, 0.0F, 0.0F),
                rotL(0.22F, 6.842F, 0.0F, 0.0F),
                rotL(0.23F, 7.24F, 0.0F, 0.0F),
                rotL(0.24F, 7.602F, 0.0F, 0.0F),
                rotL(0.25F, 7.923F, 0.0F, 0.0F),
                rotL(0.26F, 8.202F, 0.0F, 0.0F),
                rotL(0.27F, 8.437F, 0.0F, 0.0F),
                rotL(0.28F, 8.627F, 0.0F, 0.0F),
                rotL(0.29F, 8.773F, 0.0F, 0.0F),
                rotL(0.3F, 8.878F, 0.0F, 0.0F),
                rotL(0.31F, 8.946F, 0.0F, 0.0F),
                rotL(0.32F, 8.983F, 0.0F, 0.0F),
                rotL(0.33F, 8.998F, 0.0F, 0.0F),
                rotL(0.34F, 9.0F, 0.0F, 0.0F),
                rotL(0.35F, 8.983F, 0.0F, 0.0F),
                rotL(0.36F, 8.872F, 0.0F, 0.0F),
                rotL(0.37F, 8.601F, 0.0F, 0.0F),
                rotL(0.38F, 8.131F, 0.0F, 0.0F),
                rotL(0.39F, 7.447F, 0.0F, 0.0F),
                rotL(0.4F, 6.554F, 0.0F, 0.0F),
                rotL(0.41F, 5.472F, 0.0F, 0.0F),
                rotL(0.42F, 4.238F, 0.0F, 0.0F),
                rotL(0.43F, 2.897F, 0.0F, 0.0F),
                rotL(0.45F, 0.103F, 0.0F, 0.0F),
                rotL(0.46F, -1.238F, 0.0F, 0.0F),
                rotL(0.47F, -2.472F, 0.0F, 0.0F),
                rotL(0.48F, -3.554F, 0.0F, 0.0F),
                rotL(0.49F, -4.447F, 0.0F, 0.0F),
                rotL(0.5F, -5.131F, 0.0F, 0.0F),
                rotL(0.51F, -5.601F, 0.0F, 0.0F)
            ));
        }
        private static void ch_2_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, -5.872F, 0.0F, 0.0F),
                rotL(0.53F, -5.983F, 0.0F, 0.0F),
                rotL(0.54F, -6.0F, 0.0F, 0.0F),
                rotL(0.55F, -5.998F, 0.0F, 0.0F),
                rotL(0.56F, -5.985F, 0.0F, 0.0F),
                rotL(0.57F, -5.952F, 0.0F, 0.0F),
                rotL(0.58F, -5.894F, 0.0F, 0.0F),
                rotL(0.59F, -5.806F, 0.0F, 0.0F),
                rotL(0.6F, -5.689F, 0.0F, 0.0F),
                rotL(0.61F, -5.543F, 0.0F, 0.0F),
                rotL(0.62F, -5.37F, 0.0F, 0.0F),
                rotL(0.63F, -5.174F, 0.0F, 0.0F),
                rotL(0.64F, -4.96F, 0.0F, 0.0F),
                rotL(0.65F, -4.733F, 0.0F, 0.0F),
                rotL(0.67F, -4.267F, 0.0F, 0.0F),
                rotL(0.68F, -4.04F, 0.0F, 0.0F),
                rotL(0.69F, -3.826F, 0.0F, 0.0F),
                rotL(0.7F, -3.63F, 0.0F, 0.0F),
                rotL(0.71F, -3.457F, 0.0F, 0.0F),
                rotL(0.72F, -3.311F, 0.0F, 0.0F),
                rotL(0.73F, -3.194F, 0.0F, 0.0F),
                rotL(0.74F, -3.106F, 0.0F, 0.0F),
                rotL(0.75F, -3.048F, 0.0F, 0.0F),
                rotL(0.76F, -3.015F, 0.0F, 0.0F),
                rotL(0.77F, -3.002F, 0.0F, 0.0F),
                rotL(0.8F, -2.997F, 0.0F, 0.0F),
                rotL(0.81F, -2.99F, 0.0F, 0.0F),
                rotL(0.82F, -2.978F, 0.0F, 0.0F),
                rotL(0.83F, -2.958F, 0.0F, 0.0F),
                rotL(0.84F, -2.93F, 0.0F, 0.0F),
                rotL(0.85F, -2.894F, 0.0F, 0.0F),
                rotL(0.86F, -2.847F, 0.0F, 0.0F),
                rotL(0.87F, -2.792F, 0.0F, 0.0F),
                rotL(0.88F, -2.726F, 0.0F, 0.0F),
                rotL(0.89F, -2.651F, 0.0F, 0.0F),
                rotL(0.9F, -2.566F, 0.0F, 0.0F),
                rotL(0.91F, -2.472F, 0.0F, 0.0F),
                rotL(0.92F, -2.37F, 0.0F, 0.0F),
                rotL(0.93F, -2.261F, 0.0F, 0.0F),
                rotL(0.94F, -2.145F, 0.0F, 0.0F),
                rotL(0.96F, -1.896F, 0.0F, 0.0F),
                rotL(1.02F, -1.104F, 0.0F, 0.0F),
                rotL(1.03F, -0.977F, 0.0F, 0.0F),
                rotL(1.04F, -0.855F, 0.0F, 0.0F),
                rotL(1.05F, -0.739F, 0.0F, 0.0F),
                rotL(1.06F, -0.63F, 0.0F, 0.0F),
                rotL(1.07F, -0.528F, 0.0F, 0.0F),
                rotL(1.08F, -0.434F, 0.0F, 0.0F),
                rotL(1.09F, -0.349F, 0.0F, 0.0F),
                rotL(1.1F, -0.274F, 0.0F, 0.0F)
            ));
        }
        private static void ch_2_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.11F, -0.208F, 0.0F, 0.0F),
                rotL(1.12F, -0.153F, 0.0F, 0.0F),
                rotL(1.13F, -0.106F, 0.0F, 0.0F),
                rotL(1.14F, -0.07F, 0.0F, 0.0F),
                rotL(1.15F, -0.042F, 0.0F, 0.0F),
                rotL(1.16F, -0.022F, 0.0F, 0.0F),
                rotL(1.18F, -0.003F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_2(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(108);
            ch_2_p0(kfs);
            ch_2_p1(kfs);
            ch_2_p2(kfs);
            b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_3(AnimationDefinition.Builder b) {
            b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.POSITION,
                posL(0.0F, 0.0F, 0.0F, 0.0F),
                posL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_4_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.007F, 0.0F, 0.0F),
                rotL(0.03F, -0.024F, 0.0F, 0.0F),
                rotL(0.04F, -0.054F, 0.0F, 0.0F),
                rotL(0.05F, -0.101F, 0.0F, 0.0F),
                rotL(0.06F, -0.166F, 0.0F, 0.0F),
                rotL(0.07F, -0.25F, 0.0F, 0.0F),
                rotL(0.08F, -0.354F, 0.0F, 0.0F),
                rotL(0.09F, -0.479F, 0.0F, 0.0F),
                rotL(0.1F, -0.622F, 0.0F, 0.0F),
                rotL(0.11F, -0.782F, 0.0F, 0.0F),
                rotL(0.12F, -0.959F, 0.0F, 0.0F),
                rotL(0.13F, -1.15F, 0.0F, 0.0F),
                rotL(0.14F, -1.352F, 0.0F, 0.0F),
                rotL(0.15F, -1.563F, 0.0F, 0.0F),
                rotL(0.19F, -2.437F, 0.0F, 0.0F),
                rotL(0.2F, -2.648F, 0.0F, 0.0F),
                rotL(0.21F, -2.85F, 0.0F, 0.0F),
                rotL(0.22F, -3.041F, 0.0F, 0.0F),
                rotL(0.23F, -3.218F, 0.0F, 0.0F),
                rotL(0.24F, -3.378F, 0.0F, 0.0F),
                rotL(0.25F, -3.521F, 0.0F, 0.0F),
                rotL(0.26F, -3.646F, 0.0F, 0.0F),
                rotL(0.27F, -3.75F, 0.0F, 0.0F),
                rotL(0.28F, -3.834F, 0.0F, 0.0F),
                rotL(0.29F, -3.899F, 0.0F, 0.0F),
                rotL(0.3F, -3.946F, 0.0F, 0.0F),
                rotL(0.31F, -3.976F, 0.0F, 0.0F),
                rotL(0.32F, -3.993F, 0.0F, 0.0F),
                rotL(0.34F, -4.0F, 0.0F, 0.0F),
                rotL(0.35F, -3.992F, 0.0F, 0.0F),
                rotL(0.36F, -3.94F, 0.0F, 0.0F),
                rotL(0.37F, -3.814F, 0.0F, 0.0F),
                rotL(0.38F, -3.595F, 0.0F, 0.0F),
                rotL(0.39F, -3.275F, 0.0F, 0.0F),
                rotL(0.4F, -2.858F, 0.0F, 0.0F),
                rotL(0.41F, -2.354F, 0.0F, 0.0F),
                rotL(0.42F, -1.778F, 0.0F, 0.0F),
                rotL(0.43F, -1.152F, 0.0F, 0.0F),
                rotL(0.45F, 0.152F, 0.0F, 0.0F),
                rotL(0.46F, 0.778F, 0.0F, 0.0F),
                rotL(0.47F, 1.354F, 0.0F, 0.0F),
                rotL(0.48F, 1.858F, 0.0F, 0.0F),
                rotL(0.49F, 2.275F, 0.0F, 0.0F),
                rotL(0.5F, 2.595F, 0.0F, 0.0F),
                rotL(0.51F, 2.814F, 0.0F, 0.0F),
                rotL(0.52F, 2.94F, 0.0F, 0.0F),
                rotL(0.53F, 2.992F, 0.0F, 0.0F),
                rotL(0.54F, 3.0F, 0.0F, 0.0F),
                rotL(0.55F, 2.998F, 0.0F, 0.0F)
            ));
        }
        private static void ch_4_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.56F, 2.985F, 0.0F, 0.0F),
                rotL(0.57F, 2.952F, 0.0F, 0.0F),
                rotL(0.58F, 2.894F, 0.0F, 0.0F),
                rotL(0.59F, 2.806F, 0.0F, 0.0F),
                rotL(0.6F, 2.689F, 0.0F, 0.0F),
                rotL(0.61F, 2.543F, 0.0F, 0.0F),
                rotL(0.62F, 2.37F, 0.0F, 0.0F),
                rotL(0.63F, 2.174F, 0.0F, 0.0F),
                rotL(0.64F, 1.96F, 0.0F, 0.0F),
                rotL(0.65F, 1.733F, 0.0F, 0.0F),
                rotL(0.67F, 1.267F, 0.0F, 0.0F),
                rotL(0.68F, 1.04F, 0.0F, 0.0F),
                rotL(0.69F, 0.826F, 0.0F, 0.0F),
                rotL(0.7F, 0.63F, 0.0F, 0.0F),
                rotL(0.71F, 0.457F, 0.0F, 0.0F),
                rotL(0.72F, 0.311F, 0.0F, 0.0F),
                rotL(0.73F, 0.194F, 0.0F, 0.0F),
                rotL(0.74F, 0.106F, 0.0F, 0.0F),
                rotL(0.75F, 0.048F, 0.0F, 0.0F),
                rotL(0.76F, 0.015F, 0.0F, 0.0F),
                rotL(0.77F, 0.002F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_4(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(72);
            ch_4_p0(kfs);
            ch_4_p1(kfs);
            b.addAnimation("mid_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_5_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, -0.001F, 0.0F, 0.0F),
                rotL(0.02F, -0.009F, 0.0F, 0.0F),
                rotL(0.03F, -0.03F, 0.0F, 0.0F),
                rotL(0.04F, -0.068F, 0.0F, 0.0F),
                rotL(0.05F, -0.126F, 0.0F, 0.0F),
                rotL(0.06F, -0.207F, 0.0F, 0.0F),
                rotL(0.07F, -0.313F, 0.0F, 0.0F),
                rotL(0.08F, -0.443F, 0.0F, 0.0F),
                rotL(0.09F, -0.598F, 0.0F, 0.0F),
                rotL(0.1F, -0.777F, 0.0F, 0.0F),
                rotL(0.11F, -0.978F, 0.0F, 0.0F),
                rotL(0.12F, -1.199F, 0.0F, 0.0F),
                rotL(0.13F, -1.437F, 0.0F, 0.0F),
                rotL(0.14F, -1.69F, 0.0F, 0.0F),
                rotL(0.15F, -1.954F, 0.0F, 0.0F),
                rotL(0.19F, -3.046F, 0.0F, 0.0F),
                rotL(0.2F, -3.31F, 0.0F, 0.0F),
                rotL(0.21F, -3.563F, 0.0F, 0.0F),
                rotL(0.22F, -3.801F, 0.0F, 0.0F),
                rotL(0.23F, -4.022F, 0.0F, 0.0F),
                rotL(0.24F, -4.223F, 0.0F, 0.0F),
                rotL(0.25F, -4.402F, 0.0F, 0.0F),
                rotL(0.26F, -4.557F, 0.0F, 0.0F),
                rotL(0.27F, -4.687F, 0.0F, 0.0F),
                rotL(0.28F, -4.793F, 0.0F, 0.0F),
                rotL(0.29F, -4.874F, 0.0F, 0.0F),
                rotL(0.3F, -4.932F, 0.0F, 0.0F),
                rotL(0.31F, -4.97F, 0.0F, 0.0F),
                rotL(0.32F, -4.991F, 0.0F, 0.0F),
                rotL(0.33F, -4.999F, 0.0F, 0.0F),
                rotL(0.34F, -5.0F, 0.0F, 0.0F),
                rotL(0.35F, -4.99F, 0.0F, 0.0F),
                rotL(0.36F, -4.923F, 0.0F, 0.0F),
                rotL(0.37F, -4.76F, 0.0F, 0.0F),
                rotL(0.38F, -4.479F, 0.0F, 0.0F),
                rotL(0.39F, -4.068F, 0.0F, 0.0F),
                rotL(0.4F, -3.532F, 0.0F, 0.0F),
                rotL(0.41F, -2.883F, 0.0F, 0.0F),
                rotL(0.42F, -2.143F, 0.0F, 0.0F),
                rotL(0.43F, -1.338F, 0.0F, 0.0F),
                rotL(0.45F, 0.338F, 0.0F, 0.0F),
                rotL(0.46F, 1.143F, 0.0F, 0.0F),
                rotL(0.47F, 1.883F, 0.0F, 0.0F),
                rotL(0.48F, 2.532F, 0.0F, 0.0F),
                rotL(0.49F, 3.068F, 0.0F, 0.0F),
                rotL(0.5F, 3.479F, 0.0F, 0.0F),
                rotL(0.51F, 3.76F, 0.0F, 0.0F),
                rotL(0.52F, 3.923F, 0.0F, 0.0F),
                rotL(0.53F, 3.99F, 0.0F, 0.0F)
            ));
        }
        private static void ch_5_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.54F, 4.0F, 0.0F, 0.0F),
                rotL(0.55F, 3.997F, 0.0F, 0.0F),
                rotL(0.56F, 3.98F, 0.0F, 0.0F),
                rotL(0.57F, 3.936F, 0.0F, 0.0F),
                rotL(0.58F, 3.858F, 0.0F, 0.0F),
                rotL(0.59F, 3.742F, 0.0F, 0.0F),
                rotL(0.6F, 3.586F, 0.0F, 0.0F),
                rotL(0.61F, 3.391F, 0.0F, 0.0F),
                rotL(0.62F, 3.16F, 0.0F, 0.0F),
                rotL(0.63F, 2.899F, 0.0F, 0.0F),
                rotL(0.64F, 2.614F, 0.0F, 0.0F),
                rotL(0.65F, 2.311F, 0.0F, 0.0F),
                rotL(0.67F, 1.689F, 0.0F, 0.0F),
                rotL(0.68F, 1.386F, 0.0F, 0.0F),
                rotL(0.69F, 1.101F, 0.0F, 0.0F),
                rotL(0.7F, 0.84F, 0.0F, 0.0F),
                rotL(0.71F, 0.609F, 0.0F, 0.0F),
                rotL(0.72F, 0.414F, 0.0F, 0.0F),
                rotL(0.73F, 0.258F, 0.0F, 0.0F),
                rotL(0.74F, 0.142F, 0.0F, 0.0F),
                rotL(0.75F, 0.064F, 0.0F, 0.0F),
                rotL(0.76F, 0.02F, 0.0F, 0.0F),
                rotL(0.77F, 0.003F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_5(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(74);
            ch_5_p0(kfs);
            ch_5_p1(kfs);
            b.addAnimation("pelvis_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_6_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.001F, 0.0F, 0.0F),
                rotL(0.02F, 0.011F, 0.0F, 0.0F),
                rotL(0.03F, 0.036F, 0.0F, 0.0F),
                rotL(0.04F, 0.081F, 0.0F, 0.0F),
                rotL(0.05F, 0.151F, 0.0F, 0.0F),
                rotL(0.06F, 0.249F, 0.0F, 0.0F),
                rotL(0.07F, 0.375F, 0.0F, 0.0F),
                rotL(0.08F, 0.532F, 0.0F, 0.0F),
                rotL(0.09F, 0.718F, 0.0F, 0.0F),
                rotL(0.1F, 0.932F, 0.0F, 0.0F),
                rotL(0.11F, 1.173F, 0.0F, 0.0F),
                rotL(0.12F, 1.439F, 0.0F, 0.0F),
                rotL(0.13F, 1.725F, 0.0F, 0.0F),
                rotL(0.14F, 2.028F, 0.0F, 0.0F),
                rotL(0.15F, 2.344F, 0.0F, 0.0F),
                rotL(0.19F, 3.656F, 0.0F, 0.0F),
                rotL(0.2F, 3.972F, 0.0F, 0.0F),
                rotL(0.21F, 4.275F, 0.0F, 0.0F),
                rotL(0.22F, 4.561F, 0.0F, 0.0F),
                rotL(0.23F, 4.827F, 0.0F, 0.0F),
                rotL(0.24F, 5.068F, 0.0F, 0.0F),
                rotL(0.25F, 5.282F, 0.0F, 0.0F),
                rotL(0.26F, 5.468F, 0.0F, 0.0F),
                rotL(0.27F, 5.625F, 0.0F, 0.0F),
                rotL(0.28F, 5.751F, 0.0F, 0.0F),
                rotL(0.29F, 5.849F, 0.0F, 0.0F),
                rotL(0.3F, 5.919F, 0.0F, 0.0F),
                rotL(0.31F, 5.964F, 0.0F, 0.0F),
                rotL(0.32F, 5.989F, 0.0F, 0.0F),
                rotL(0.33F, 5.999F, 0.0F, 0.0F),
                rotL(0.34F, 6.0F, 0.0F, 0.0F),
                rotL(0.35F, 5.987F, 0.0F, 0.0F),
                rotL(0.36F, 5.906F, 0.0F, 0.0F),
                rotL(0.37F, 5.707F, 0.0F, 0.0F),
                rotL(0.38F, 5.363F, 0.0F, 0.0F),
                rotL(0.39F, 4.861F, 0.0F, 0.0F),
                rotL(0.4F, 4.206F, 0.0F, 0.0F),
                rotL(0.41F, 3.413F, 0.0F, 0.0F),
                rotL(0.42F, 2.508F, 0.0F, 0.0F),
                rotL(0.43F, 1.524F, 0.0F, 0.0F),
                rotL(0.45F, -0.524F, 0.0F, 0.0F),
                rotL(0.46F, -1.508F, 0.0F, 0.0F),
                rotL(0.47F, -2.413F, 0.0F, 0.0F),
                rotL(0.48F, -3.206F, 0.0F, 0.0F),
                rotL(0.49F, -3.861F, 0.0F, 0.0F),
                rotL(0.5F, -4.363F, 0.0F, 0.0F),
                rotL(0.51F, -4.707F, 0.0F, 0.0F),
                rotL(0.52F, -4.906F, 0.0F, 0.0F),
                rotL(0.53F, -4.987F, 0.0F, 0.0F)
            ));
        }
        private static void ch_6_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.54F, -5.0F, 0.0F, 0.0F),
                rotL(0.55F, -4.997F, 0.0F, 0.0F),
                rotL(0.56F, -4.975F, 0.0F, 0.0F),
                rotL(0.57F, -4.92F, 0.0F, 0.0F),
                rotL(0.58F, -4.823F, 0.0F, 0.0F),
                rotL(0.59F, -4.677F, 0.0F, 0.0F),
                rotL(0.6F, -4.482F, 0.0F, 0.0F),
                rotL(0.61F, -4.239F, 0.0F, 0.0F),
                rotL(0.62F, -3.951F, 0.0F, 0.0F),
                rotL(0.63F, -3.624F, 0.0F, 0.0F),
                rotL(0.64F, -3.267F, 0.0F, 0.0F),
                rotL(0.65F, -2.889F, 0.0F, 0.0F),
                rotL(0.67F, -2.111F, 0.0F, 0.0F),
                rotL(0.68F, -1.733F, 0.0F, 0.0F),
                rotL(0.69F, -1.376F, 0.0F, 0.0F),
                rotL(0.7F, -1.049F, 0.0F, 0.0F),
                rotL(0.71F, -0.761F, 0.0F, 0.0F),
                rotL(0.72F, -0.518F, 0.0F, 0.0F),
                rotL(0.73F, -0.323F, 0.0F, 0.0F),
                rotL(0.74F, -0.177F, 0.0F, 0.0F),
                rotL(0.75F, -0.08F, 0.0F, 0.0F),
                rotL(0.76F, -0.025F, 0.0F, 0.0F),
                rotL(0.77F, -0.003F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_6(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(74);
            ch_6_p0(kfs);
            ch_6_p1(kfs);
            b.addAnimation("neck_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_7_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.002F, 0.0F, 0.0F),
                rotL(0.02F, 0.015F, 0.0F, 0.0F),
                rotL(0.03F, 0.048F, 0.0F, 0.0F),
                rotL(0.04F, 0.108F, 0.0F, 0.0F),
                rotL(0.05F, 0.202F, 0.0F, 0.0F),
                rotL(0.06F, 0.331F, 0.0F, 0.0F),
                rotL(0.07F, 0.5F, 0.0F, 0.0F),
                rotL(0.08F, 0.709F, 0.0F, 0.0F),
                rotL(0.09F, 0.957F, 0.0F, 0.0F),
                rotL(0.1F, 1.243F, 0.0F, 0.0F),
                rotL(0.11F, 1.565F, 0.0F, 0.0F),
                rotL(0.12F, 1.918F, 0.0F, 0.0F),
                rotL(0.13F, 2.299F, 0.0F, 0.0F),
                rotL(0.14F, 2.704F, 0.0F, 0.0F),
                rotL(0.15F, 3.126F, 0.0F, 0.0F),
                rotL(0.16F, 3.56F, 0.0F, 0.0F),
                rotL(0.18F, 4.44F, 0.0F, 0.0F),
                rotL(0.19F, 4.874F, 0.0F, 0.0F),
                rotL(0.2F, 5.296F, 0.0F, 0.0F),
                rotL(0.21F, 5.701F, 0.0F, 0.0F),
                rotL(0.22F, 6.082F, 0.0F, 0.0F),
                rotL(0.23F, 6.435F, 0.0F, 0.0F),
                rotL(0.24F, 6.757F, 0.0F, 0.0F),
                rotL(0.25F, 7.043F, 0.0F, 0.0F),
                rotL(0.26F, 7.291F, 0.0F, 0.0F),
                rotL(0.27F, 7.5F, 0.0F, 0.0F),
                rotL(0.28F, 7.669F, 0.0F, 0.0F),
                rotL(0.29F, 7.798F, 0.0F, 0.0F),
                rotL(0.3F, 7.892F, 0.0F, 0.0F),
                rotL(0.31F, 7.952F, 0.0F, 0.0F),
                rotL(0.32F, 7.985F, 0.0F, 0.0F),
                rotL(0.33F, 7.998F, 0.0F, 0.0F),
                rotL(0.34F, 8.0F, 0.0F, 0.0F),
                rotL(0.35F, 7.986F, 0.0F, 0.008F),
                rotL(0.36F, 7.897F, 0.0F, 0.06F),
                rotL(0.37F, 7.681F, 0.0F, 0.186F),
                rotL(0.38F, 7.305F, 0.0F, 0.405F),
                rotL(0.39F, 6.758F, 0.0F, 0.725F),
                rotL(0.4F, 6.043F, 0.0F, 1.142F),
                rotL(0.41F, 5.178F, 0.0F, 1.646F),
                rotL(0.42F, 4.191F, 0.0F, 2.222F),
                rotL(0.43F, 3.118F, 0.0F, 2.848F),
                rotL(0.45F, 0.882F, 0.0F, 4.152F),
                rotL(0.46F, -0.191F, 0.0F, 4.778F),
                rotL(0.47F, -1.178F, 0.0F, 5.354F),
                rotL(0.48F, -2.043F, 0.0F, 5.858F),
                rotL(0.49F, -2.758F, 0.0F, 6.275F),
                rotL(0.5F, -3.305F, 0.0F, 6.595F),
                rotL(0.51F, -3.681F, 0.0F, 6.814F)
            ));
        }
        private static void ch_7_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, -3.897F, 0.0F, 6.94F),
                rotL(0.53F, -3.986F, 0.0F, 6.992F),
                rotL(0.54F, -4.0F, 0.0F, 7.0F),
                rotL(0.55F, -3.999F, 0.0F, 6.99F),
                rotL(0.56F, -3.99F, 0.0F, 6.924F),
                rotL(0.57F, -3.968F, 0.0F, 6.759F),
                rotL(0.58F, -3.929F, 0.0F, 6.468F),
                rotL(0.59F, -3.871F, 0.0F, 6.032F),
                rotL(0.6F, -3.793F, 0.0F, 5.447F),
                rotL(0.61F, -3.696F, 0.0F, 4.717F),
                rotL(0.62F, -3.58F, 0.0F, 3.852F),
                rotL(0.63F, -3.45F, 0.0F, 2.872F),
                rotL(0.64F, -3.307F, 0.0F, 1.801F),
                rotL(0.65F, -3.156F, 0.0F, 0.666F),
                rotL(0.67F, -2.844F, 0.0F, -1.666F),
                rotL(0.68F, -2.693F, 0.0F, -2.801F),
                rotL(0.69F, -2.55F, 0.0F, -3.872F),
                rotL(0.7F, -2.42F, 0.0F, -4.852F),
                rotL(0.71F, -2.304F, 0.0F, -5.717F),
                rotL(0.72F, -2.207F, 0.0F, -6.447F),
                rotL(0.73F, -2.129F, 0.0F, -7.032F),
                rotL(0.74F, -2.071F, 0.0F, -7.468F),
                rotL(0.75F, -2.032F, 0.0F, -7.759F),
                rotL(0.76F, -2.01F, 0.0F, -7.924F),
                rotL(0.77F, -2.001F, 0.0F, -7.99F),
                rotL(0.78F, -2.0F, 0.0F, -8.0F),
                rotL(0.79F, -2.0F, 0.0F, -7.999F),
                rotL(0.8F, -1.998F, 0.0F, -7.992F),
                rotL(0.81F, -1.993F, 0.0F, -7.974F),
                rotL(0.82F, -1.985F, 0.0F, -7.94F),
                rotL(0.83F, -1.972F, 0.0F, -7.888F),
                rotL(0.84F, -1.953F, 0.0F, -7.814F),
                rotL(0.85F, -1.929F, 0.0F, -7.716F),
                rotL(0.86F, -1.898F, 0.0F, -7.593F),
                rotL(0.87F, -1.861F, 0.0F, -7.444F),
                rotL(0.88F, -1.817F, 0.0F, -7.269F),
                rotL(0.89F, -1.767F, 0.0F, -7.068F),
                rotL(0.9F, -1.711F, 0.0F, -6.842F),
                rotL(0.91F, -1.648F, 0.0F, -6.593F),
                rotL(0.92F, -1.58F, 0.0F, -6.321F),
                rotL(0.93F, -1.507F, 0.0F, -6.029F),
                rotL(0.94F, -1.43F, 0.0F, -5.719F),
                rotL(0.95F, -1.349F, 0.0F, -5.394F),
                rotL(0.96F, -1.264F, 0.0F, -5.057F),
                rotL(0.97F, -1.177F, 0.0F, -4.71F),
                rotL(1.01F, -0.823F, 0.0F, -3.29F),
                rotL(1.02F, -0.736F, 0.0F, -2.943F),
                rotL(1.03F, -0.651F, 0.0F, -2.606F),
                rotL(1.04F, -0.57F, 0.0F, -2.281F),
                rotL(1.05F, -0.493F, 0.0F, -1.971F)
            ));
        }
        private static void ch_7_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.06F, -0.42F, 0.0F, -1.679F),
                rotL(1.07F, -0.352F, 0.0F, -1.407F),
                rotL(1.08F, -0.289F, 0.0F, -1.158F),
                rotL(1.09F, -0.233F, 0.0F, -0.932F),
                rotL(1.1F, -0.183F, 0.0F, -0.731F),
                rotL(1.11F, -0.139F, 0.0F, -0.556F),
                rotL(1.12F, -0.102F, 0.0F, -0.407F),
                rotL(1.13F, -0.071F, 0.0F, -0.284F),
                rotL(1.14F, -0.047F, 0.0F, -0.186F),
                rotL(1.15F, -0.028F, 0.0F, -0.112F),
                rotL(1.16F, -0.015F, 0.0F, -0.06F),
                rotL(1.17F, -0.007F, 0.0F, -0.026F),
                rotL(1.18F, -0.002F, 0.0F, -0.008F),
                rotL(1.19F, 0.0F, 0.0F, -0.001F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_7(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(115);
            ch_7_p0(kfs);
            ch_7_p1(kfs);
            ch_7_p2(kfs);
            b.addAnimation("head_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_8_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, -0.006F, 0.0F, 0.0F),
                rotL(0.02F, -0.048F, 0.0F, 0.0F),
                rotL(0.03F, -0.156F, 0.0F, 0.0F),
                rotL(0.04F, -0.352F, 0.0F, 0.0F),
                rotL(0.05F, -0.655F, 0.0F, 0.0F),
                rotL(0.06F, -1.077F, 0.0F, 0.0F),
                rotL(0.07F, -1.626F, 0.0F, 0.0F),
                rotL(0.08F, -2.304F, 0.0F, 0.0F),
                rotL(0.09F, -3.11F, 0.0F, 0.0F),
                rotL(0.1F, -4.04F, 0.0F, 0.0F),
                rotL(0.11F, -5.085F, 0.0F, 0.0F),
                rotL(0.12F, -6.234F, 0.0F, 0.0F),
                rotL(0.13F, -7.473F, 0.0F, 0.0F),
                rotL(0.14F, -8.787F, 0.0F, 0.0F),
                rotL(0.15F, -10.159F, 0.0F, 0.0F),
                rotL(0.16F, -11.569F, 0.0F, 0.0F),
                rotL(0.18F, -14.431F, 0.0F, 0.0F),
                rotL(0.19F, -15.841F, 0.0F, 0.0F),
                rotL(0.2F, -17.213F, 0.0F, 0.0F),
                rotL(0.21F, -18.527F, 0.0F, 0.0F),
                rotL(0.22F, -19.766F, 0.0F, 0.0F),
                rotL(0.23F, -20.915F, 0.0F, 0.0F),
                rotL(0.24F, -21.96F, 0.0F, 0.0F),
                rotL(0.25F, -22.89F, 0.0F, 0.0F),
                rotL(0.26F, -23.696F, 0.0F, 0.0F),
                rotL(0.27F, -24.374F, 0.0F, 0.0F),
                rotL(0.28F, -24.923F, 0.0F, 0.0F),
                rotL(0.29F, -25.345F, 0.0F, 0.0F),
                rotL(0.3F, -25.648F, 0.0F, 0.0F),
                rotL(0.31F, -25.844F, 0.0F, 0.0F),
                rotL(0.32F, -25.952F, 0.0F, 0.0F),
                rotL(0.33F, -25.994F, 0.0F, 0.0F),
                rotL(0.34F, -26.0F, 0.0F, 0.0F),
                rotL(0.35F, -25.94F, 0.0F, 0.0F),
                rotL(0.36F, -25.555F, 0.0F, 0.0F),
                rotL(0.37F, -24.616F, 0.0F, 0.0F),
                rotL(0.38F, -22.988F, 0.0F, 0.0F),
                rotL(0.39F, -20.617F, 0.0F, 0.0F),
                rotL(0.4F, -17.52F, 0.0F, 0.0F),
                rotL(0.41F, -13.771F, 0.0F, 0.0F),
                rotL(0.42F, -9.493F, 0.0F, 0.0F),
                rotL(0.43F, -4.843F, 0.0F, 0.0F),
                rotL(0.45F, 4.843F, 0.0F, 0.0F),
                rotL(0.46F, 9.493F, 0.0F, 0.0F),
                rotL(0.47F, 13.771F, 0.0F, 0.0F),
                rotL(0.48F, 17.52F, 0.0F, 0.0F),
                rotL(0.49F, 20.617F, 0.0F, 0.0F),
                rotL(0.5F, 22.988F, 0.0F, 0.0F),
                rotL(0.51F, 24.616F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, 25.555F, 0.0F, 0.0F),
                rotL(0.53F, 25.94F, 0.0F, 0.0F),
                rotL(0.54F, 26.0F, 0.0F, 0.0F),
                rotL(0.55F, 25.998F, 0.0F, 0.0F),
                rotL(0.56F, 25.985F, 0.0F, 0.0F),
                rotL(0.57F, 25.952F, 0.0F, 0.0F),
                rotL(0.58F, 25.894F, 0.0F, 0.0F),
                rotL(0.59F, 25.806F, 0.0F, 0.0F),
                rotL(0.6F, 25.689F, 0.0F, 0.0F),
                rotL(0.61F, 25.543F, 0.0F, 0.0F),
                rotL(0.62F, 25.37F, 0.0F, 0.0F),
                rotL(0.63F, 25.174F, 0.0F, 0.0F),
                rotL(0.64F, 24.96F, 0.0F, 0.0F),
                rotL(0.65F, 24.733F, 0.0F, 0.0F),
                rotL(0.67F, 24.267F, 0.0F, 0.0F),
                rotL(0.68F, 24.04F, 0.0F, 0.0F),
                rotL(0.69F, 23.826F, 0.0F, 0.0F),
                rotL(0.7F, 23.63F, 0.0F, 0.0F),
                rotL(0.71F, 23.457F, 0.0F, 0.0F),
                rotL(0.72F, 23.311F, 0.0F, 0.0F),
                rotL(0.73F, 23.194F, 0.0F, 0.0F),
                rotL(0.74F, 23.106F, 0.0F, 0.0F),
                rotL(0.75F, 23.048F, 0.0F, 0.0F),
                rotL(0.76F, 23.015F, 0.0F, 0.0F),
                rotL(0.77F, 23.002F, 0.0F, 0.0F),
                rotL(0.79F, 22.997F, 0.0F, 0.0F),
                rotL(0.8F, 22.977F, 0.0F, 0.0F),
                rotL(0.81F, 22.925F, 0.0F, 0.0F),
                rotL(0.82F, 22.829F, 0.0F, 0.0F),
                rotL(0.83F, 22.678F, 0.0F, 0.0F),
                rotL(0.84F, 22.465F, 0.0F, 0.0F),
                rotL(0.85F, 22.184F, 0.0F, 0.0F),
                rotL(0.86F, 21.83F, 0.0F, 0.0F),
                rotL(0.87F, 21.402F, 0.0F, 0.0F),
                rotL(0.88F, 20.899F, 0.0F, 0.0F),
                rotL(0.89F, 20.321F, 0.0F, 0.0F),
                rotL(0.9F, 19.672F, 0.0F, 0.0F),
                rotL(0.91F, 18.954F, 0.0F, 0.0F),
                rotL(0.92F, 18.173F, 0.0F, 0.0F),
                rotL(0.93F, 17.334F, 0.0F, 0.0F),
                rotL(0.94F, 16.443F, 0.0F, 0.0F),
                rotL(0.95F, 15.509F, 0.0F, 0.0F),
                rotL(0.96F, 14.539F, 0.0F, 0.0F),
                rotL(0.97F, 13.541F, 0.0F, 0.0F),
                rotL(0.98F, 12.525F, 0.0F, 0.0F),
                rotL(1.0F, 10.475F, 0.0F, 0.0F),
                rotL(1.01F, 9.459F, 0.0F, 0.0F),
                rotL(1.02F, 8.461F, 0.0F, 0.0F),
                rotL(1.03F, 7.491F, 0.0F, 0.0F),
                rotL(1.04F, 6.557F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.05F, 5.666F, 0.0F, 0.0F),
                rotL(1.06F, 4.827F, 0.0F, 0.0F),
                rotL(1.07F, 4.046F, 0.0F, 0.0F),
                rotL(1.08F, 3.328F, 0.0F, 0.0F),
                rotL(1.09F, 2.679F, 0.0F, 0.0F),
                rotL(1.1F, 2.101F, 0.0F, 0.0F),
                rotL(1.11F, 1.598F, 0.0F, 0.0F),
                rotL(1.12F, 1.17F, 0.0F, 0.0F),
                rotL(1.13F, 0.816F, 0.0F, 0.0F),
                rotL(1.14F, 0.535F, 0.0F, 0.0F),
                rotL(1.15F, 0.322F, 0.0F, 0.0F),
                rotL(1.16F, 0.171F, 0.0F, 0.0F),
                rotL(1.17F, 0.075F, 0.0F, 0.0F),
                rotL(1.18F, 0.023F, 0.0F, 0.0F),
                rotL(1.19F, 0.003F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(116);
            ch_8_p0(kfs);
            ch_8_p1(kfs);
            ch_8_p2(kfs);
            b.addAnimation("jaw_ul_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_9_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, -0.006F, 0.0F, 0.0F),
                rotL(0.02F, -0.048F, 0.0F, 0.0F),
                rotL(0.03F, -0.156F, 0.0F, 0.0F),
                rotL(0.04F, -0.352F, 0.0F, 0.0F),
                rotL(0.05F, -0.655F, 0.0F, 0.0F),
                rotL(0.06F, -1.077F, 0.0F, 0.0F),
                rotL(0.07F, -1.626F, 0.0F, 0.0F),
                rotL(0.08F, -2.304F, 0.0F, 0.0F),
                rotL(0.09F, -3.11F, 0.0F, 0.0F),
                rotL(0.1F, -4.04F, 0.0F, 0.0F),
                rotL(0.11F, -5.085F, 0.0F, 0.0F),
                rotL(0.12F, -6.234F, 0.0F, 0.0F),
                rotL(0.13F, -7.473F, 0.0F, 0.0F),
                rotL(0.14F, -8.787F, 0.0F, 0.0F),
                rotL(0.15F, -10.159F, 0.0F, 0.0F),
                rotL(0.16F, -11.569F, 0.0F, 0.0F),
                rotL(0.18F, -14.431F, 0.0F, 0.0F),
                rotL(0.19F, -15.841F, 0.0F, 0.0F),
                rotL(0.2F, -17.213F, 0.0F, 0.0F),
                rotL(0.21F, -18.527F, 0.0F, 0.0F),
                rotL(0.22F, -19.766F, 0.0F, 0.0F),
                rotL(0.23F, -20.915F, 0.0F, 0.0F),
                rotL(0.24F, -21.96F, 0.0F, 0.0F),
                rotL(0.25F, -22.89F, 0.0F, 0.0F),
                rotL(0.26F, -23.696F, 0.0F, 0.0F),
                rotL(0.27F, -24.374F, 0.0F, 0.0F),
                rotL(0.28F, -24.923F, 0.0F, 0.0F),
                rotL(0.29F, -25.345F, 0.0F, 0.0F),
                rotL(0.3F, -25.648F, 0.0F, 0.0F),
                rotL(0.31F, -25.844F, 0.0F, 0.0F),
                rotL(0.32F, -25.952F, 0.0F, 0.0F),
                rotL(0.33F, -25.994F, 0.0F, 0.0F),
                rotL(0.34F, -26.0F, 0.0F, 0.0F),
                rotL(0.35F, -25.94F, 0.0F, 0.0F),
                rotL(0.36F, -25.555F, 0.0F, 0.0F),
                rotL(0.37F, -24.616F, 0.0F, 0.0F),
                rotL(0.38F, -22.988F, 0.0F, 0.0F),
                rotL(0.39F, -20.617F, 0.0F, 0.0F),
                rotL(0.4F, -17.52F, 0.0F, 0.0F),
                rotL(0.41F, -13.771F, 0.0F, 0.0F),
                rotL(0.42F, -9.493F, 0.0F, 0.0F),
                rotL(0.43F, -4.843F, 0.0F, 0.0F),
                rotL(0.45F, 4.843F, 0.0F, 0.0F),
                rotL(0.46F, 9.493F, 0.0F, 0.0F),
                rotL(0.47F, 13.771F, 0.0F, 0.0F),
                rotL(0.48F, 17.52F, 0.0F, 0.0F),
                rotL(0.49F, 20.617F, 0.0F, 0.0F),
                rotL(0.5F, 22.988F, 0.0F, 0.0F),
                rotL(0.51F, 24.616F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, 25.555F, 0.0F, 0.0F),
                rotL(0.53F, 25.94F, 0.0F, 0.0F),
                rotL(0.54F, 26.0F, 0.0F, 0.0F),
                rotL(0.55F, 25.998F, 0.0F, 0.0F),
                rotL(0.56F, 25.985F, 0.0F, 0.0F),
                rotL(0.57F, 25.952F, 0.0F, 0.0F),
                rotL(0.58F, 25.894F, 0.0F, 0.0F),
                rotL(0.59F, 25.806F, 0.0F, 0.0F),
                rotL(0.6F, 25.689F, 0.0F, 0.0F),
                rotL(0.61F, 25.543F, 0.0F, 0.0F),
                rotL(0.62F, 25.37F, 0.0F, 0.0F),
                rotL(0.63F, 25.174F, 0.0F, 0.0F),
                rotL(0.64F, 24.96F, 0.0F, 0.0F),
                rotL(0.65F, 24.733F, 0.0F, 0.0F),
                rotL(0.67F, 24.267F, 0.0F, 0.0F),
                rotL(0.68F, 24.04F, 0.0F, 0.0F),
                rotL(0.69F, 23.826F, 0.0F, 0.0F),
                rotL(0.7F, 23.63F, 0.0F, 0.0F),
                rotL(0.71F, 23.457F, 0.0F, 0.0F),
                rotL(0.72F, 23.311F, 0.0F, 0.0F),
                rotL(0.73F, 23.194F, 0.0F, 0.0F),
                rotL(0.74F, 23.106F, 0.0F, 0.0F),
                rotL(0.75F, 23.048F, 0.0F, 0.0F),
                rotL(0.76F, 23.015F, 0.0F, 0.0F),
                rotL(0.77F, 23.002F, 0.0F, 0.0F),
                rotL(0.79F, 22.997F, 0.0F, 0.0F),
                rotL(0.8F, 22.977F, 0.0F, 0.0F),
                rotL(0.81F, 22.925F, 0.0F, 0.0F),
                rotL(0.82F, 22.829F, 0.0F, 0.0F),
                rotL(0.83F, 22.678F, 0.0F, 0.0F),
                rotL(0.84F, 22.465F, 0.0F, 0.0F),
                rotL(0.85F, 22.184F, 0.0F, 0.0F),
                rotL(0.86F, 21.83F, 0.0F, 0.0F),
                rotL(0.87F, 21.402F, 0.0F, 0.0F),
                rotL(0.88F, 20.899F, 0.0F, 0.0F),
                rotL(0.89F, 20.321F, 0.0F, 0.0F),
                rotL(0.9F, 19.672F, 0.0F, 0.0F),
                rotL(0.91F, 18.954F, 0.0F, 0.0F),
                rotL(0.92F, 18.173F, 0.0F, 0.0F),
                rotL(0.93F, 17.334F, 0.0F, 0.0F),
                rotL(0.94F, 16.443F, 0.0F, 0.0F),
                rotL(0.95F, 15.509F, 0.0F, 0.0F),
                rotL(0.96F, 14.539F, 0.0F, 0.0F),
                rotL(0.97F, 13.541F, 0.0F, 0.0F),
                rotL(0.98F, 12.525F, 0.0F, 0.0F),
                rotL(1.0F, 10.475F, 0.0F, 0.0F),
                rotL(1.01F, 9.459F, 0.0F, 0.0F),
                rotL(1.02F, 8.461F, 0.0F, 0.0F),
                rotL(1.03F, 7.491F, 0.0F, 0.0F),
                rotL(1.04F, 6.557F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.05F, 5.666F, 0.0F, 0.0F),
                rotL(1.06F, 4.827F, 0.0F, 0.0F),
                rotL(1.07F, 4.046F, 0.0F, 0.0F),
                rotL(1.08F, 3.328F, 0.0F, 0.0F),
                rotL(1.09F, 2.679F, 0.0F, 0.0F),
                rotL(1.1F, 2.101F, 0.0F, 0.0F),
                rotL(1.11F, 1.598F, 0.0F, 0.0F),
                rotL(1.12F, 1.17F, 0.0F, 0.0F),
                rotL(1.13F, 0.816F, 0.0F, 0.0F),
                rotL(1.14F, 0.535F, 0.0F, 0.0F),
                rotL(1.15F, 0.322F, 0.0F, 0.0F),
                rotL(1.16F, 0.171F, 0.0F, 0.0F),
                rotL(1.17F, 0.075F, 0.0F, 0.0F),
                rotL(1.18F, 0.023F, 0.0F, 0.0F),
                rotL(1.19F, 0.003F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(116);
            ch_9_p0(kfs);
            ch_9_p1(kfs);
            ch_9_p2(kfs);
            b.addAnimation("jaw_ur_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_10_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, -0.006F, 0.0F, 0.0F),
                rotL(0.02F, -0.048F, 0.0F, 0.0F),
                rotL(0.03F, -0.156F, 0.0F, 0.0F),
                rotL(0.04F, -0.352F, 0.0F, 0.0F),
                rotL(0.05F, -0.655F, 0.0F, 0.0F),
                rotL(0.06F, -1.077F, 0.0F, 0.0F),
                rotL(0.07F, -1.626F, 0.0F, 0.0F),
                rotL(0.08F, -2.304F, 0.0F, 0.0F),
                rotL(0.09F, -3.11F, 0.0F, 0.0F),
                rotL(0.1F, -4.04F, 0.0F, 0.0F),
                rotL(0.11F, -5.085F, 0.0F, 0.0F),
                rotL(0.12F, -6.234F, 0.0F, 0.0F),
                rotL(0.13F, -7.473F, 0.0F, 0.0F),
                rotL(0.14F, -8.787F, 0.0F, 0.0F),
                rotL(0.15F, -10.159F, 0.0F, 0.0F),
                rotL(0.16F, -11.569F, 0.0F, 0.0F),
                rotL(0.18F, -14.431F, 0.0F, 0.0F),
                rotL(0.19F, -15.841F, 0.0F, 0.0F),
                rotL(0.2F, -17.213F, 0.0F, 0.0F),
                rotL(0.21F, -18.527F, 0.0F, 0.0F),
                rotL(0.22F, -19.766F, 0.0F, 0.0F),
                rotL(0.23F, -20.915F, 0.0F, 0.0F),
                rotL(0.24F, -21.96F, 0.0F, 0.0F),
                rotL(0.25F, -22.89F, 0.0F, 0.0F),
                rotL(0.26F, -23.696F, 0.0F, 0.0F),
                rotL(0.27F, -24.374F, 0.0F, 0.0F),
                rotL(0.28F, -24.923F, 0.0F, 0.0F),
                rotL(0.29F, -25.345F, 0.0F, 0.0F),
                rotL(0.3F, -25.648F, 0.0F, 0.0F),
                rotL(0.31F, -25.844F, 0.0F, 0.0F),
                rotL(0.32F, -25.952F, 0.0F, 0.0F),
                rotL(0.33F, -25.994F, 0.0F, 0.0F),
                rotL(0.34F, -26.0F, 0.0F, 0.0F),
                rotL(0.35F, -25.94F, 0.0F, 0.0F),
                rotL(0.36F, -25.555F, 0.0F, 0.0F),
                rotL(0.37F, -24.616F, 0.0F, 0.0F),
                rotL(0.38F, -22.988F, 0.0F, 0.0F),
                rotL(0.39F, -20.617F, 0.0F, 0.0F),
                rotL(0.4F, -17.52F, 0.0F, 0.0F),
                rotL(0.41F, -13.771F, 0.0F, 0.0F),
                rotL(0.42F, -9.493F, 0.0F, 0.0F),
                rotL(0.43F, -4.843F, 0.0F, 0.0F),
                rotL(0.45F, 4.843F, 0.0F, 0.0F),
                rotL(0.46F, 9.493F, 0.0F, 0.0F),
                rotL(0.47F, 13.771F, 0.0F, 0.0F),
                rotL(0.48F, 17.52F, 0.0F, 0.0F),
                rotL(0.49F, 20.617F, 0.0F, 0.0F),
                rotL(0.5F, 22.988F, 0.0F, 0.0F),
                rotL(0.51F, 24.616F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, 25.555F, 0.0F, 0.0F),
                rotL(0.53F, 25.94F, 0.0F, 0.0F),
                rotL(0.54F, 26.0F, 0.0F, 0.0F),
                rotL(0.55F, 25.998F, 0.0F, 0.0F),
                rotL(0.56F, 25.985F, 0.0F, 0.0F),
                rotL(0.57F, 25.952F, 0.0F, 0.0F),
                rotL(0.58F, 25.894F, 0.0F, 0.0F),
                rotL(0.59F, 25.806F, 0.0F, 0.0F),
                rotL(0.6F, 25.689F, 0.0F, 0.0F),
                rotL(0.61F, 25.543F, 0.0F, 0.0F),
                rotL(0.62F, 25.37F, 0.0F, 0.0F),
                rotL(0.63F, 25.174F, 0.0F, 0.0F),
                rotL(0.64F, 24.96F, 0.0F, 0.0F),
                rotL(0.65F, 24.733F, 0.0F, 0.0F),
                rotL(0.67F, 24.267F, 0.0F, 0.0F),
                rotL(0.68F, 24.04F, 0.0F, 0.0F),
                rotL(0.69F, 23.826F, 0.0F, 0.0F),
                rotL(0.7F, 23.63F, 0.0F, 0.0F),
                rotL(0.71F, 23.457F, 0.0F, 0.0F),
                rotL(0.72F, 23.311F, 0.0F, 0.0F),
                rotL(0.73F, 23.194F, 0.0F, 0.0F),
                rotL(0.74F, 23.106F, 0.0F, 0.0F),
                rotL(0.75F, 23.048F, 0.0F, 0.0F),
                rotL(0.76F, 23.015F, 0.0F, 0.0F),
                rotL(0.77F, 23.002F, 0.0F, 0.0F),
                rotL(0.79F, 22.997F, 0.0F, 0.0F),
                rotL(0.8F, 22.977F, 0.0F, 0.0F),
                rotL(0.81F, 22.925F, 0.0F, 0.0F),
                rotL(0.82F, 22.829F, 0.0F, 0.0F),
                rotL(0.83F, 22.678F, 0.0F, 0.0F),
                rotL(0.84F, 22.465F, 0.0F, 0.0F),
                rotL(0.85F, 22.184F, 0.0F, 0.0F),
                rotL(0.86F, 21.83F, 0.0F, 0.0F),
                rotL(0.87F, 21.402F, 0.0F, 0.0F),
                rotL(0.88F, 20.899F, 0.0F, 0.0F),
                rotL(0.89F, 20.321F, 0.0F, 0.0F),
                rotL(0.9F, 19.672F, 0.0F, 0.0F),
                rotL(0.91F, 18.954F, 0.0F, 0.0F),
                rotL(0.92F, 18.173F, 0.0F, 0.0F),
                rotL(0.93F, 17.334F, 0.0F, 0.0F),
                rotL(0.94F, 16.443F, 0.0F, 0.0F),
                rotL(0.95F, 15.509F, 0.0F, 0.0F),
                rotL(0.96F, 14.539F, 0.0F, 0.0F),
                rotL(0.97F, 13.541F, 0.0F, 0.0F),
                rotL(0.98F, 12.525F, 0.0F, 0.0F),
                rotL(1.0F, 10.475F, 0.0F, 0.0F),
                rotL(1.01F, 9.459F, 0.0F, 0.0F),
                rotL(1.02F, 8.461F, 0.0F, 0.0F),
                rotL(1.03F, 7.491F, 0.0F, 0.0F),
                rotL(1.04F, 6.557F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.05F, 5.666F, 0.0F, 0.0F),
                rotL(1.06F, 4.827F, 0.0F, 0.0F),
                rotL(1.07F, 4.046F, 0.0F, 0.0F),
                rotL(1.08F, 3.328F, 0.0F, 0.0F),
                rotL(1.09F, 2.679F, 0.0F, 0.0F),
                rotL(1.1F, 2.101F, 0.0F, 0.0F),
                rotL(1.11F, 1.598F, 0.0F, 0.0F),
                rotL(1.12F, 1.17F, 0.0F, 0.0F),
                rotL(1.13F, 0.816F, 0.0F, 0.0F),
                rotL(1.14F, 0.535F, 0.0F, 0.0F),
                rotL(1.15F, 0.322F, 0.0F, 0.0F),
                rotL(1.16F, 0.171F, 0.0F, 0.0F),
                rotL(1.17F, 0.075F, 0.0F, 0.0F),
                rotL(1.18F, 0.023F, 0.0F, 0.0F),
                rotL(1.19F, 0.003F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(116);
            ch_10_p0(kfs);
            ch_10_p1(kfs);
            ch_10_p2(kfs);
            b.addAnimation("jaw_dl_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_11_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, -0.006F, 0.0F, 0.0F),
                rotL(0.02F, -0.048F, 0.0F, 0.0F),
                rotL(0.03F, -0.156F, 0.0F, 0.0F),
                rotL(0.04F, -0.352F, 0.0F, 0.0F),
                rotL(0.05F, -0.655F, 0.0F, 0.0F),
                rotL(0.06F, -1.077F, 0.0F, 0.0F),
                rotL(0.07F, -1.626F, 0.0F, 0.0F),
                rotL(0.08F, -2.304F, 0.0F, 0.0F),
                rotL(0.09F, -3.11F, 0.0F, 0.0F),
                rotL(0.1F, -4.04F, 0.0F, 0.0F),
                rotL(0.11F, -5.085F, 0.0F, 0.0F),
                rotL(0.12F, -6.234F, 0.0F, 0.0F),
                rotL(0.13F, -7.473F, 0.0F, 0.0F),
                rotL(0.14F, -8.787F, 0.0F, 0.0F),
                rotL(0.15F, -10.159F, 0.0F, 0.0F),
                rotL(0.16F, -11.569F, 0.0F, 0.0F),
                rotL(0.18F, -14.431F, 0.0F, 0.0F),
                rotL(0.19F, -15.841F, 0.0F, 0.0F),
                rotL(0.2F, -17.213F, 0.0F, 0.0F),
                rotL(0.21F, -18.527F, 0.0F, 0.0F),
                rotL(0.22F, -19.766F, 0.0F, 0.0F),
                rotL(0.23F, -20.915F, 0.0F, 0.0F),
                rotL(0.24F, -21.96F, 0.0F, 0.0F),
                rotL(0.25F, -22.89F, 0.0F, 0.0F),
                rotL(0.26F, -23.696F, 0.0F, 0.0F),
                rotL(0.27F, -24.374F, 0.0F, 0.0F),
                rotL(0.28F, -24.923F, 0.0F, 0.0F),
                rotL(0.29F, -25.345F, 0.0F, 0.0F),
                rotL(0.3F, -25.648F, 0.0F, 0.0F),
                rotL(0.31F, -25.844F, 0.0F, 0.0F),
                rotL(0.32F, -25.952F, 0.0F, 0.0F),
                rotL(0.33F, -25.994F, 0.0F, 0.0F),
                rotL(0.34F, -26.0F, 0.0F, 0.0F),
                rotL(0.35F, -25.94F, 0.0F, 0.0F),
                rotL(0.36F, -25.555F, 0.0F, 0.0F),
                rotL(0.37F, -24.616F, 0.0F, 0.0F),
                rotL(0.38F, -22.988F, 0.0F, 0.0F),
                rotL(0.39F, -20.617F, 0.0F, 0.0F),
                rotL(0.4F, -17.52F, 0.0F, 0.0F),
                rotL(0.41F, -13.771F, 0.0F, 0.0F),
                rotL(0.42F, -9.493F, 0.0F, 0.0F),
                rotL(0.43F, -4.843F, 0.0F, 0.0F),
                rotL(0.45F, 4.843F, 0.0F, 0.0F),
                rotL(0.46F, 9.493F, 0.0F, 0.0F),
                rotL(0.47F, 13.771F, 0.0F, 0.0F),
                rotL(0.48F, 17.52F, 0.0F, 0.0F),
                rotL(0.49F, 20.617F, 0.0F, 0.0F),
                rotL(0.5F, 22.988F, 0.0F, 0.0F),
                rotL(0.51F, 24.616F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, 25.555F, 0.0F, 0.0F),
                rotL(0.53F, 25.94F, 0.0F, 0.0F),
                rotL(0.54F, 26.0F, 0.0F, 0.0F),
                rotL(0.55F, 25.998F, 0.0F, 0.0F),
                rotL(0.56F, 25.985F, 0.0F, 0.0F),
                rotL(0.57F, 25.952F, 0.0F, 0.0F),
                rotL(0.58F, 25.894F, 0.0F, 0.0F),
                rotL(0.59F, 25.806F, 0.0F, 0.0F),
                rotL(0.6F, 25.689F, 0.0F, 0.0F),
                rotL(0.61F, 25.543F, 0.0F, 0.0F),
                rotL(0.62F, 25.37F, 0.0F, 0.0F),
                rotL(0.63F, 25.174F, 0.0F, 0.0F),
                rotL(0.64F, 24.96F, 0.0F, 0.0F),
                rotL(0.65F, 24.733F, 0.0F, 0.0F),
                rotL(0.67F, 24.267F, 0.0F, 0.0F),
                rotL(0.68F, 24.04F, 0.0F, 0.0F),
                rotL(0.69F, 23.826F, 0.0F, 0.0F),
                rotL(0.7F, 23.63F, 0.0F, 0.0F),
                rotL(0.71F, 23.457F, 0.0F, 0.0F),
                rotL(0.72F, 23.311F, 0.0F, 0.0F),
                rotL(0.73F, 23.194F, 0.0F, 0.0F),
                rotL(0.74F, 23.106F, 0.0F, 0.0F),
                rotL(0.75F, 23.048F, 0.0F, 0.0F),
                rotL(0.76F, 23.015F, 0.0F, 0.0F),
                rotL(0.77F, 23.002F, 0.0F, 0.0F),
                rotL(0.79F, 22.997F, 0.0F, 0.0F),
                rotL(0.8F, 22.977F, 0.0F, 0.0F),
                rotL(0.81F, 22.925F, 0.0F, 0.0F),
                rotL(0.82F, 22.829F, 0.0F, 0.0F),
                rotL(0.83F, 22.678F, 0.0F, 0.0F),
                rotL(0.84F, 22.465F, 0.0F, 0.0F),
                rotL(0.85F, 22.184F, 0.0F, 0.0F),
                rotL(0.86F, 21.83F, 0.0F, 0.0F),
                rotL(0.87F, 21.402F, 0.0F, 0.0F),
                rotL(0.88F, 20.899F, 0.0F, 0.0F),
                rotL(0.89F, 20.321F, 0.0F, 0.0F),
                rotL(0.9F, 19.672F, 0.0F, 0.0F),
                rotL(0.91F, 18.954F, 0.0F, 0.0F),
                rotL(0.92F, 18.173F, 0.0F, 0.0F),
                rotL(0.93F, 17.334F, 0.0F, 0.0F),
                rotL(0.94F, 16.443F, 0.0F, 0.0F),
                rotL(0.95F, 15.509F, 0.0F, 0.0F),
                rotL(0.96F, 14.539F, 0.0F, 0.0F),
                rotL(0.97F, 13.541F, 0.0F, 0.0F),
                rotL(0.98F, 12.525F, 0.0F, 0.0F),
                rotL(1.0F, 10.475F, 0.0F, 0.0F),
                rotL(1.01F, 9.459F, 0.0F, 0.0F),
                rotL(1.02F, 8.461F, 0.0F, 0.0F),
                rotL(1.03F, 7.491F, 0.0F, 0.0F),
                rotL(1.04F, 6.557F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.05F, 5.666F, 0.0F, 0.0F),
                rotL(1.06F, 4.827F, 0.0F, 0.0F),
                rotL(1.07F, 4.046F, 0.0F, 0.0F),
                rotL(1.08F, 3.328F, 0.0F, 0.0F),
                rotL(1.09F, 2.679F, 0.0F, 0.0F),
                rotL(1.1F, 2.101F, 0.0F, 0.0F),
                rotL(1.11F, 1.598F, 0.0F, 0.0F),
                rotL(1.12F, 1.17F, 0.0F, 0.0F),
                rotL(1.13F, 0.816F, 0.0F, 0.0F),
                rotL(1.14F, 0.535F, 0.0F, 0.0F),
                rotL(1.15F, 0.322F, 0.0F, 0.0F),
                rotL(1.16F, 0.171F, 0.0F, 0.0F),
                rotL(1.17F, 0.075F, 0.0F, 0.0F),
                rotL(1.18F, 0.023F, 0.0F, 0.0F),
                rotL(1.19F, 0.003F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(116);
            ch_11_p0(kfs);
            ch_11_p1(kfs);
            ch_11_p2(kfs);
            b.addAnimation("jaw_dr_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_12_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.003F, -0.002F, 0.0F),
                rotL(0.02F, 0.022F, -0.015F, 0.0F),
                rotL(0.03F, 0.072F, -0.048F, 0.0F),
                rotL(0.04F, 0.163F, -0.108F, 0.0F),
                rotL(0.05F, 0.302F, -0.202F, 0.0F),
                rotL(0.06F, 0.497F, -0.331F, 0.0F),
                rotL(0.07F, 0.75F, -0.5F, 0.0F),
                rotL(0.08F, 1.063F, -0.709F, 0.0F),
                rotL(0.09F, 1.436F, -0.957F, 0.0F),
                rotL(0.1F, 1.865F, -1.243F, 0.0F),
                rotL(0.11F, 2.347F, -1.565F, 0.0F),
                rotL(0.12F, 2.877F, -1.918F, 0.0F),
                rotL(0.13F, 3.449F, -2.299F, 0.0F),
                rotL(0.14F, 4.056F, -2.704F, 0.0F),
                rotL(0.15F, 4.689F, -3.126F, 0.0F),
                rotL(0.16F, 5.34F, -3.56F, 0.0F),
                rotL(0.18F, 6.66F, -4.44F, 0.0F),
                rotL(0.19F, 7.311F, -4.874F, 0.0F),
                rotL(0.2F, 7.944F, -5.296F, 0.0F),
                rotL(0.21F, 8.551F, -5.701F, 0.0F),
                rotL(0.22F, 9.123F, -6.082F, 0.0F),
                rotL(0.23F, 9.653F, -6.435F, 0.0F),
                rotL(0.24F, 10.135F, -6.757F, 0.0F),
                rotL(0.25F, 10.564F, -7.043F, 0.0F),
                rotL(0.26F, 10.937F, -7.291F, 0.0F),
                rotL(0.27F, 11.25F, -7.5F, 0.0F),
                rotL(0.28F, 11.503F, -7.669F, 0.0F),
                rotL(0.29F, 11.698F, -7.798F, 0.0F),
                rotL(0.3F, 11.837F, -7.892F, 0.0F),
                rotL(0.31F, 11.928F, -7.952F, 0.0F),
                rotL(0.32F, 11.978F, -7.985F, 0.0F),
                rotL(0.33F, 11.997F, -7.998F, 0.0F),
                rotL(0.34F, 12.0F, -8.0F, 0.0F),
                rotL(0.35F, 12.005F, -7.979F, 0.0F),
                rotL(0.36F, 12.034F, -7.846F, 0.0F),
                rotL(0.37F, 12.106F, -7.521F, 0.0F),
                rotL(0.38F, 12.232F, -6.957F, 0.0F),
                rotL(0.39F, 12.414F, -6.137F, 0.0F),
                rotL(0.4F, 12.652F, -5.065F, 0.0F),
                rotL(0.41F, 12.941F, -3.767F, 0.0F),
                rotL(0.42F, 13.27F, -2.286F, 0.0F),
                rotL(0.43F, 13.627F, -0.676F, 0.0F),
                rotL(0.45F, 14.373F, 2.676F, 0.0F),
                rotL(0.46F, 14.73F, 4.286F, 0.0F),
                rotL(0.47F, 15.059F, 5.767F, 0.0F),
                rotL(0.48F, 15.348F, 7.065F, 0.0F),
                rotL(0.49F, 15.586F, 8.137F, 0.0F),
                rotL(0.5F, 15.768F, 8.957F, 0.0F),
                rotL(0.51F, 15.894F, 9.521F, 0.0F)
            ));
        }
        private static void ch_12_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, 15.966F, 9.846F, 0.0F),
                rotL(0.53F, 15.995F, 9.979F, 0.0F),
                rotL(0.54F, 16.0F, 10.0F, 0.0F),
                rotL(0.55F, 15.995F, 9.989F, 0.0F),
                rotL(0.56F, 15.959F, 9.919F, 0.0F),
                rotL(0.57F, 15.872F, 9.743F, 0.0F),
                rotL(0.58F, 15.716F, 9.432F, 0.0F),
                rotL(0.59F, 15.484F, 8.968F, 0.0F),
                rotL(0.6F, 15.172F, 8.344F, 0.0F),
                rotL(0.61F, 14.782F, 7.564F, 0.0F),
                rotL(0.62F, 14.321F, 6.642F, 0.0F),
                rotL(0.63F, 13.798F, 5.597F, 0.0F),
                rotL(0.64F, 13.227F, 4.454F, 0.0F),
                rotL(0.65F, 12.622F, 3.244F, 0.0F),
                rotL(0.67F, 11.378F, 0.756F, 0.0F),
                rotL(0.68F, 10.773F, -0.454F, 0.0F),
                rotL(0.69F, 10.202F, -1.597F, 0.0F),
                rotL(0.7F, 9.679F, -2.642F, 0.0F),
                rotL(0.71F, 9.218F, -3.564F, 0.0F),
                rotL(0.72F, 8.828F, -4.344F, 0.0F),
                rotL(0.73F, 8.516F, -4.968F, 0.0F),
                rotL(0.74F, 8.284F, -5.432F, 0.0F),
                rotL(0.75F, 8.128F, -5.743F, 0.0F),
                rotL(0.76F, 8.041F, -5.919F, 0.0F),
                rotL(0.77F, 8.005F, -5.989F, 0.0F),
                rotL(0.78F, 8.0F, -6.0F, 0.0F),
                rotL(0.79F, 7.999F, -5.999F, 0.0F),
                rotL(0.8F, 7.992F, -5.994F, 0.0F),
                rotL(0.81F, 7.974F, -5.98F, 0.0F),
                rotL(0.82F, 7.94F, -5.955F, 0.0F),
                rotL(0.83F, 7.888F, -5.916F, 0.0F),
                rotL(0.84F, 7.814F, -5.86F, 0.0F),
                rotL(0.85F, 7.716F, -5.787F, 0.0F),
                rotL(0.86F, 7.593F, -5.695F, 0.0F),
                rotL(0.87F, 7.444F, -5.583F, 0.0F),
                rotL(0.88F, 7.269F, -5.452F, 0.0F),
                rotL(0.89F, 7.068F, -5.301F, 0.0F),
                rotL(0.9F, 6.842F, -5.132F, 0.0F),
                rotL(0.91F, 6.593F, -4.945F, 0.0F),
                rotL(0.92F, 6.321F, -4.741F, 0.0F),
                rotL(0.93F, 6.029F, -4.522F, 0.0F),
                rotL(0.94F, 5.719F, -4.29F, 0.0F),
                rotL(0.95F, 5.394F, -4.046F, 0.0F),
                rotL(0.96F, 5.057F, -3.793F, 0.0F),
                rotL(0.97F, 4.71F, -3.532F, 0.0F),
                rotL(1.01F, 3.29F, -2.468F, 0.0F),
                rotL(1.02F, 2.943F, -2.207F, 0.0F),
                rotL(1.03F, 2.606F, -1.954F, 0.0F),
                rotL(1.04F, 2.281F, -1.71F, 0.0F),
                rotL(1.05F, 1.971F, -1.478F, 0.0F)
            ));
        }
        private static void ch_12_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.06F, 1.679F, -1.259F, 0.0F),
                rotL(1.07F, 1.407F, -1.055F, 0.0F),
                rotL(1.08F, 1.158F, -0.868F, 0.0F),
                rotL(1.09F, 0.932F, -0.699F, 0.0F),
                rotL(1.1F, 0.731F, -0.548F, 0.0F),
                rotL(1.11F, 0.556F, -0.417F, 0.0F),
                rotL(1.12F, 0.407F, -0.305F, 0.0F),
                rotL(1.13F, 0.284F, -0.213F, 0.0F),
                rotL(1.14F, 0.186F, -0.14F, 0.0F),
                rotL(1.15F, 0.112F, -0.084F, 0.0F),
                rotL(1.16F, 0.06F, -0.045F, 0.0F),
                rotL(1.17F, 0.026F, -0.02F, 0.0F),
                rotL(1.18F, 0.008F, -0.006F, 0.0F),
                rotL(1.19F, 0.001F, -0.001F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_12(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(115);
            ch_12_p0(kfs);
            ch_12_p1(kfs);
            ch_12_p2(kfs);
            b.addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_13_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.001F, -0.003F, 0.0F),
                rotL(0.02F, 0.011F, -0.022F, 0.0F),
                rotL(0.03F, 0.036F, -0.072F, 0.0F),
                rotL(0.04F, 0.081F, -0.163F, 0.0F),
                rotL(0.05F, 0.151F, -0.302F, 0.0F),
                rotL(0.06F, 0.249F, -0.497F, 0.0F),
                rotL(0.07F, 0.375F, -0.75F, 0.0F),
                rotL(0.08F, 0.532F, -1.063F, 0.0F),
                rotL(0.09F, 0.718F, -1.436F, 0.0F),
                rotL(0.1F, 0.932F, -1.865F, 0.0F),
                rotL(0.11F, 1.173F, -2.347F, 0.0F),
                rotL(0.12F, 1.439F, -2.877F, 0.0F),
                rotL(0.13F, 1.725F, -3.449F, 0.0F),
                rotL(0.14F, 2.028F, -4.056F, 0.0F),
                rotL(0.15F, 2.344F, -4.689F, 0.0F),
                rotL(0.16F, 2.67F, -5.34F, 0.0F),
                rotL(0.18F, 3.33F, -6.66F, 0.0F),
                rotL(0.19F, 3.656F, -7.311F, 0.0F),
                rotL(0.2F, 3.972F, -7.944F, 0.0F),
                rotL(0.21F, 4.275F, -8.551F, 0.0F),
                rotL(0.22F, 4.561F, -9.123F, 0.0F),
                rotL(0.23F, 4.827F, -9.653F, 0.0F),
                rotL(0.24F, 5.068F, -10.135F, 0.0F),
                rotL(0.25F, 5.282F, -10.564F, 0.0F),
                rotL(0.26F, 5.468F, -10.937F, 0.0F),
                rotL(0.27F, 5.625F, -11.25F, 0.0F),
                rotL(0.28F, 5.751F, -11.503F, 0.0F),
                rotL(0.29F, 5.849F, -11.698F, 0.0F),
                rotL(0.3F, 5.919F, -11.837F, 0.0F),
                rotL(0.31F, 5.964F, -11.928F, 0.0F),
                rotL(0.32F, 5.989F, -11.978F, 0.0F),
                rotL(0.33F, 5.999F, -11.997F, 0.0F),
                rotL(0.34F, 6.0F, -12.0F, 0.0F),
                rotL(0.35F, 6.0F, -11.972F, 0.0F),
                rotL(0.36F, 6.0F, -11.795F, 0.0F),
                rotL(0.37F, 6.0F, -11.361F, 0.0F),
                rotL(0.38F, 6.0F, -10.61F, 0.0F),
                rotL(0.39F, 6.0F, -9.516F, 0.0F),
                rotL(0.4F, 6.0F, -8.086F, 0.0F),
                rotL(0.41F, 6.0F, -6.356F, 0.0F),
                rotL(0.42F, 6.0F, -4.381F, 0.0F),
                rotL(0.43F, 6.0F, -2.235F, 0.0F),
                rotL(0.45F, 6.0F, 2.235F, 0.0F),
                rotL(0.46F, 6.0F, 4.381F, 0.0F),
                rotL(0.47F, 6.0F, 6.356F, 0.0F),
                rotL(0.48F, 6.0F, 8.086F, 0.0F),
                rotL(0.49F, 6.0F, 9.516F, 0.0F),
                rotL(0.5F, 6.0F, 10.61F, 0.0F),
                rotL(0.51F, 6.0F, 11.361F, 0.0F)
            ));
        }
        private static void ch_13_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, 6.0F, 11.795F, 0.0F),
                rotL(0.53F, 6.0F, 11.972F, 0.0F),
                rotL(0.54F, 6.0F, 12.0F, 0.0F),
                rotL(0.55F, 5.999F, 11.986F, 0.0F),
                rotL(0.56F, 5.99F, 11.898F, 0.0F),
                rotL(0.57F, 5.968F, 11.679F, 0.0F),
                rotL(0.58F, 5.929F, 11.29F, 0.0F),
                rotL(0.59F, 5.871F, 10.71F, 0.0F),
                rotL(0.6F, 5.793F, 9.93F, 0.0F),
                rotL(0.61F, 5.696F, 8.955F, 0.0F),
                rotL(0.62F, 5.58F, 7.802F, 0.0F),
                rotL(0.63F, 5.45F, 6.496F, 0.0F),
                rotL(0.64F, 5.307F, 5.068F, 0.0F),
                rotL(0.65F, 5.156F, 3.555F, 0.0F),
                rotL(0.67F, 4.844F, 0.445F, 0.0F),
                rotL(0.68F, 4.693F, -1.068F, 0.0F),
                rotL(0.69F, 4.55F, -2.496F, 0.0F),
                rotL(0.7F, 4.42F, -3.802F, 0.0F),
                rotL(0.71F, 4.304F, -4.955F, 0.0F),
                rotL(0.72F, 4.207F, -5.93F, 0.0F),
                rotL(0.73F, 4.129F, -6.71F, 0.0F),
                rotL(0.74F, 4.071F, -7.29F, 0.0F),
                rotL(0.75F, 4.032F, -7.679F, 0.0F),
                rotL(0.76F, 4.01F, -7.898F, 0.0F),
                rotL(0.77F, 4.001F, -7.986F, 0.0F),
                rotL(0.78F, 4.0F, -8.0F, 0.0F),
                rotL(0.79F, 3.999F, -7.999F, 0.0F),
                rotL(0.8F, 3.996F, -7.992F, 0.0F),
                rotL(0.81F, 3.987F, -7.974F, 0.0F),
                rotL(0.82F, 3.97F, -7.94F, 0.0F),
                rotL(0.83F, 3.944F, -7.888F, 0.0F),
                rotL(0.84F, 3.907F, -7.814F, 0.0F),
                rotL(0.85F, 3.858F, -7.716F, 0.0F),
                rotL(0.86F, 3.797F, -7.593F, 0.0F),
                rotL(0.87F, 3.722F, -7.444F, 0.0F),
                rotL(0.88F, 3.635F, -7.269F, 0.0F),
                rotL(0.89F, 3.534F, -7.068F, 0.0F),
                rotL(0.9F, 3.421F, -6.842F, 0.0F),
                rotL(0.91F, 3.296F, -6.593F, 0.0F),
                rotL(0.92F, 3.16F, -6.321F, 0.0F),
                rotL(0.93F, 3.015F, -6.029F, 0.0F),
                rotL(0.94F, 2.86F, -5.719F, 0.0F),
                rotL(0.95F, 2.697F, -5.394F, 0.0F),
                rotL(0.96F, 2.528F, -5.057F, 0.0F),
                rotL(0.97F, 2.355F, -4.71F, 0.0F),
                rotL(1.01F, 1.645F, -3.29F, 0.0F),
                rotL(1.02F, 1.472F, -2.943F, 0.0F),
                rotL(1.03F, 1.303F, -2.606F, 0.0F),
                rotL(1.04F, 1.14F, -2.281F, 0.0F),
                rotL(1.05F, 0.985F, -1.971F, 0.0F)
            ));
        }
        private static void ch_13_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.06F, 0.84F, -1.679F, 0.0F),
                rotL(1.07F, 0.704F, -1.407F, 0.0F),
                rotL(1.08F, 0.579F, -1.158F, 0.0F),
                rotL(1.09F, 0.466F, -0.932F, 0.0F),
                rotL(1.1F, 0.365F, -0.731F, 0.0F),
                rotL(1.11F, 0.278F, -0.556F, 0.0F),
                rotL(1.12F, 0.203F, -0.407F, 0.0F),
                rotL(1.13F, 0.142F, -0.284F, 0.0F),
                rotL(1.14F, 0.093F, -0.186F, 0.0F),
                rotL(1.15F, 0.056F, -0.112F, 0.0F),
                rotL(1.16F, 0.03F, -0.06F, 0.0F),
                rotL(1.17F, 0.013F, -0.026F, 0.0F),
                rotL(1.18F, 0.004F, -0.008F, 0.0F),
                rotL(1.19F, 0.001F, -0.001F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_13(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(115);
            ch_13_p0(kfs);
            ch_13_p1(kfs);
            ch_13_p2(kfs);
            b.addAnimation("tail_2_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_14_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.001F, -0.003F, 0.0F),
                rotL(0.02F, 0.007F, -0.026F, 0.0F),
                rotL(0.03F, 0.024F, -0.084F, 0.0F),
                rotL(0.04F, 0.054F, -0.19F, 0.0F),
                rotL(0.05F, 0.101F, -0.353F, 0.0F),
                rotL(0.06F, 0.166F, -0.58F, 0.0F),
                rotL(0.07F, 0.25F, -0.876F, 0.0F),
                rotL(0.08F, 0.354F, -1.241F, 0.0F),
                rotL(0.09F, 0.479F, -1.675F, 0.0F),
                rotL(0.1F, 0.622F, -2.175F, 0.0F),
                rotL(0.11F, 0.782F, -2.738F, 0.0F),
                rotL(0.12F, 0.959F, -3.357F, 0.0F),
                rotL(0.13F, 1.15F, -4.024F, 0.0F),
                rotL(0.14F, 1.352F, -4.731F, 0.0F),
                rotL(0.15F, 1.563F, -5.47F, 0.0F),
                rotL(0.16F, 1.78F, -6.23F, 0.0F),
                rotL(0.18F, 2.22F, -7.77F, 0.0F),
                rotL(0.19F, 2.437F, -8.53F, 0.0F),
                rotL(0.2F, 2.648F, -9.269F, 0.0F),
                rotL(0.21F, 2.85F, -9.976F, 0.0F),
                rotL(0.22F, 3.041F, -10.643F, 0.0F),
                rotL(0.23F, 3.218F, -11.262F, 0.0F),
                rotL(0.24F, 3.378F, -11.825F, 0.0F),
                rotL(0.25F, 3.521F, -12.325F, 0.0F),
                rotL(0.26F, 3.646F, -12.759F, 0.0F),
                rotL(0.27F, 3.75F, -13.124F, 0.0F),
                rotL(0.28F, 3.834F, -13.42F, 0.0F),
                rotL(0.29F, 3.899F, -13.647F, 0.0F),
                rotL(0.3F, 3.946F, -13.81F, 0.0F),
                rotL(0.31F, 3.976F, -13.916F, 0.0F),
                rotL(0.32F, 3.993F, -13.974F, 0.0F),
                rotL(0.33F, 3.999F, -13.997F, 0.0F),
                rotL(0.34F, 4.0F, -14.0F, 0.0F),
                rotL(0.35F, 3.998F, -13.968F, 0.0F),
                rotL(0.36F, 3.983F, -13.76F, 0.0F),
                rotL(0.37F, 3.947F, -13.255F, 0.0F),
                rotL(0.38F, 3.884F, -12.378F, 0.0F),
                rotL(0.39F, 3.793F, -11.102F, 0.0F),
                rotL(0.4F, 3.674F, -9.434F, 0.0F),
                rotL(0.41F, 3.53F, -7.415F, 0.0F),
                rotL(0.42F, 3.365F, -5.112F, 0.0F),
                rotL(0.43F, 3.186F, -2.608F, 0.0F),
                rotL(0.45F, 2.814F, 2.608F, 0.0F),
                rotL(0.46F, 2.635F, 5.112F, 0.0F),
                rotL(0.47F, 2.47F, 7.415F, 0.0F),
                rotL(0.48F, 2.326F, 9.434F, 0.0F),
                rotL(0.49F, 2.207F, 11.102F, 0.0F),
                rotL(0.5F, 2.116F, 12.378F, 0.0F),
                rotL(0.51F, 2.053F, 13.255F, 0.0F)
            ));
        }
        private static void ch_14_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, 2.017F, 13.76F, 0.0F),
                rotL(0.53F, 2.002F, 13.968F, 0.0F),
                rotL(0.54F, 2.0F, 14.0F, 0.0F),
                rotL(0.55F, 1.999F, 13.99F, 0.0F),
                rotL(0.56F, 1.99F, 13.929F, 0.0F),
                rotL(0.57F, 1.968F, 13.775F, 0.0F),
                rotL(0.58F, 1.929F, 13.503F, 0.0F),
                rotL(0.59F, 1.871F, 13.097F, 0.0F),
                rotL(0.6F, 1.793F, 12.551F, 0.0F),
                rotL(0.61F, 1.696F, 11.869F, 0.0F),
                rotL(0.62F, 1.58F, 11.062F, 0.0F),
                rotL(0.63F, 1.45F, 10.147F, 0.0F),
                rotL(0.64F, 1.307F, 9.147F, 0.0F),
                rotL(0.65F, 1.156F, 8.089F, 0.0F),
                rotL(0.67F, 0.844F, 5.911F, 0.0F),
                rotL(0.68F, 0.693F, 4.853F, 0.0F),
                rotL(0.69F, 0.55F, 3.853F, 0.0F),
                rotL(0.7F, 0.42F, 2.938F, 0.0F),
                rotL(0.71F, 0.304F, 2.131F, 0.0F),
                rotL(0.72F, 0.207F, 1.449F, 0.0F),
                rotL(0.73F, 0.129F, 0.903F, 0.0F),
                rotL(0.74F, 0.071F, 0.497F, 0.0F),
                rotL(0.75F, 0.032F, 0.225F, 0.0F),
                rotL(0.76F, 0.01F, 0.071F, 0.0F),
                rotL(0.77F, 0.001F, 0.01F, 0.0F),
                rotL(0.78F, 0.0F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_14(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(77);
            ch_14_p0(kfs);
            ch_14_p1(kfs);
            b.addAnimation("tail_3_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_15_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.0F, -0.004F, 0.0F),
                rotL(0.02F, 0.0F, -0.03F, 0.0F),
                rotL(0.03F, 0.0F, -0.096F, 0.0F),
                rotL(0.04F, 0.0F, -0.217F, 0.0F),
                rotL(0.05F, 0.0F, -0.403F, 0.0F),
                rotL(0.06F, 0.0F, -0.663F, 0.0F),
                rotL(0.07F, 0.0F, -1.001F, 0.0F),
                rotL(0.08F, 0.0F, -1.418F, 0.0F),
                rotL(0.09F, 0.0F, -1.914F, 0.0F),
                rotL(0.1F, 0.0F, -2.486F, 0.0F),
                rotL(0.11F, 0.0F, -3.129F, 0.0F),
                rotL(0.12F, 0.0F, -3.836F, 0.0F),
                rotL(0.13F, 0.0F, -4.599F, 0.0F),
                rotL(0.14F, 0.0F, -5.407F, 0.0F),
                rotL(0.15F, 0.0F, -6.252F, 0.0F),
                rotL(0.16F, 0.0F, -7.12F, 0.0F),
                rotL(0.18F, 0.0F, -8.88F, 0.0F),
                rotL(0.19F, 0.0F, -9.748F, 0.0F),
                rotL(0.2F, 0.0F, -10.593F, 0.0F),
                rotL(0.21F, 0.0F, -11.401F, 0.0F),
                rotL(0.22F, 0.0F, -12.164F, 0.0F),
                rotL(0.23F, 0.0F, -12.871F, 0.0F),
                rotL(0.24F, 0.0F, -13.514F, 0.0F),
                rotL(0.25F, 0.0F, -14.086F, 0.0F),
                rotL(0.26F, 0.0F, -14.582F, 0.0F),
                rotL(0.27F, 0.0F, -14.999F, 0.0F),
                rotL(0.28F, 0.0F, -15.337F, 0.0F),
                rotL(0.29F, 0.0F, -15.597F, 0.0F),
                rotL(0.3F, 0.0F, -15.783F, 0.0F),
                rotL(0.31F, 0.0F, -15.904F, 0.0F),
                rotL(0.32F, 0.0F, -15.97F, 0.0F),
                rotL(0.33F, 0.0F, -15.996F, 0.0F),
                rotL(0.34F, 0.0F, -16.0F, 0.0F),
                rotL(0.35F, 0.0F, -15.963F, 0.0F),
                rotL(0.36F, 0.0F, -15.726F, 0.0F),
                rotL(0.37F, 0.0F, -15.148F, 0.0F),
                rotL(0.38F, 0.0F, -14.147F, 0.0F),
                rotL(0.39F, 0.0F, -12.688F, 0.0F),
                rotL(0.4F, 0.0F, -10.781F, 0.0F),
                rotL(0.41F, 0.0F, -8.475F, 0.0F),
                rotL(0.42F, 0.0F, -5.842F, 0.0F),
                rotL(0.43F, 0.0F, -2.98F, 0.0F),
                rotL(0.45F, 0.0F, 2.98F, 0.0F),
                rotL(0.46F, 0.0F, 5.842F, 0.0F),
                rotL(0.47F, 0.0F, 8.475F, 0.0F),
                rotL(0.48F, 0.0F, 10.781F, 0.0F),
                rotL(0.49F, 0.0F, 12.687F, 0.0F),
                rotL(0.5F, 0.0F, 14.147F, 0.0F),
                rotL(0.51F, 0.0F, 15.148F, 0.0F)
            ));
        }
        private static void ch_15_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, 0.0F, 15.726F, 0.0F),
                rotL(0.53F, 0.0F, 15.963F, 0.0F),
                rotL(0.54F, 0.0F, 16.0F, 0.0F),
                rotL(0.55F, 0.0F, 15.989F, 0.0F),
                rotL(0.56F, 0.0F, 15.919F, 0.0F),
                rotL(0.57F, 0.0F, 15.743F, 0.0F),
                rotL(0.58F, 0.0F, 15.432F, 0.0F),
                rotL(0.59F, 0.0F, 14.968F, 0.0F),
                rotL(0.6F, 0.0F, 14.344F, 0.0F),
                rotL(0.61F, 0.0F, 13.564F, 0.0F),
                rotL(0.62F, 0.0F, 12.642F, 0.0F),
                rotL(0.63F, 0.0F, 11.597F, 0.0F),
                rotL(0.64F, 0.0F, 10.454F, 0.0F),
                rotL(0.65F, 0.0F, 9.244F, 0.0F),
                rotL(0.67F, 0.0F, 6.756F, 0.0F),
                rotL(0.68F, 0.0F, 5.546F, 0.0F),
                rotL(0.69F, 0.0F, 4.403F, 0.0F),
                rotL(0.7F, 0.0F, 3.358F, 0.0F),
                rotL(0.71F, 0.0F, 2.436F, 0.0F),
                rotL(0.72F, 0.0F, 1.656F, 0.0F),
                rotL(0.73F, 0.0F, 1.032F, 0.0F),
                rotL(0.74F, 0.0F, 0.568F, 0.0F),
                rotL(0.75F, 0.0F, 0.257F, 0.0F),
                rotL(0.76F, 0.0F, 0.081F, 0.0F),
                rotL(0.77F, 0.0F, 0.011F, 0.0F),
                rotL(0.78F, 0.0F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_15(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(77);
            ch_15_p0(kfs);
            ch_15_p1(kfs);
            b.addAnimation("tail_4_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_16_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.0F, -0.004F, 0.0F),
                rotL(0.02F, 0.0F, -0.033F, 0.0F),
                rotL(0.03F, 0.0F, -0.108F, 0.0F),
                rotL(0.04F, 0.0F, -0.244F, 0.0F),
                rotL(0.05F, 0.0F, -0.454F, 0.0F),
                rotL(0.06F, 0.0F, -0.746F, 0.0F),
                rotL(0.07F, 0.0F, -1.126F, 0.0F),
                rotL(0.08F, 0.0F, -1.595F, 0.0F),
                rotL(0.09F, 0.0F, -2.153F, 0.0F),
                rotL(0.1F, 0.0F, -2.797F, 0.0F),
                rotL(0.11F, 0.0F, -3.52F, 0.0F),
                rotL(0.12F, 0.0F, -4.316F, 0.0F),
                rotL(0.13F, 0.0F, -5.174F, 0.0F),
                rotL(0.14F, 0.0F, -6.083F, 0.0F),
                rotL(0.15F, 0.0F, -7.033F, 0.0F),
                rotL(0.16F, 0.0F, -8.01F, 0.0F),
                rotL(0.18F, 0.0F, -9.99F, 0.0F),
                rotL(0.19F, 0.0F, -10.967F, 0.0F),
                rotL(0.2F, 0.0F, -11.917F, 0.0F),
                rotL(0.21F, 0.0F, -12.826F, 0.0F),
                rotL(0.22F, 0.0F, -13.684F, 0.0F),
                rotL(0.23F, 0.0F, -14.48F, 0.0F),
                rotL(0.24F, 0.0F, -15.203F, 0.0F),
                rotL(0.25F, 0.0F, -15.847F, 0.0F),
                rotL(0.26F, 0.0F, -16.405F, 0.0F),
                rotL(0.27F, 0.0F, -16.874F, 0.0F),
                rotL(0.28F, 0.0F, -17.254F, 0.0F),
                rotL(0.29F, 0.0F, -17.546F, 0.0F),
                rotL(0.3F, 0.0F, -17.756F, 0.0F),
                rotL(0.31F, 0.0F, -17.892F, 0.0F),
                rotL(0.32F, 0.0F, -17.967F, 0.0F),
                rotL(0.33F, 0.0F, -17.996F, 0.0F),
                rotL(0.34F, 0.0F, -18.0F, 0.0F),
                rotL(0.35F, 0.0F, -17.958F, 0.0F),
                rotL(0.36F, 0.0F, -17.692F, 0.0F),
                rotL(0.37F, 0.0F, -17.042F, 0.0F),
                rotL(0.38F, 0.0F, -15.915F, 0.0F),
                rotL(0.39F, 0.0F, -14.273F, 0.0F),
                rotL(0.4F, 0.0F, -12.129F, 0.0F),
                rotL(0.41F, 0.0F, -9.534F, 0.0F),
                rotL(0.42F, 0.0F, -6.572F, 0.0F),
                rotL(0.43F, 0.0F, -3.353F, 0.0F),
                rotL(0.45F, 0.0F, 3.353F, 0.0F),
                rotL(0.46F, 0.0F, 6.572F, 0.0F),
                rotL(0.47F, 0.0F, 9.534F, 0.0F),
                rotL(0.48F, 0.0F, 12.129F, 0.0F),
                rotL(0.49F, 0.0F, 14.273F, 0.0F),
                rotL(0.5F, 0.0F, 15.915F, 0.0F),
                rotL(0.51F, 0.0F, 17.042F, 0.0F)
            ));
        }
        private static void ch_16_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, 0.0F, 17.692F, 0.0F),
                rotL(0.53F, 0.0F, 17.958F, 0.0F),
                rotL(0.54F, 0.0F, 18.0F, 0.0F),
                rotL(0.55F, 0.0F, 17.988F, 0.0F),
                rotL(0.56F, 0.0F, 17.908F, 0.0F),
                rotL(0.57F, 0.0F, 17.711F, 0.0F),
                rotL(0.58F, 0.0F, 17.361F, 0.0F),
                rotL(0.59F, 0.0F, 16.839F, 0.0F),
                rotL(0.6F, 0.0F, 16.137F, 0.0F),
                rotL(0.61F, 0.0F, 15.26F, 0.0F),
                rotL(0.62F, 0.0F, 14.222F, 0.0F),
                rotL(0.63F, 0.0F, 13.046F, 0.0F),
                rotL(0.64F, 0.0F, 11.761F, 0.0F),
                rotL(0.65F, 0.0F, 10.4F, 0.0F),
                rotL(0.67F, 0.0F, 7.6F, 0.0F),
                rotL(0.68F, 0.0F, 6.239F, 0.0F),
                rotL(0.69F, 0.0F, 4.954F, 0.0F),
                rotL(0.7F, 0.0F, 3.778F, 0.0F),
                rotL(0.71F, 0.0F, 2.74F, 0.0F),
                rotL(0.72F, 0.0F, 1.863F, 0.0F),
                rotL(0.73F, 0.0F, 1.161F, 0.0F),
                rotL(0.74F, 0.0F, 0.639F, 0.0F),
                rotL(0.75F, 0.0F, 0.289F, 0.0F),
                rotL(0.76F, 0.0F, 0.092F, 0.0F),
                rotL(0.77F, 0.0F, 0.012F, 0.0F),
                rotL(0.78F, 0.0F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_16(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(77);
            ch_16_p0(kfs);
            ch_16_p1(kfs);
            b.addAnimation("tail_5_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_17_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, -0.004F, 0.0F, 0.0F),
                rotL(0.02F, -0.03F, 0.0F, 0.0F),
                rotL(0.03F, -0.096F, 0.0F, 0.0F),
                rotL(0.04F, -0.217F, 0.0F, 0.0F),
                rotL(0.05F, -0.403F, 0.0F, 0.0F),
                rotL(0.06F, -0.663F, 0.0F, 0.0F),
                rotL(0.07F, -1.001F, 0.0F, 0.0F),
                rotL(0.08F, -1.418F, 0.0F, 0.0F),
                rotL(0.09F, -1.914F, 0.0F, 0.0F),
                rotL(0.1F, -2.486F, 0.0F, 0.0F),
                rotL(0.11F, -3.129F, 0.0F, 0.0F),
                rotL(0.12F, -3.836F, 0.0F, 0.0F),
                rotL(0.13F, -4.599F, 0.0F, 0.0F),
                rotL(0.14F, -5.407F, 0.0F, 0.0F),
                rotL(0.15F, -6.252F, 0.0F, 0.0F),
                rotL(0.16F, -7.12F, 0.0F, 0.0F),
                rotL(0.18F, -8.88F, 0.0F, 0.0F),
                rotL(0.19F, -9.748F, 0.0F, 0.0F),
                rotL(0.2F, -10.593F, 0.0F, 0.0F),
                rotL(0.21F, -11.401F, 0.0F, 0.0F),
                rotL(0.22F, -12.164F, 0.0F, 0.0F),
                rotL(0.23F, -12.871F, 0.0F, 0.0F),
                rotL(0.24F, -13.514F, 0.0F, 0.0F),
                rotL(0.25F, -14.086F, 0.0F, 0.0F),
                rotL(0.26F, -14.582F, 0.0F, 0.0F),
                rotL(0.27F, -14.999F, 0.0F, 0.0F),
                rotL(0.28F, -15.337F, 0.0F, 0.0F),
                rotL(0.29F, -15.597F, 0.0F, 0.0F),
                rotL(0.3F, -15.783F, 0.0F, 0.0F),
                rotL(0.31F, -15.904F, 0.0F, 0.0F),
                rotL(0.32F, -15.97F, 0.0F, 0.0F),
                rotL(0.33F, -15.996F, 0.0F, 0.0F),
                rotL(0.34F, -16.0F, 0.0F, 0.0F),
                rotL(0.35F, -16.009F, 0.0F, 0.0F),
                rotL(0.36F, -16.068F, 0.0F, 0.0F),
                rotL(0.37F, -16.213F, 0.0F, 0.0F),
                rotL(0.38F, -16.463F, 0.0F, 0.0F),
                rotL(0.39F, -16.828F, 0.0F, 0.0F),
                rotL(0.4F, -17.305F, 0.0F, 0.0F),
                rotL(0.41F, -17.881F, 0.0F, 0.0F),
                rotL(0.42F, -18.54F, 0.0F, 0.0F),
                rotL(0.43F, -19.255F, 0.0F, 0.0F),
                rotL(0.45F, -20.745F, 0.0F, 0.0F),
                rotL(0.46F, -21.46F, 0.0F, 0.0F),
                rotL(0.47F, -22.119F, 0.0F, 0.0F),
                rotL(0.48F, -22.695F, 0.0F, 0.0F),
                rotL(0.49F, -23.172F, 0.0F, 0.0F),
                rotL(0.5F, -23.537F, 0.0F, 0.0F),
                rotL(0.51F, -23.787F, 0.0F, 0.0F)
            ));
        }
        private static void ch_17_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, -23.932F, 0.0F, 0.0F),
                rotL(0.53F, -23.991F, 0.0F, 0.0F),
                rotL(0.54F, -24.0F, 0.0F, 0.0F),
                rotL(0.55F, -23.977F, 0.0F, 0.0F),
                rotL(0.56F, -23.827F, 0.0F, 0.0F),
                rotL(0.57F, -23.454F, 0.0F, 0.0F),
                rotL(0.58F, -22.793F, 0.0F, 0.0F),
                rotL(0.59F, -21.806F, 0.0F, 0.0F),
                rotL(0.6F, -20.48F, 0.0F, 0.0F),
                rotL(0.61F, -18.824F, 0.0F, 0.0F),
                rotL(0.62F, -16.864F, 0.0F, 0.0F),
                rotL(0.63F, -14.643F, 0.0F, 0.0F),
                rotL(0.64F, -12.215F, 0.0F, 0.0F),
                rotL(0.65F, -9.644F, 0.0F, 0.0F),
                rotL(0.67F, -4.356F, 0.0F, 0.0F),
                rotL(0.68F, -1.785F, 0.0F, 0.0F),
                rotL(0.69F, 0.643F, 0.0F, 0.0F),
                rotL(0.7F, 2.864F, 0.0F, 0.0F),
                rotL(0.71F, 4.824F, 0.0F, 0.0F),
                rotL(0.72F, 6.48F, 0.0F, 0.0F),
                rotL(0.73F, 7.806F, 0.0F, 0.0F),
                rotL(0.74F, 8.793F, 0.0F, 0.0F),
                rotL(0.75F, 9.454F, 0.0F, 0.0F),
                rotL(0.76F, 9.827F, 0.0F, 0.0F),
                rotL(0.77F, 9.977F, 0.0F, 0.0F),
                rotL(0.78F, 10.0F, 0.0F, 0.0F),
                rotL(0.79F, 9.999F, 0.0F, 0.0F),
                rotL(0.8F, 9.99F, 0.0F, 0.0F),
                rotL(0.81F, 9.967F, 0.0F, 0.0F),
                rotL(0.82F, 9.925F, 0.0F, 0.0F),
                rotL(0.83F, 9.86F, 0.0F, 0.0F),
                rotL(0.84F, 9.767F, 0.0F, 0.0F),
                rotL(0.85F, 9.645F, 0.0F, 0.0F),
                rotL(0.86F, 9.491F, 0.0F, 0.0F),
                rotL(0.87F, 9.305F, 0.0F, 0.0F),
                rotL(0.88F, 9.086F, 0.0F, 0.0F),
                rotL(0.89F, 8.835F, 0.0F, 0.0F),
                rotL(0.9F, 8.553F, 0.0F, 0.0F),
                rotL(0.91F, 8.241F, 0.0F, 0.0F),
                rotL(0.92F, 7.901F, 0.0F, 0.0F),
                rotL(0.93F, 7.536F, 0.0F, 0.0F),
                rotL(0.94F, 7.149F, 0.0F, 0.0F),
                rotL(0.95F, 6.743F, 0.0F, 0.0F),
                rotL(0.96F, 6.321F, 0.0F, 0.0F),
                rotL(0.97F, 5.887F, 0.0F, 0.0F),
                rotL(1.01F, 4.113F, 0.0F, 0.0F),
                rotL(1.02F, 3.679F, 0.0F, 0.0F),
                rotL(1.03F, 3.257F, 0.0F, 0.0F),
                rotL(1.04F, 2.851F, 0.0F, 0.0F),
                rotL(1.05F, 2.464F, 0.0F, 0.0F)
            ));
        }
        private static void ch_17_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.06F, 2.099F, 0.0F, 0.0F),
                rotL(1.07F, 1.759F, 0.0F, 0.0F),
                rotL(1.08F, 1.447F, 0.0F, 0.0F),
                rotL(1.09F, 1.165F, 0.0F, 0.0F),
                rotL(1.1F, 0.914F, 0.0F, 0.0F),
                rotL(1.11F, 0.695F, 0.0F, 0.0F),
                rotL(1.12F, 0.509F, 0.0F, 0.0F),
                rotL(1.13F, 0.355F, 0.0F, 0.0F),
                rotL(1.14F, 0.233F, 0.0F, 0.0F),
                rotL(1.15F, 0.14F, 0.0F, 0.0F),
                rotL(1.16F, 0.075F, 0.0F, 0.0F),
                rotL(1.17F, 0.033F, 0.0F, 0.0F),
                rotL(1.18F, 0.01F, 0.0F, 0.0F),
                rotL(1.19F, 0.001F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_17(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(115);
            ch_17_p0(kfs);
            ch_17_p1(kfs);
            ch_17_p2(kfs);
            b.addAnimation("leg_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_18_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.002F, 0.0F, 0.0F),
                rotL(0.02F, 0.019F, 0.0F, 0.0F),
                rotL(0.03F, 0.06F, 0.0F, 0.0F),
                rotL(0.04F, 0.135F, 0.0F, 0.0F),
                rotL(0.05F, 0.252F, 0.0F, 0.0F),
                rotL(0.06F, 0.414F, 0.0F, 0.0F),
                rotL(0.07F, 0.625F, 0.0F, 0.0F),
                rotL(0.08F, 0.886F, 0.0F, 0.0F),
                rotL(0.09F, 1.196F, 0.0F, 0.0F),
                rotL(0.1F, 1.554F, 0.0F, 0.0F),
                rotL(0.11F, 1.956F, 0.0F, 0.0F),
                rotL(0.12F, 2.398F, 0.0F, 0.0F),
                rotL(0.13F, 2.874F, 0.0F, 0.0F),
                rotL(0.14F, 3.38F, 0.0F, 0.0F),
                rotL(0.15F, 3.907F, 0.0F, 0.0F),
                rotL(0.16F, 4.45F, 0.0F, 0.0F),
                rotL(0.18F, 5.55F, 0.0F, 0.0F),
                rotL(0.19F, 6.093F, 0.0F, 0.0F),
                rotL(0.2F, 6.62F, 0.0F, 0.0F),
                rotL(0.21F, 7.126F, 0.0F, 0.0F),
                rotL(0.22F, 7.602F, 0.0F, 0.0F),
                rotL(0.23F, 8.044F, 0.0F, 0.0F),
                rotL(0.24F, 8.446F, 0.0F, 0.0F),
                rotL(0.25F, 8.804F, 0.0F, 0.0F),
                rotL(0.26F, 9.114F, 0.0F, 0.0F),
                rotL(0.27F, 9.375F, 0.0F, 0.0F),
                rotL(0.28F, 9.586F, 0.0F, 0.0F),
                rotL(0.29F, 9.748F, 0.0F, 0.0F),
                rotL(0.3F, 9.865F, 0.0F, 0.0F),
                rotL(0.31F, 9.94F, 0.0F, 0.0F),
                rotL(0.32F, 9.981F, 0.0F, 0.0F),
                rotL(0.33F, 9.998F, 0.0F, 0.0F),
                rotL(0.34F, 10.0F, 0.0F, 0.0F),
                rotL(0.35F, 9.97F, 0.0F, 0.0F),
                rotL(0.36F, 9.777F, 0.0F, 0.0F),
                rotL(0.37F, 9.308F, 0.0F, 0.0F),
                rotL(0.38F, 8.494F, 0.0F, 0.0F),
                rotL(0.39F, 7.309F, 0.0F, 0.0F),
                rotL(0.4F, 5.76F, 0.0F, 0.0F),
                rotL(0.41F, 3.886F, 0.0F, 0.0F),
                rotL(0.42F, 1.747F, 0.0F, 0.0F),
                rotL(0.43F, -0.579F, 0.0F, 0.0F),
                rotL(0.45F, -5.421F, 0.0F, 0.0F),
                rotL(0.46F, -7.747F, 0.0F, 0.0F),
                rotL(0.47F, -9.886F, 0.0F, 0.0F),
                rotL(0.48F, -11.76F, 0.0F, 0.0F),
                rotL(0.49F, -13.309F, 0.0F, 0.0F),
                rotL(0.5F, -14.494F, 0.0F, 0.0F),
                rotL(0.51F, -15.308F, 0.0F, 0.0F)
            ));
        }
        private static void ch_18_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, -15.777F, 0.0F, 0.0F),
                rotL(0.53F, -15.97F, 0.0F, 0.0F),
                rotL(0.54F, -16.0F, 0.0F, 0.0F),
                rotL(0.55F, -15.995F, 0.0F, 0.0F),
                rotL(0.56F, -15.959F, 0.0F, 0.0F),
                rotL(0.57F, -15.872F, 0.0F, 0.0F),
                rotL(0.58F, -15.716F, 0.0F, 0.0F),
                rotL(0.59F, -15.484F, 0.0F, 0.0F),
                rotL(0.6F, -15.172F, 0.0F, 0.0F),
                rotL(0.61F, -14.782F, 0.0F, 0.0F),
                rotL(0.62F, -14.321F, 0.0F, 0.0F),
                rotL(0.63F, -13.798F, 0.0F, 0.0F),
                rotL(0.64F, -13.227F, 0.0F, 0.0F),
                rotL(0.65F, -12.622F, 0.0F, 0.0F),
                rotL(0.67F, -11.378F, 0.0F, 0.0F),
                rotL(0.68F, -10.773F, 0.0F, 0.0F),
                rotL(0.69F, -10.202F, 0.0F, 0.0F),
                rotL(0.7F, -9.679F, 0.0F, 0.0F),
                rotL(0.71F, -9.218F, 0.0F, 0.0F),
                rotL(0.72F, -8.828F, 0.0F, 0.0F),
                rotL(0.73F, -8.516F, 0.0F, 0.0F),
                rotL(0.74F, -8.284F, 0.0F, 0.0F),
                rotL(0.75F, -8.128F, 0.0F, 0.0F),
                rotL(0.76F, -8.041F, 0.0F, 0.0F),
                rotL(0.77F, -8.005F, 0.0F, 0.0F),
                rotL(0.79F, -7.999F, 0.0F, 0.0F),
                rotL(0.8F, -7.992F, 0.0F, 0.0F),
                rotL(0.81F, -7.974F, 0.0F, 0.0F),
                rotL(0.82F, -7.94F, 0.0F, 0.0F),
                rotL(0.83F, -7.888F, 0.0F, 0.0F),
                rotL(0.84F, -7.814F, 0.0F, 0.0F),
                rotL(0.85F, -7.716F, 0.0F, 0.0F),
                rotL(0.86F, -7.593F, 0.0F, 0.0F),
                rotL(0.87F, -7.444F, 0.0F, 0.0F),
                rotL(0.88F, -7.269F, 0.0F, 0.0F),
                rotL(0.89F, -7.068F, 0.0F, 0.0F),
                rotL(0.9F, -6.842F, 0.0F, 0.0F),
                rotL(0.91F, -6.593F, 0.0F, 0.0F),
                rotL(0.92F, -6.321F, 0.0F, 0.0F),
                rotL(0.93F, -6.029F, 0.0F, 0.0F),
                rotL(0.94F, -5.719F, 0.0F, 0.0F),
                rotL(0.95F, -5.394F, 0.0F, 0.0F),
                rotL(0.96F, -5.057F, 0.0F, 0.0F),
                rotL(0.97F, -4.71F, 0.0F, 0.0F),
                rotL(1.01F, -3.29F, 0.0F, 0.0F),
                rotL(1.02F, -2.943F, 0.0F, 0.0F),
                rotL(1.03F, -2.606F, 0.0F, 0.0F),
                rotL(1.04F, -2.281F, 0.0F, 0.0F),
                rotL(1.05F, -1.971F, 0.0F, 0.0F),
                rotL(1.06F, -1.679F, 0.0F, 0.0F)
            ));
        }
        private static void ch_18_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.07F, -1.407F, 0.0F, 0.0F),
                rotL(1.08F, -1.158F, 0.0F, 0.0F),
                rotL(1.09F, -0.932F, 0.0F, 0.0F),
                rotL(1.1F, -0.731F, 0.0F, 0.0F),
                rotL(1.11F, -0.556F, 0.0F, 0.0F),
                rotL(1.12F, -0.407F, 0.0F, 0.0F),
                rotL(1.13F, -0.284F, 0.0F, 0.0F),
                rotL(1.14F, -0.186F, 0.0F, 0.0F),
                rotL(1.15F, -0.112F, 0.0F, 0.0F),
                rotL(1.16F, -0.06F, 0.0F, 0.0F),
                rotL(1.17F, -0.026F, 0.0F, 0.0F),
                rotL(1.18F, -0.008F, 0.0F, 0.0F),
                rotL(1.19F, -0.001F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_18(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(114);
            ch_18_p0(kfs);
            ch_18_p1(kfs);
            ch_18_p2(kfs);
            b.addAnimation("shin_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_19_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.001F, 0.0F, 0.0F),
                rotL(0.02F, 0.011F, 0.0F, 0.0F),
                rotL(0.03F, 0.036F, 0.0F, 0.0F),
                rotL(0.04F, 0.081F, 0.0F, 0.0F),
                rotL(0.05F, 0.151F, 0.0F, 0.0F),
                rotL(0.06F, 0.249F, 0.0F, 0.0F),
                rotL(0.07F, 0.375F, 0.0F, 0.0F),
                rotL(0.08F, 0.532F, 0.0F, 0.0F),
                rotL(0.09F, 0.718F, 0.0F, 0.0F),
                rotL(0.1F, 0.932F, 0.0F, 0.0F),
                rotL(0.11F, 1.173F, 0.0F, 0.0F),
                rotL(0.12F, 1.439F, 0.0F, 0.0F),
                rotL(0.13F, 1.725F, 0.0F, 0.0F),
                rotL(0.14F, 2.028F, 0.0F, 0.0F),
                rotL(0.15F, 2.344F, 0.0F, 0.0F),
                rotL(0.19F, 3.656F, 0.0F, 0.0F),
                rotL(0.2F, 3.972F, 0.0F, 0.0F),
                rotL(0.21F, 4.275F, 0.0F, 0.0F),
                rotL(0.22F, 4.561F, 0.0F, 0.0F),
                rotL(0.23F, 4.827F, 0.0F, 0.0F),
                rotL(0.24F, 5.068F, 0.0F, 0.0F),
                rotL(0.25F, 5.282F, 0.0F, 0.0F),
                rotL(0.26F, 5.468F, 0.0F, 0.0F),
                rotL(0.27F, 5.625F, 0.0F, 0.0F),
                rotL(0.28F, 5.751F, 0.0F, 0.0F),
                rotL(0.29F, 5.849F, 0.0F, 0.0F),
                rotL(0.3F, 5.919F, 0.0F, 0.0F),
                rotL(0.31F, 5.964F, 0.0F, 0.0F),
                rotL(0.32F, 5.989F, 0.0F, 0.0F),
                rotL(0.33F, 5.999F, 0.0F, 0.0F),
                rotL(0.34F, 6.0F, 0.0F, 0.0F),
                rotL(0.35F, 6.025F, 0.0F, 0.0F),
                rotL(0.36F, 6.188F, 0.0F, 0.0F),
                rotL(0.37F, 6.585F, 0.0F, 0.0F),
                rotL(0.38F, 7.274F, 0.0F, 0.0F),
                rotL(0.39F, 8.277F, 0.0F, 0.0F),
                rotL(0.4F, 9.588F, 0.0F, 0.0F),
                rotL(0.41F, 11.174F, 0.0F, 0.0F),
                rotL(0.42F, 12.984F, 0.0F, 0.0F),
                rotL(0.43F, 14.951F, 0.0F, 0.0F),
                rotL(0.45F, 19.049F, 0.0F, 0.0F),
                rotL(0.46F, 21.016F, 0.0F, 0.0F),
                rotL(0.47F, 22.826F, 0.0F, 0.0F),
                rotL(0.48F, 24.412F, 0.0F, 0.0F),
                rotL(0.49F, 25.723F, 0.0F, 0.0F),
                rotL(0.5F, 26.726F, 0.0F, 0.0F),
                rotL(0.51F, 27.415F, 0.0F, 0.0F),
                rotL(0.52F, 27.812F, 0.0F, 0.0F),
                rotL(0.53F, 27.975F, 0.0F, 0.0F)
            ));
        }
        private static void ch_19_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.54F, 28.0F, 0.0F, 0.0F),
                rotL(0.55F, 27.98F, 0.0F, 0.0F),
                rotL(0.56F, 27.847F, 0.0F, 0.0F),
                rotL(0.57F, 27.518F, 0.0F, 0.0F),
                rotL(0.58F, 26.935F, 0.0F, 0.0F),
                rotL(0.59F, 26.064F, 0.0F, 0.0F),
                rotL(0.6F, 24.895F, 0.0F, 0.0F),
                rotL(0.61F, 23.433F, 0.0F, 0.0F),
                rotL(0.62F, 21.704F, 0.0F, 0.0F),
                rotL(0.63F, 19.744F, 0.0F, 0.0F),
                rotL(0.64F, 17.601F, 0.0F, 0.0F),
                rotL(0.65F, 15.333F, 0.0F, 0.0F),
                rotL(0.67F, 10.667F, 0.0F, 0.0F),
                rotL(0.68F, 8.399F, 0.0F, 0.0F),
                rotL(0.69F, 6.256F, 0.0F, 0.0F),
                rotL(0.7F, 4.296F, 0.0F, 0.0F),
                rotL(0.71F, 2.567F, 0.0F, 0.0F),
                rotL(0.72F, 1.105F, 0.0F, 0.0F),
                rotL(0.73F, -0.064F, 0.0F, 0.0F),
                rotL(0.74F, -0.935F, 0.0F, 0.0F),
                rotL(0.75F, -1.518F, 0.0F, 0.0F),
                rotL(0.76F, -1.847F, 0.0F, 0.0F),
                rotL(0.77F, -1.98F, 0.0F, 0.0F),
                rotL(0.78F, -2.0F, 0.0F, 0.0F),
                rotL(0.8F, -1.998F, 0.0F, 0.0F),
                rotL(0.82F, -1.985F, 0.0F, 0.0F),
                rotL(0.83F, -1.972F, 0.0F, 0.0F),
                rotL(0.84F, -1.953F, 0.0F, 0.0F),
                rotL(0.85F, -1.929F, 0.0F, 0.0F),
                rotL(0.86F, -1.898F, 0.0F, 0.0F),
                rotL(0.87F, -1.861F, 0.0F, 0.0F),
                rotL(0.88F, -1.817F, 0.0F, 0.0F),
                rotL(0.89F, -1.767F, 0.0F, 0.0F),
                rotL(0.9F, -1.711F, 0.0F, 0.0F),
                rotL(0.92F, -1.58F, 0.0F, 0.0F),
                rotL(0.94F, -1.43F, 0.0F, 0.0F),
                rotL(0.96F, -1.264F, 0.0F, 0.0F),
                rotL(1.02F, -0.736F, 0.0F, 0.0F),
                rotL(1.04F, -0.57F, 0.0F, 0.0F),
                rotL(1.06F, -0.42F, 0.0F, 0.0F),
                rotL(1.07F, -0.352F, 0.0F, 0.0F),
                rotL(1.08F, -0.289F, 0.0F, 0.0F),
                rotL(1.09F, -0.233F, 0.0F, 0.0F),
                rotL(1.1F, -0.183F, 0.0F, 0.0F),
                rotL(1.11F, -0.139F, 0.0F, 0.0F),
                rotL(1.12F, -0.102F, 0.0F, 0.0F),
                rotL(1.13F, -0.071F, 0.0F, 0.0F),
                rotL(1.15F, -0.028F, 0.0F, 0.0F),
                rotL(1.16F, -0.015F, 0.0F, 0.0F),
                rotL(1.18F, -0.002F, 0.0F, 0.0F)
            ));
        }
        private static void ch_19_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_19(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(101);
            ch_19_p0(kfs);
            ch_19_p1(kfs);
            ch_19_p2(kfs);
            b.addAnimation("paw_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_20_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, -0.004F, 0.0F, 0.0F),
                rotL(0.02F, -0.03F, 0.0F, 0.0F),
                rotL(0.03F, -0.096F, 0.0F, 0.0F),
                rotL(0.04F, -0.217F, 0.0F, 0.0F),
                rotL(0.05F, -0.403F, 0.0F, 0.0F),
                rotL(0.06F, -0.663F, 0.0F, 0.0F),
                rotL(0.07F, -1.001F, 0.0F, 0.0F),
                rotL(0.08F, -1.418F, 0.0F, 0.0F),
                rotL(0.09F, -1.914F, 0.0F, 0.0F),
                rotL(0.1F, -2.486F, 0.0F, 0.0F),
                rotL(0.11F, -3.129F, 0.0F, 0.0F),
                rotL(0.12F, -3.836F, 0.0F, 0.0F),
                rotL(0.13F, -4.599F, 0.0F, 0.0F),
                rotL(0.14F, -5.407F, 0.0F, 0.0F),
                rotL(0.15F, -6.252F, 0.0F, 0.0F),
                rotL(0.16F, -7.12F, 0.0F, 0.0F),
                rotL(0.18F, -8.88F, 0.0F, 0.0F),
                rotL(0.19F, -9.748F, 0.0F, 0.0F),
                rotL(0.2F, -10.593F, 0.0F, 0.0F),
                rotL(0.21F, -11.401F, 0.0F, 0.0F),
                rotL(0.22F, -12.164F, 0.0F, 0.0F),
                rotL(0.23F, -12.871F, 0.0F, 0.0F),
                rotL(0.24F, -13.514F, 0.0F, 0.0F),
                rotL(0.25F, -14.086F, 0.0F, 0.0F),
                rotL(0.26F, -14.582F, 0.0F, 0.0F),
                rotL(0.27F, -14.999F, 0.0F, 0.0F),
                rotL(0.28F, -15.337F, 0.0F, 0.0F),
                rotL(0.29F, -15.597F, 0.0F, 0.0F),
                rotL(0.3F, -15.783F, 0.0F, 0.0F),
                rotL(0.31F, -15.904F, 0.0F, 0.0F),
                rotL(0.32F, -15.97F, 0.0F, 0.0F),
                rotL(0.33F, -15.996F, 0.0F, 0.0F),
                rotL(0.34F, -16.0F, 0.0F, 0.0F),
                rotL(0.35F, -16.009F, 0.0F, 0.0F),
                rotL(0.36F, -16.068F, 0.0F, 0.0F),
                rotL(0.37F, -16.213F, 0.0F, 0.0F),
                rotL(0.38F, -16.463F, 0.0F, 0.0F),
                rotL(0.39F, -16.828F, 0.0F, 0.0F),
                rotL(0.4F, -17.305F, 0.0F, 0.0F),
                rotL(0.41F, -17.881F, 0.0F, 0.0F),
                rotL(0.42F, -18.54F, 0.0F, 0.0F),
                rotL(0.43F, -19.255F, 0.0F, 0.0F),
                rotL(0.45F, -20.745F, 0.0F, 0.0F),
                rotL(0.46F, -21.46F, 0.0F, 0.0F),
                rotL(0.47F, -22.119F, 0.0F, 0.0F),
                rotL(0.48F, -22.695F, 0.0F, 0.0F),
                rotL(0.49F, -23.172F, 0.0F, 0.0F),
                rotL(0.5F, -23.537F, 0.0F, 0.0F),
                rotL(0.51F, -23.787F, 0.0F, 0.0F)
            ));
        }
        private static void ch_20_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, -23.932F, 0.0F, 0.0F),
                rotL(0.53F, -23.991F, 0.0F, 0.0F),
                rotL(0.54F, -24.0F, 0.0F, 0.0F),
                rotL(0.55F, -23.977F, 0.0F, 0.0F),
                rotL(0.56F, -23.827F, 0.0F, 0.0F),
                rotL(0.57F, -23.454F, 0.0F, 0.0F),
                rotL(0.58F, -22.793F, 0.0F, 0.0F),
                rotL(0.59F, -21.806F, 0.0F, 0.0F),
                rotL(0.6F, -20.48F, 0.0F, 0.0F),
                rotL(0.61F, -18.824F, 0.0F, 0.0F),
                rotL(0.62F, -16.864F, 0.0F, 0.0F),
                rotL(0.63F, -14.643F, 0.0F, 0.0F),
                rotL(0.64F, -12.215F, 0.0F, 0.0F),
                rotL(0.65F, -9.644F, 0.0F, 0.0F),
                rotL(0.67F, -4.356F, 0.0F, 0.0F),
                rotL(0.68F, -1.785F, 0.0F, 0.0F),
                rotL(0.69F, 0.643F, 0.0F, 0.0F),
                rotL(0.7F, 2.864F, 0.0F, 0.0F),
                rotL(0.71F, 4.824F, 0.0F, 0.0F),
                rotL(0.72F, 6.48F, 0.0F, 0.0F),
                rotL(0.73F, 7.806F, 0.0F, 0.0F),
                rotL(0.74F, 8.793F, 0.0F, 0.0F),
                rotL(0.75F, 9.454F, 0.0F, 0.0F),
                rotL(0.76F, 9.827F, 0.0F, 0.0F),
                rotL(0.77F, 9.977F, 0.0F, 0.0F),
                rotL(0.78F, 10.0F, 0.0F, 0.0F),
                rotL(0.79F, 9.999F, 0.0F, 0.0F),
                rotL(0.8F, 9.99F, 0.0F, 0.0F),
                rotL(0.81F, 9.967F, 0.0F, 0.0F),
                rotL(0.82F, 9.925F, 0.0F, 0.0F),
                rotL(0.83F, 9.86F, 0.0F, 0.0F),
                rotL(0.84F, 9.767F, 0.0F, 0.0F),
                rotL(0.85F, 9.645F, 0.0F, 0.0F),
                rotL(0.86F, 9.491F, 0.0F, 0.0F),
                rotL(0.87F, 9.305F, 0.0F, 0.0F),
                rotL(0.88F, 9.086F, 0.0F, 0.0F),
                rotL(0.89F, 8.835F, 0.0F, 0.0F),
                rotL(0.9F, 8.553F, 0.0F, 0.0F),
                rotL(0.91F, 8.241F, 0.0F, 0.0F),
                rotL(0.92F, 7.901F, 0.0F, 0.0F),
                rotL(0.93F, 7.536F, 0.0F, 0.0F),
                rotL(0.94F, 7.149F, 0.0F, 0.0F),
                rotL(0.95F, 6.743F, 0.0F, 0.0F),
                rotL(0.96F, 6.321F, 0.0F, 0.0F),
                rotL(0.97F, 5.887F, 0.0F, 0.0F),
                rotL(1.01F, 4.113F, 0.0F, 0.0F),
                rotL(1.02F, 3.679F, 0.0F, 0.0F),
                rotL(1.03F, 3.257F, 0.0F, 0.0F),
                rotL(1.04F, 2.851F, 0.0F, 0.0F),
                rotL(1.05F, 2.464F, 0.0F, 0.0F)
            ));
        }
        private static void ch_20_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.06F, 2.099F, 0.0F, 0.0F),
                rotL(1.07F, 1.759F, 0.0F, 0.0F),
                rotL(1.08F, 1.447F, 0.0F, 0.0F),
                rotL(1.09F, 1.165F, 0.0F, 0.0F),
                rotL(1.1F, 0.914F, 0.0F, 0.0F),
                rotL(1.11F, 0.695F, 0.0F, 0.0F),
                rotL(1.12F, 0.509F, 0.0F, 0.0F),
                rotL(1.13F, 0.355F, 0.0F, 0.0F),
                rotL(1.14F, 0.233F, 0.0F, 0.0F),
                rotL(1.15F, 0.14F, 0.0F, 0.0F),
                rotL(1.16F, 0.075F, 0.0F, 0.0F),
                rotL(1.17F, 0.033F, 0.0F, 0.0F),
                rotL(1.18F, 0.01F, 0.0F, 0.0F),
                rotL(1.19F, 0.001F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_20(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(115);
            ch_20_p0(kfs);
            ch_20_p1(kfs);
            ch_20_p2(kfs);
            b.addAnimation("leg_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_21_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.002F, 0.0F, 0.0F),
                rotL(0.02F, 0.019F, 0.0F, 0.0F),
                rotL(0.03F, 0.06F, 0.0F, 0.0F),
                rotL(0.04F, 0.135F, 0.0F, 0.0F),
                rotL(0.05F, 0.252F, 0.0F, 0.0F),
                rotL(0.06F, 0.414F, 0.0F, 0.0F),
                rotL(0.07F, 0.625F, 0.0F, 0.0F),
                rotL(0.08F, 0.886F, 0.0F, 0.0F),
                rotL(0.09F, 1.196F, 0.0F, 0.0F),
                rotL(0.1F, 1.554F, 0.0F, 0.0F),
                rotL(0.11F, 1.956F, 0.0F, 0.0F),
                rotL(0.12F, 2.398F, 0.0F, 0.0F),
                rotL(0.13F, 2.874F, 0.0F, 0.0F),
                rotL(0.14F, 3.38F, 0.0F, 0.0F),
                rotL(0.15F, 3.907F, 0.0F, 0.0F),
                rotL(0.16F, 4.45F, 0.0F, 0.0F),
                rotL(0.18F, 5.55F, 0.0F, 0.0F),
                rotL(0.19F, 6.093F, 0.0F, 0.0F),
                rotL(0.2F, 6.62F, 0.0F, 0.0F),
                rotL(0.21F, 7.126F, 0.0F, 0.0F),
                rotL(0.22F, 7.602F, 0.0F, 0.0F),
                rotL(0.23F, 8.044F, 0.0F, 0.0F),
                rotL(0.24F, 8.446F, 0.0F, 0.0F),
                rotL(0.25F, 8.804F, 0.0F, 0.0F),
                rotL(0.26F, 9.114F, 0.0F, 0.0F),
                rotL(0.27F, 9.375F, 0.0F, 0.0F),
                rotL(0.28F, 9.586F, 0.0F, 0.0F),
                rotL(0.29F, 9.748F, 0.0F, 0.0F),
                rotL(0.3F, 9.865F, 0.0F, 0.0F),
                rotL(0.31F, 9.94F, 0.0F, 0.0F),
                rotL(0.32F, 9.981F, 0.0F, 0.0F),
                rotL(0.33F, 9.998F, 0.0F, 0.0F),
                rotL(0.34F, 10.0F, 0.0F, 0.0F),
                rotL(0.35F, 9.97F, 0.0F, 0.0F),
                rotL(0.36F, 9.777F, 0.0F, 0.0F),
                rotL(0.37F, 9.308F, 0.0F, 0.0F),
                rotL(0.38F, 8.494F, 0.0F, 0.0F),
                rotL(0.39F, 7.309F, 0.0F, 0.0F),
                rotL(0.4F, 5.76F, 0.0F, 0.0F),
                rotL(0.41F, 3.886F, 0.0F, 0.0F),
                rotL(0.42F, 1.747F, 0.0F, 0.0F),
                rotL(0.43F, -0.579F, 0.0F, 0.0F),
                rotL(0.45F, -5.421F, 0.0F, 0.0F),
                rotL(0.46F, -7.747F, 0.0F, 0.0F),
                rotL(0.47F, -9.886F, 0.0F, 0.0F),
                rotL(0.48F, -11.76F, 0.0F, 0.0F),
                rotL(0.49F, -13.309F, 0.0F, 0.0F),
                rotL(0.5F, -14.494F, 0.0F, 0.0F),
                rotL(0.51F, -15.308F, 0.0F, 0.0F)
            ));
        }
        private static void ch_21_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, -15.777F, 0.0F, 0.0F),
                rotL(0.53F, -15.97F, 0.0F, 0.0F),
                rotL(0.54F, -16.0F, 0.0F, 0.0F),
                rotL(0.55F, -15.995F, 0.0F, 0.0F),
                rotL(0.56F, -15.959F, 0.0F, 0.0F),
                rotL(0.57F, -15.872F, 0.0F, 0.0F),
                rotL(0.58F, -15.716F, 0.0F, 0.0F),
                rotL(0.59F, -15.484F, 0.0F, 0.0F),
                rotL(0.6F, -15.172F, 0.0F, 0.0F),
                rotL(0.61F, -14.782F, 0.0F, 0.0F),
                rotL(0.62F, -14.321F, 0.0F, 0.0F),
                rotL(0.63F, -13.798F, 0.0F, 0.0F),
                rotL(0.64F, -13.227F, 0.0F, 0.0F),
                rotL(0.65F, -12.622F, 0.0F, 0.0F),
                rotL(0.67F, -11.378F, 0.0F, 0.0F),
                rotL(0.68F, -10.773F, 0.0F, 0.0F),
                rotL(0.69F, -10.202F, 0.0F, 0.0F),
                rotL(0.7F, -9.679F, 0.0F, 0.0F),
                rotL(0.71F, -9.218F, 0.0F, 0.0F),
                rotL(0.72F, -8.828F, 0.0F, 0.0F),
                rotL(0.73F, -8.516F, 0.0F, 0.0F),
                rotL(0.74F, -8.284F, 0.0F, 0.0F),
                rotL(0.75F, -8.128F, 0.0F, 0.0F),
                rotL(0.76F, -8.041F, 0.0F, 0.0F),
                rotL(0.77F, -8.005F, 0.0F, 0.0F),
                rotL(0.79F, -7.999F, 0.0F, 0.0F),
                rotL(0.8F, -7.992F, 0.0F, 0.0F),
                rotL(0.81F, -7.974F, 0.0F, 0.0F),
                rotL(0.82F, -7.94F, 0.0F, 0.0F),
                rotL(0.83F, -7.888F, 0.0F, 0.0F),
                rotL(0.84F, -7.814F, 0.0F, 0.0F),
                rotL(0.85F, -7.716F, 0.0F, 0.0F),
                rotL(0.86F, -7.593F, 0.0F, 0.0F),
                rotL(0.87F, -7.444F, 0.0F, 0.0F),
                rotL(0.88F, -7.269F, 0.0F, 0.0F),
                rotL(0.89F, -7.068F, 0.0F, 0.0F),
                rotL(0.9F, -6.842F, 0.0F, 0.0F),
                rotL(0.91F, -6.593F, 0.0F, 0.0F),
                rotL(0.92F, -6.321F, 0.0F, 0.0F),
                rotL(0.93F, -6.029F, 0.0F, 0.0F),
                rotL(0.94F, -5.719F, 0.0F, 0.0F),
                rotL(0.95F, -5.394F, 0.0F, 0.0F),
                rotL(0.96F, -5.057F, 0.0F, 0.0F),
                rotL(0.97F, -4.71F, 0.0F, 0.0F),
                rotL(1.01F, -3.29F, 0.0F, 0.0F),
                rotL(1.02F, -2.943F, 0.0F, 0.0F),
                rotL(1.03F, -2.606F, 0.0F, 0.0F),
                rotL(1.04F, -2.281F, 0.0F, 0.0F),
                rotL(1.05F, -1.971F, 0.0F, 0.0F),
                rotL(1.06F, -1.679F, 0.0F, 0.0F)
            ));
        }
        private static void ch_21_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.07F, -1.407F, 0.0F, 0.0F),
                rotL(1.08F, -1.158F, 0.0F, 0.0F),
                rotL(1.09F, -0.932F, 0.0F, 0.0F),
                rotL(1.1F, -0.731F, 0.0F, 0.0F),
                rotL(1.11F, -0.556F, 0.0F, 0.0F),
                rotL(1.12F, -0.407F, 0.0F, 0.0F),
                rotL(1.13F, -0.284F, 0.0F, 0.0F),
                rotL(1.14F, -0.186F, 0.0F, 0.0F),
                rotL(1.15F, -0.112F, 0.0F, 0.0F),
                rotL(1.16F, -0.06F, 0.0F, 0.0F),
                rotL(1.17F, -0.026F, 0.0F, 0.0F),
                rotL(1.18F, -0.008F, 0.0F, 0.0F),
                rotL(1.19F, -0.001F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_21(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(114);
            ch_21_p0(kfs);
            ch_21_p1(kfs);
            ch_21_p2(kfs);
            b.addAnimation("shin_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_22_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.001F, 0.0F, 0.0F),
                rotL(0.02F, 0.011F, 0.0F, 0.0F),
                rotL(0.03F, 0.036F, 0.0F, 0.0F),
                rotL(0.04F, 0.081F, 0.0F, 0.0F),
                rotL(0.05F, 0.151F, 0.0F, 0.0F),
                rotL(0.06F, 0.249F, 0.0F, 0.0F),
                rotL(0.07F, 0.375F, 0.0F, 0.0F),
                rotL(0.08F, 0.532F, 0.0F, 0.0F),
                rotL(0.09F, 0.718F, 0.0F, 0.0F),
                rotL(0.1F, 0.932F, 0.0F, 0.0F),
                rotL(0.11F, 1.173F, 0.0F, 0.0F),
                rotL(0.12F, 1.439F, 0.0F, 0.0F),
                rotL(0.13F, 1.725F, 0.0F, 0.0F),
                rotL(0.14F, 2.028F, 0.0F, 0.0F),
                rotL(0.15F, 2.344F, 0.0F, 0.0F),
                rotL(0.19F, 3.656F, 0.0F, 0.0F),
                rotL(0.2F, 3.972F, 0.0F, 0.0F),
                rotL(0.21F, 4.275F, 0.0F, 0.0F),
                rotL(0.22F, 4.561F, 0.0F, 0.0F),
                rotL(0.23F, 4.827F, 0.0F, 0.0F),
                rotL(0.24F, 5.068F, 0.0F, 0.0F),
                rotL(0.25F, 5.282F, 0.0F, 0.0F),
                rotL(0.26F, 5.468F, 0.0F, 0.0F),
                rotL(0.27F, 5.625F, 0.0F, 0.0F),
                rotL(0.28F, 5.751F, 0.0F, 0.0F),
                rotL(0.29F, 5.849F, 0.0F, 0.0F),
                rotL(0.3F, 5.919F, 0.0F, 0.0F),
                rotL(0.31F, 5.964F, 0.0F, 0.0F),
                rotL(0.32F, 5.989F, 0.0F, 0.0F),
                rotL(0.33F, 5.999F, 0.0F, 0.0F),
                rotL(0.34F, 6.0F, 0.0F, 0.0F),
                rotL(0.35F, 6.025F, 0.0F, 0.0F),
                rotL(0.36F, 6.188F, 0.0F, 0.0F),
                rotL(0.37F, 6.585F, 0.0F, 0.0F),
                rotL(0.38F, 7.274F, 0.0F, 0.0F),
                rotL(0.39F, 8.277F, 0.0F, 0.0F),
                rotL(0.4F, 9.588F, 0.0F, 0.0F),
                rotL(0.41F, 11.174F, 0.0F, 0.0F),
                rotL(0.42F, 12.984F, 0.0F, 0.0F),
                rotL(0.43F, 14.951F, 0.0F, 0.0F),
                rotL(0.45F, 19.049F, 0.0F, 0.0F),
                rotL(0.46F, 21.016F, 0.0F, 0.0F),
                rotL(0.47F, 22.826F, 0.0F, 0.0F),
                rotL(0.48F, 24.412F, 0.0F, 0.0F),
                rotL(0.49F, 25.723F, 0.0F, 0.0F),
                rotL(0.5F, 26.726F, 0.0F, 0.0F),
                rotL(0.51F, 27.415F, 0.0F, 0.0F),
                rotL(0.52F, 27.812F, 0.0F, 0.0F),
                rotL(0.53F, 27.975F, 0.0F, 0.0F)
            ));
        }
        private static void ch_22_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.54F, 28.0F, 0.0F, 0.0F),
                rotL(0.55F, 27.98F, 0.0F, 0.0F),
                rotL(0.56F, 27.847F, 0.0F, 0.0F),
                rotL(0.57F, 27.518F, 0.0F, 0.0F),
                rotL(0.58F, 26.935F, 0.0F, 0.0F),
                rotL(0.59F, 26.064F, 0.0F, 0.0F),
                rotL(0.6F, 24.895F, 0.0F, 0.0F),
                rotL(0.61F, 23.433F, 0.0F, 0.0F),
                rotL(0.62F, 21.704F, 0.0F, 0.0F),
                rotL(0.63F, 19.744F, 0.0F, 0.0F),
                rotL(0.64F, 17.601F, 0.0F, 0.0F),
                rotL(0.65F, 15.333F, 0.0F, 0.0F),
                rotL(0.67F, 10.667F, 0.0F, 0.0F),
                rotL(0.68F, 8.399F, 0.0F, 0.0F),
                rotL(0.69F, 6.256F, 0.0F, 0.0F),
                rotL(0.7F, 4.296F, 0.0F, 0.0F),
                rotL(0.71F, 2.567F, 0.0F, 0.0F),
                rotL(0.72F, 1.105F, 0.0F, 0.0F),
                rotL(0.73F, -0.064F, 0.0F, 0.0F),
                rotL(0.74F, -0.935F, 0.0F, 0.0F),
                rotL(0.75F, -1.518F, 0.0F, 0.0F),
                rotL(0.76F, -1.847F, 0.0F, 0.0F),
                rotL(0.77F, -1.98F, 0.0F, 0.0F),
                rotL(0.78F, -2.0F, 0.0F, 0.0F),
                rotL(0.8F, -1.998F, 0.0F, 0.0F),
                rotL(0.82F, -1.985F, 0.0F, 0.0F),
                rotL(0.83F, -1.972F, 0.0F, 0.0F),
                rotL(0.84F, -1.953F, 0.0F, 0.0F),
                rotL(0.85F, -1.929F, 0.0F, 0.0F),
                rotL(0.86F, -1.898F, 0.0F, 0.0F),
                rotL(0.87F, -1.861F, 0.0F, 0.0F),
                rotL(0.88F, -1.817F, 0.0F, 0.0F),
                rotL(0.89F, -1.767F, 0.0F, 0.0F),
                rotL(0.9F, -1.711F, 0.0F, 0.0F),
                rotL(0.92F, -1.58F, 0.0F, 0.0F),
                rotL(0.94F, -1.43F, 0.0F, 0.0F),
                rotL(0.96F, -1.264F, 0.0F, 0.0F),
                rotL(1.02F, -0.736F, 0.0F, 0.0F),
                rotL(1.04F, -0.57F, 0.0F, 0.0F),
                rotL(1.06F, -0.42F, 0.0F, 0.0F),
                rotL(1.07F, -0.352F, 0.0F, 0.0F),
                rotL(1.08F, -0.289F, 0.0F, 0.0F),
                rotL(1.09F, -0.233F, 0.0F, 0.0F),
                rotL(1.1F, -0.183F, 0.0F, 0.0F),
                rotL(1.11F, -0.139F, 0.0F, 0.0F),
                rotL(1.12F, -0.102F, 0.0F, 0.0F),
                rotL(1.13F, -0.071F, 0.0F, 0.0F),
                rotL(1.15F, -0.028F, 0.0F, 0.0F),
                rotL(1.16F, -0.015F, 0.0F, 0.0F),
                rotL(1.18F, -0.002F, 0.0F, 0.0F)
            ));
        }
        private static void ch_22_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_22(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(101);
            ch_22_p0(kfs);
            ch_22_p1(kfs);
            ch_22_p2(kfs);
            b.addAnimation("paw_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_23_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.003F, 0.0F, 0.0F),
                rotL(0.02F, 0.026F, 0.0F, 0.0F),
                rotL(0.03F, 0.084F, 0.0F, 0.0F),
                rotL(0.04F, 0.19F, 0.0F, 0.0F),
                rotL(0.05F, 0.353F, 0.0F, 0.0F),
                rotL(0.06F, 0.58F, 0.0F, 0.0F),
                rotL(0.07F, 0.876F, 0.0F, 0.0F),
                rotL(0.08F, 1.241F, 0.0F, 0.0F),
                rotL(0.09F, 1.675F, 0.0F, 0.0F),
                rotL(0.1F, 2.175F, 0.0F, 0.0F),
                rotL(0.11F, 2.738F, 0.0F, 0.0F),
                rotL(0.12F, 3.357F, 0.0F, 0.0F),
                rotL(0.13F, 4.024F, 0.0F, 0.0F),
                rotL(0.14F, 4.731F, 0.0F, 0.0F),
                rotL(0.15F, 5.47F, 0.0F, 0.0F),
                rotL(0.16F, 6.23F, 0.0F, 0.0F),
                rotL(0.18F, 7.77F, 0.0F, 0.0F),
                rotL(0.19F, 8.53F, 0.0F, 0.0F),
                rotL(0.2F, 9.269F, 0.0F, 0.0F),
                rotL(0.21F, 9.976F, 0.0F, 0.0F),
                rotL(0.22F, 10.643F, 0.0F, 0.0F),
                rotL(0.23F, 11.262F, 0.0F, 0.0F),
                rotL(0.24F, 11.825F, 0.0F, 0.0F),
                rotL(0.25F, 12.325F, 0.0F, 0.0F),
                rotL(0.26F, 12.759F, 0.0F, 0.0F),
                rotL(0.27F, 13.124F, 0.0F, 0.0F),
                rotL(0.28F, 13.42F, 0.0F, 0.0F),
                rotL(0.29F, 13.647F, 0.0F, 0.0F),
                rotL(0.3F, 13.81F, 0.0F, 0.0F),
                rotL(0.31F, 13.916F, 0.0F, 0.0F),
                rotL(0.32F, 13.974F, 0.0F, 0.0F),
                rotL(0.33F, 13.997F, 0.0F, 0.0F),
                rotL(0.34F, 14.0F, 0.0F, 0.0F),
                rotL(0.35F, 14.014F, 0.0F, 0.0F),
                rotL(0.36F, 14.103F, 0.0F, 0.0F),
                rotL(0.37F, 14.319F, 0.0F, 0.0F),
                rotL(0.38F, 14.695F, 0.0F, 0.0F),
                rotL(0.39F, 15.242F, 0.0F, 0.0F),
                rotL(0.4F, 15.957F, 0.0F, 0.0F),
                rotL(0.41F, 16.822F, 0.0F, 0.0F),
                rotL(0.42F, 17.809F, 0.0F, 0.0F),
                rotL(0.43F, 18.882F, 0.0F, 0.0F),
                rotL(0.45F, 21.118F, 0.0F, 0.0F),
                rotL(0.46F, 22.191F, 0.0F, 0.0F),
                rotL(0.47F, 23.178F, 0.0F, 0.0F),
                rotL(0.48F, 24.043F, 0.0F, 0.0F),
                rotL(0.49F, 24.758F, 0.0F, 0.0F),
                rotL(0.5F, 25.305F, 0.0F, 0.0F),
                rotL(0.51F, 25.681F, 0.0F, 0.0F)
            ));
        }
        private static void ch_23_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, 25.897F, 0.0F, 0.0F),
                rotL(0.53F, 25.986F, 0.0F, 0.0F),
                rotL(0.54F, 26.0F, 0.0F, 0.0F),
                rotL(0.55F, 25.976F, 0.0F, 0.0F),
                rotL(0.56F, 25.817F, 0.0F, 0.0F),
                rotL(0.57F, 25.422F, 0.0F, 0.0F),
                rotL(0.58F, 24.722F, 0.0F, 0.0F),
                rotL(0.59F, 23.677F, 0.0F, 0.0F),
                rotL(0.6F, 22.273F, 0.0F, 0.0F),
                rotL(0.61F, 20.52F, 0.0F, 0.0F),
                rotL(0.62F, 18.444F, 0.0F, 0.0F),
                rotL(0.63F, 16.093F, 0.0F, 0.0F),
                rotL(0.64F, 13.522F, 0.0F, 0.0F),
                rotL(0.65F, 10.8F, 0.0F, 0.0F),
                rotL(0.67F, 5.2F, 0.0F, 0.0F),
                rotL(0.68F, 2.478F, 0.0F, 0.0F),
                rotL(0.69F, -0.093F, 0.0F, 0.0F),
                rotL(0.7F, -2.444F, 0.0F, 0.0F),
                rotL(0.71F, -4.52F, 0.0F, 0.0F),
                rotL(0.72F, -6.273F, 0.0F, 0.0F),
                rotL(0.73F, -7.677F, 0.0F, 0.0F),
                rotL(0.74F, -8.722F, 0.0F, 0.0F),
                rotL(0.75F, -9.422F, 0.0F, 0.0F),
                rotL(0.76F, -9.817F, 0.0F, 0.0F),
                rotL(0.77F, -9.976F, 0.0F, 0.0F),
                rotL(0.78F, -10.0F, 0.0F, 0.0F),
                rotL(0.79F, -9.999F, 0.0F, 0.0F),
                rotL(0.8F, -9.99F, 0.0F, 0.0F),
                rotL(0.81F, -9.967F, 0.0F, 0.0F),
                rotL(0.82F, -9.925F, 0.0F, 0.0F),
                rotL(0.83F, -9.86F, 0.0F, 0.0F),
                rotL(0.84F, -9.767F, 0.0F, 0.0F),
                rotL(0.85F, -9.645F, 0.0F, 0.0F),
                rotL(0.86F, -9.491F, 0.0F, 0.0F),
                rotL(0.87F, -9.305F, 0.0F, 0.0F),
                rotL(0.88F, -9.086F, 0.0F, 0.0F),
                rotL(0.89F, -8.835F, 0.0F, 0.0F),
                rotL(0.9F, -8.553F, 0.0F, 0.0F),
                rotL(0.91F, -8.241F, 0.0F, 0.0F),
                rotL(0.92F, -7.901F, 0.0F, 0.0F),
                rotL(0.93F, -7.536F, 0.0F, 0.0F),
                rotL(0.94F, -7.149F, 0.0F, 0.0F),
                rotL(0.95F, -6.743F, 0.0F, 0.0F),
                rotL(0.96F, -6.321F, 0.0F, 0.0F),
                rotL(0.97F, -5.887F, 0.0F, 0.0F),
                rotL(1.01F, -4.113F, 0.0F, 0.0F),
                rotL(1.02F, -3.679F, 0.0F, 0.0F),
                rotL(1.03F, -3.257F, 0.0F, 0.0F),
                rotL(1.04F, -2.851F, 0.0F, 0.0F),
                rotL(1.05F, -2.464F, 0.0F, 0.0F)
            ));
        }
        private static void ch_23_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.06F, -2.099F, 0.0F, 0.0F),
                rotL(1.07F, -1.759F, 0.0F, 0.0F),
                rotL(1.08F, -1.447F, 0.0F, 0.0F),
                rotL(1.09F, -1.165F, 0.0F, 0.0F),
                rotL(1.1F, -0.914F, 0.0F, 0.0F),
                rotL(1.11F, -0.695F, 0.0F, 0.0F),
                rotL(1.12F, -0.509F, 0.0F, 0.0F),
                rotL(1.13F, -0.355F, 0.0F, 0.0F),
                rotL(1.14F, -0.233F, 0.0F, 0.0F),
                rotL(1.15F, -0.14F, 0.0F, 0.0F),
                rotL(1.16F, -0.075F, 0.0F, 0.0F),
                rotL(1.17F, -0.033F, 0.0F, 0.0F),
                rotL(1.18F, -0.01F, 0.0F, 0.0F),
                rotL(1.19F, -0.001F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_23(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(115);
            ch_23_p0(kfs);
            ch_23_p1(kfs);
            ch_23_p2(kfs);
            b.addAnimation("leg_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_24_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, -0.002F, 0.0F, 0.0F),
                rotL(0.02F, -0.015F, 0.0F, 0.0F),
                rotL(0.03F, -0.048F, 0.0F, 0.0F),
                rotL(0.04F, -0.108F, 0.0F, 0.0F),
                rotL(0.05F, -0.202F, 0.0F, 0.0F),
                rotL(0.06F, -0.331F, 0.0F, 0.0F),
                rotL(0.07F, -0.5F, 0.0F, 0.0F),
                rotL(0.08F, -0.709F, 0.0F, 0.0F),
                rotL(0.09F, -0.957F, 0.0F, 0.0F),
                rotL(0.1F, -1.243F, 0.0F, 0.0F),
                rotL(0.11F, -1.565F, 0.0F, 0.0F),
                rotL(0.12F, -1.918F, 0.0F, 0.0F),
                rotL(0.13F, -2.299F, 0.0F, 0.0F),
                rotL(0.14F, -2.704F, 0.0F, 0.0F),
                rotL(0.15F, -3.126F, 0.0F, 0.0F),
                rotL(0.16F, -3.56F, 0.0F, 0.0F),
                rotL(0.18F, -4.44F, 0.0F, 0.0F),
                rotL(0.19F, -4.874F, 0.0F, 0.0F),
                rotL(0.2F, -5.296F, 0.0F, 0.0F),
                rotL(0.21F, -5.701F, 0.0F, 0.0F),
                rotL(0.22F, -6.082F, 0.0F, 0.0F),
                rotL(0.23F, -6.435F, 0.0F, 0.0F),
                rotL(0.24F, -6.757F, 0.0F, 0.0F),
                rotL(0.25F, -7.043F, 0.0F, 0.0F),
                rotL(0.26F, -7.291F, 0.0F, 0.0F),
                rotL(0.27F, -7.5F, 0.0F, 0.0F),
                rotL(0.28F, -7.669F, 0.0F, 0.0F),
                rotL(0.29F, -7.798F, 0.0F, 0.0F),
                rotL(0.3F, -7.892F, 0.0F, 0.0F),
                rotL(0.31F, -7.952F, 0.0F, 0.0F),
                rotL(0.32F, -7.985F, 0.0F, 0.0F),
                rotL(0.33F, -7.998F, 0.0F, 0.0F),
                rotL(0.34F, -8.0F, 0.0F, 0.0F),
                rotL(0.35F, -7.975F, 0.0F, 0.0F),
                rotL(0.36F, -7.812F, 0.0F, 0.0F),
                rotL(0.37F, -7.415F, 0.0F, 0.0F),
                rotL(0.38F, -6.726F, 0.0F, 0.0F),
                rotL(0.39F, -5.723F, 0.0F, 0.0F),
                rotL(0.4F, -4.412F, 0.0F, 0.0F),
                rotL(0.41F, -2.826F, 0.0F, 0.0F),
                rotL(0.42F, -1.016F, 0.0F, 0.0F),
                rotL(0.43F, 0.951F, 0.0F, 0.0F),
                rotL(0.45F, 5.049F, 0.0F, 0.0F),
                rotL(0.46F, 7.016F, 0.0F, 0.0F),
                rotL(0.47F, 8.826F, 0.0F, 0.0F),
                rotL(0.48F, 10.412F, 0.0F, 0.0F),
                rotL(0.49F, 11.723F, 0.0F, 0.0F),
                rotL(0.5F, 12.726F, 0.0F, 0.0F),
                rotL(0.51F, 13.415F, 0.0F, 0.0F)
            ));
        }
        private static void ch_24_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, 13.812F, 0.0F, 0.0F),
                rotL(0.53F, 13.975F, 0.0F, 0.0F),
                rotL(0.54F, 14.0F, 0.0F, 0.0F),
                rotL(0.55F, 13.996F, 0.0F, 0.0F),
                rotL(0.56F, 13.969F, 0.0F, 0.0F),
                rotL(0.57F, 13.904F, 0.0F, 0.0F),
                rotL(0.58F, 13.787F, 0.0F, 0.0F),
                rotL(0.59F, 13.613F, 0.0F, 0.0F),
                rotL(0.6F, 13.379F, 0.0F, 0.0F),
                rotL(0.61F, 13.087F, 0.0F, 0.0F),
                rotL(0.62F, 12.741F, 0.0F, 0.0F),
                rotL(0.63F, 12.349F, 0.0F, 0.0F),
                rotL(0.64F, 11.92F, 0.0F, 0.0F),
                rotL(0.65F, 11.467F, 0.0F, 0.0F),
                rotL(0.67F, 10.533F, 0.0F, 0.0F),
                rotL(0.68F, 10.08F, 0.0F, 0.0F),
                rotL(0.69F, 9.651F, 0.0F, 0.0F),
                rotL(0.7F, 9.259F, 0.0F, 0.0F),
                rotL(0.71F, 8.913F, 0.0F, 0.0F),
                rotL(0.72F, 8.621F, 0.0F, 0.0F),
                rotL(0.73F, 8.387F, 0.0F, 0.0F),
                rotL(0.74F, 8.213F, 0.0F, 0.0F),
                rotL(0.75F, 8.096F, 0.0F, 0.0F),
                rotL(0.76F, 8.031F, 0.0F, 0.0F),
                rotL(0.77F, 8.004F, 0.0F, 0.0F),
                rotL(0.79F, 7.999F, 0.0F, 0.0F),
                rotL(0.8F, 7.992F, 0.0F, 0.0F),
                rotL(0.81F, 7.974F, 0.0F, 0.0F),
                rotL(0.82F, 7.94F, 0.0F, 0.0F),
                rotL(0.83F, 7.888F, 0.0F, 0.0F),
                rotL(0.84F, 7.814F, 0.0F, 0.0F),
                rotL(0.85F, 7.716F, 0.0F, 0.0F),
                rotL(0.86F, 7.593F, 0.0F, 0.0F),
                rotL(0.87F, 7.444F, 0.0F, 0.0F),
                rotL(0.88F, 7.269F, 0.0F, 0.0F),
                rotL(0.89F, 7.068F, 0.0F, 0.0F),
                rotL(0.9F, 6.842F, 0.0F, 0.0F),
                rotL(0.91F, 6.593F, 0.0F, 0.0F),
                rotL(0.92F, 6.321F, 0.0F, 0.0F),
                rotL(0.93F, 6.029F, 0.0F, 0.0F),
                rotL(0.94F, 5.719F, 0.0F, 0.0F),
                rotL(0.95F, 5.394F, 0.0F, 0.0F),
                rotL(0.96F, 5.057F, 0.0F, 0.0F),
                rotL(0.97F, 4.71F, 0.0F, 0.0F),
                rotL(1.01F, 3.29F, 0.0F, 0.0F),
                rotL(1.02F, 2.943F, 0.0F, 0.0F),
                rotL(1.03F, 2.606F, 0.0F, 0.0F),
                rotL(1.04F, 2.281F, 0.0F, 0.0F),
                rotL(1.05F, 1.971F, 0.0F, 0.0F),
                rotL(1.06F, 1.679F, 0.0F, 0.0F)
            ));
        }
        private static void ch_24_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.07F, 1.407F, 0.0F, 0.0F),
                rotL(1.08F, 1.158F, 0.0F, 0.0F),
                rotL(1.09F, 0.932F, 0.0F, 0.0F),
                rotL(1.1F, 0.731F, 0.0F, 0.0F),
                rotL(1.11F, 0.556F, 0.0F, 0.0F),
                rotL(1.12F, 0.407F, 0.0F, 0.0F),
                rotL(1.13F, 0.284F, 0.0F, 0.0F),
                rotL(1.14F, 0.186F, 0.0F, 0.0F),
                rotL(1.15F, 0.112F, 0.0F, 0.0F),
                rotL(1.16F, 0.06F, 0.0F, 0.0F),
                rotL(1.17F, 0.026F, 0.0F, 0.0F),
                rotL(1.18F, 0.008F, 0.0F, 0.0F),
                rotL(1.19F, 0.001F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_24(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(114);
            ch_24_p0(kfs);
            ch_24_p1(kfs);
            ch_24_p2(kfs);
            b.addAnimation("shin_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_25_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, -0.001F, 0.0F, 0.0F),
                rotL(0.02F, -0.011F, 0.0F, 0.0F),
                rotL(0.03F, -0.036F, 0.0F, 0.0F),
                rotL(0.04F, -0.081F, 0.0F, 0.0F),
                rotL(0.05F, -0.151F, 0.0F, 0.0F),
                rotL(0.06F, -0.249F, 0.0F, 0.0F),
                rotL(0.07F, -0.375F, 0.0F, 0.0F),
                rotL(0.08F, -0.532F, 0.0F, 0.0F),
                rotL(0.09F, -0.718F, 0.0F, 0.0F),
                rotL(0.1F, -0.932F, 0.0F, 0.0F),
                rotL(0.11F, -1.173F, 0.0F, 0.0F),
                rotL(0.12F, -1.439F, 0.0F, 0.0F),
                rotL(0.13F, -1.725F, 0.0F, 0.0F),
                rotL(0.14F, -2.028F, 0.0F, 0.0F),
                rotL(0.15F, -2.344F, 0.0F, 0.0F),
                rotL(0.19F, -3.656F, 0.0F, 0.0F),
                rotL(0.2F, -3.972F, 0.0F, 0.0F),
                rotL(0.21F, -4.275F, 0.0F, 0.0F),
                rotL(0.22F, -4.561F, 0.0F, 0.0F),
                rotL(0.23F, -4.827F, 0.0F, 0.0F),
                rotL(0.24F, -5.068F, 0.0F, 0.0F),
                rotL(0.25F, -5.282F, 0.0F, 0.0F),
                rotL(0.26F, -5.468F, 0.0F, 0.0F),
                rotL(0.27F, -5.625F, 0.0F, 0.0F),
                rotL(0.28F, -5.751F, 0.0F, 0.0F),
                rotL(0.29F, -5.849F, 0.0F, 0.0F),
                rotL(0.3F, -5.919F, 0.0F, 0.0F),
                rotL(0.31F, -5.964F, 0.0F, 0.0F),
                rotL(0.32F, -5.989F, 0.0F, 0.0F),
                rotL(0.33F, -5.999F, 0.0F, 0.0F),
                rotL(0.34F, -6.0F, 0.0F, 0.0F),
                rotL(0.35F, -6.025F, 0.0F, 0.0F),
                rotL(0.36F, -6.188F, 0.0F, 0.0F),
                rotL(0.37F, -6.585F, 0.0F, 0.0F),
                rotL(0.38F, -7.274F, 0.0F, 0.0F),
                rotL(0.39F, -8.277F, 0.0F, 0.0F),
                rotL(0.4F, -9.588F, 0.0F, 0.0F),
                rotL(0.41F, -11.174F, 0.0F, 0.0F),
                rotL(0.42F, -12.984F, 0.0F, 0.0F),
                rotL(0.43F, -14.951F, 0.0F, 0.0F),
                rotL(0.45F, -19.049F, 0.0F, 0.0F),
                rotL(0.46F, -21.016F, 0.0F, 0.0F),
                rotL(0.47F, -22.826F, 0.0F, 0.0F),
                rotL(0.48F, -24.412F, 0.0F, 0.0F),
                rotL(0.49F, -25.723F, 0.0F, 0.0F),
                rotL(0.5F, -26.726F, 0.0F, 0.0F),
                rotL(0.51F, -27.415F, 0.0F, 0.0F),
                rotL(0.52F, -27.812F, 0.0F, 0.0F),
                rotL(0.53F, -27.975F, 0.0F, 0.0F)
            ));
        }
        private static void ch_25_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.54F, -28.0F, 0.0F, 0.0F),
                rotL(0.55F, -27.98F, 0.0F, 0.0F),
                rotL(0.56F, -27.847F, 0.0F, 0.0F),
                rotL(0.57F, -27.518F, 0.0F, 0.0F),
                rotL(0.58F, -26.935F, 0.0F, 0.0F),
                rotL(0.59F, -26.064F, 0.0F, 0.0F),
                rotL(0.6F, -24.895F, 0.0F, 0.0F),
                rotL(0.61F, -23.433F, 0.0F, 0.0F),
                rotL(0.62F, -21.704F, 0.0F, 0.0F),
                rotL(0.63F, -19.744F, 0.0F, 0.0F),
                rotL(0.64F, -17.601F, 0.0F, 0.0F),
                rotL(0.65F, -15.333F, 0.0F, 0.0F),
                rotL(0.67F, -10.667F, 0.0F, 0.0F),
                rotL(0.68F, -8.399F, 0.0F, 0.0F),
                rotL(0.69F, -6.256F, 0.0F, 0.0F),
                rotL(0.7F, -4.296F, 0.0F, 0.0F),
                rotL(0.71F, -2.567F, 0.0F, 0.0F),
                rotL(0.72F, -1.105F, 0.0F, 0.0F),
                rotL(0.73F, 0.064F, 0.0F, 0.0F),
                rotL(0.74F, 0.935F, 0.0F, 0.0F),
                rotL(0.75F, 1.518F, 0.0F, 0.0F),
                rotL(0.76F, 1.847F, 0.0F, 0.0F),
                rotL(0.77F, 1.98F, 0.0F, 0.0F),
                rotL(0.78F, 2.0F, 0.0F, 0.0F),
                rotL(0.8F, 1.998F, 0.0F, 0.0F),
                rotL(0.82F, 1.985F, 0.0F, 0.0F),
                rotL(0.83F, 1.972F, 0.0F, 0.0F),
                rotL(0.84F, 1.953F, 0.0F, 0.0F),
                rotL(0.85F, 1.929F, 0.0F, 0.0F),
                rotL(0.86F, 1.898F, 0.0F, 0.0F),
                rotL(0.87F, 1.861F, 0.0F, 0.0F),
                rotL(0.88F, 1.817F, 0.0F, 0.0F),
                rotL(0.89F, 1.767F, 0.0F, 0.0F),
                rotL(0.9F, 1.711F, 0.0F, 0.0F),
                rotL(0.92F, 1.58F, 0.0F, 0.0F),
                rotL(0.94F, 1.43F, 0.0F, 0.0F),
                rotL(0.96F, 1.264F, 0.0F, 0.0F),
                rotL(1.02F, 0.736F, 0.0F, 0.0F),
                rotL(1.04F, 0.57F, 0.0F, 0.0F),
                rotL(1.06F, 0.42F, 0.0F, 0.0F),
                rotL(1.07F, 0.352F, 0.0F, 0.0F),
                rotL(1.08F, 0.289F, 0.0F, 0.0F),
                rotL(1.09F, 0.233F, 0.0F, 0.0F),
                rotL(1.1F, 0.183F, 0.0F, 0.0F),
                rotL(1.11F, 0.139F, 0.0F, 0.0F),
                rotL(1.12F, 0.102F, 0.0F, 0.0F),
                rotL(1.13F, 0.071F, 0.0F, 0.0F),
                rotL(1.15F, 0.028F, 0.0F, 0.0F),
                rotL(1.16F, 0.015F, 0.0F, 0.0F),
                rotL(1.18F, 0.002F, 0.0F, 0.0F)
            ));
        }
        private static void ch_25_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_25(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(101);
            ch_25_p0(kfs);
            ch_25_p1(kfs);
            ch_25_p2(kfs);
            b.addAnimation("paw_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_26_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.003F, 0.0F, 0.0F),
                rotL(0.02F, 0.026F, 0.0F, 0.0F),
                rotL(0.03F, 0.084F, 0.0F, 0.0F),
                rotL(0.04F, 0.19F, 0.0F, 0.0F),
                rotL(0.05F, 0.353F, 0.0F, 0.0F),
                rotL(0.06F, 0.58F, 0.0F, 0.0F),
                rotL(0.07F, 0.876F, 0.0F, 0.0F),
                rotL(0.08F, 1.241F, 0.0F, 0.0F),
                rotL(0.09F, 1.675F, 0.0F, 0.0F),
                rotL(0.1F, 2.175F, 0.0F, 0.0F),
                rotL(0.11F, 2.738F, 0.0F, 0.0F),
                rotL(0.12F, 3.357F, 0.0F, 0.0F),
                rotL(0.13F, 4.024F, 0.0F, 0.0F),
                rotL(0.14F, 4.731F, 0.0F, 0.0F),
                rotL(0.15F, 5.47F, 0.0F, 0.0F),
                rotL(0.16F, 6.23F, 0.0F, 0.0F),
                rotL(0.18F, 7.77F, 0.0F, 0.0F),
                rotL(0.19F, 8.53F, 0.0F, 0.0F),
                rotL(0.2F, 9.269F, 0.0F, 0.0F),
                rotL(0.21F, 9.976F, 0.0F, 0.0F),
                rotL(0.22F, 10.643F, 0.0F, 0.0F),
                rotL(0.23F, 11.262F, 0.0F, 0.0F),
                rotL(0.24F, 11.825F, 0.0F, 0.0F),
                rotL(0.25F, 12.325F, 0.0F, 0.0F),
                rotL(0.26F, 12.759F, 0.0F, 0.0F),
                rotL(0.27F, 13.124F, 0.0F, 0.0F),
                rotL(0.28F, 13.42F, 0.0F, 0.0F),
                rotL(0.29F, 13.647F, 0.0F, 0.0F),
                rotL(0.3F, 13.81F, 0.0F, 0.0F),
                rotL(0.31F, 13.916F, 0.0F, 0.0F),
                rotL(0.32F, 13.974F, 0.0F, 0.0F),
                rotL(0.33F, 13.997F, 0.0F, 0.0F),
                rotL(0.34F, 14.0F, 0.0F, 0.0F),
                rotL(0.35F, 14.014F, 0.0F, 0.0F),
                rotL(0.36F, 14.103F, 0.0F, 0.0F),
                rotL(0.37F, 14.319F, 0.0F, 0.0F),
                rotL(0.38F, 14.695F, 0.0F, 0.0F),
                rotL(0.39F, 15.242F, 0.0F, 0.0F),
                rotL(0.4F, 15.957F, 0.0F, 0.0F),
                rotL(0.41F, 16.822F, 0.0F, 0.0F),
                rotL(0.42F, 17.809F, 0.0F, 0.0F),
                rotL(0.43F, 18.882F, 0.0F, 0.0F),
                rotL(0.45F, 21.118F, 0.0F, 0.0F),
                rotL(0.46F, 22.191F, 0.0F, 0.0F),
                rotL(0.47F, 23.178F, 0.0F, 0.0F),
                rotL(0.48F, 24.043F, 0.0F, 0.0F),
                rotL(0.49F, 24.758F, 0.0F, 0.0F),
                rotL(0.5F, 25.305F, 0.0F, 0.0F),
                rotL(0.51F, 25.681F, 0.0F, 0.0F)
            ));
        }
        private static void ch_26_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, 25.897F, 0.0F, 0.0F),
                rotL(0.53F, 25.986F, 0.0F, 0.0F),
                rotL(0.54F, 26.0F, 0.0F, 0.0F),
                rotL(0.55F, 25.976F, 0.0F, 0.0F),
                rotL(0.56F, 25.817F, 0.0F, 0.0F),
                rotL(0.57F, 25.422F, 0.0F, 0.0F),
                rotL(0.58F, 24.722F, 0.0F, 0.0F),
                rotL(0.59F, 23.677F, 0.0F, 0.0F),
                rotL(0.6F, 22.273F, 0.0F, 0.0F),
                rotL(0.61F, 20.52F, 0.0F, 0.0F),
                rotL(0.62F, 18.444F, 0.0F, 0.0F),
                rotL(0.63F, 16.093F, 0.0F, 0.0F),
                rotL(0.64F, 13.522F, 0.0F, 0.0F),
                rotL(0.65F, 10.8F, 0.0F, 0.0F),
                rotL(0.67F, 5.2F, 0.0F, 0.0F),
                rotL(0.68F, 2.478F, 0.0F, 0.0F),
                rotL(0.69F, -0.093F, 0.0F, 0.0F),
                rotL(0.7F, -2.444F, 0.0F, 0.0F),
                rotL(0.71F, -4.52F, 0.0F, 0.0F),
                rotL(0.72F, -6.273F, 0.0F, 0.0F),
                rotL(0.73F, -7.677F, 0.0F, 0.0F),
                rotL(0.74F, -8.722F, 0.0F, 0.0F),
                rotL(0.75F, -9.422F, 0.0F, 0.0F),
                rotL(0.76F, -9.817F, 0.0F, 0.0F),
                rotL(0.77F, -9.976F, 0.0F, 0.0F),
                rotL(0.78F, -10.0F, 0.0F, 0.0F),
                rotL(0.79F, -9.999F, 0.0F, 0.0F),
                rotL(0.8F, -9.99F, 0.0F, 0.0F),
                rotL(0.81F, -9.967F, 0.0F, 0.0F),
                rotL(0.82F, -9.925F, 0.0F, 0.0F),
                rotL(0.83F, -9.86F, 0.0F, 0.0F),
                rotL(0.84F, -9.767F, 0.0F, 0.0F),
                rotL(0.85F, -9.645F, 0.0F, 0.0F),
                rotL(0.86F, -9.491F, 0.0F, 0.0F),
                rotL(0.87F, -9.305F, 0.0F, 0.0F),
                rotL(0.88F, -9.086F, 0.0F, 0.0F),
                rotL(0.89F, -8.835F, 0.0F, 0.0F),
                rotL(0.9F, -8.553F, 0.0F, 0.0F),
                rotL(0.91F, -8.241F, 0.0F, 0.0F),
                rotL(0.92F, -7.901F, 0.0F, 0.0F),
                rotL(0.93F, -7.536F, 0.0F, 0.0F),
                rotL(0.94F, -7.149F, 0.0F, 0.0F),
                rotL(0.95F, -6.743F, 0.0F, 0.0F),
                rotL(0.96F, -6.321F, 0.0F, 0.0F),
                rotL(0.97F, -5.887F, 0.0F, 0.0F),
                rotL(1.01F, -4.113F, 0.0F, 0.0F),
                rotL(1.02F, -3.679F, 0.0F, 0.0F),
                rotL(1.03F, -3.257F, 0.0F, 0.0F),
                rotL(1.04F, -2.851F, 0.0F, 0.0F),
                rotL(1.05F, -2.464F, 0.0F, 0.0F)
            ));
        }
        private static void ch_26_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.06F, -2.099F, 0.0F, 0.0F),
                rotL(1.07F, -1.759F, 0.0F, 0.0F),
                rotL(1.08F, -1.447F, 0.0F, 0.0F),
                rotL(1.09F, -1.165F, 0.0F, 0.0F),
                rotL(1.1F, -0.914F, 0.0F, 0.0F),
                rotL(1.11F, -0.695F, 0.0F, 0.0F),
                rotL(1.12F, -0.509F, 0.0F, 0.0F),
                rotL(1.13F, -0.355F, 0.0F, 0.0F),
                rotL(1.14F, -0.233F, 0.0F, 0.0F),
                rotL(1.15F, -0.14F, 0.0F, 0.0F),
                rotL(1.16F, -0.075F, 0.0F, 0.0F),
                rotL(1.17F, -0.033F, 0.0F, 0.0F),
                rotL(1.18F, -0.01F, 0.0F, 0.0F),
                rotL(1.19F, -0.001F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_26(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(115);
            ch_26_p0(kfs);
            ch_26_p1(kfs);
            ch_26_p2(kfs);
            b.addAnimation("leg_br", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_27_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, -0.002F, 0.0F, 0.0F),
                rotL(0.02F, -0.015F, 0.0F, 0.0F),
                rotL(0.03F, -0.048F, 0.0F, 0.0F),
                rotL(0.04F, -0.108F, 0.0F, 0.0F),
                rotL(0.05F, -0.202F, 0.0F, 0.0F),
                rotL(0.06F, -0.331F, 0.0F, 0.0F),
                rotL(0.07F, -0.5F, 0.0F, 0.0F),
                rotL(0.08F, -0.709F, 0.0F, 0.0F),
                rotL(0.09F, -0.957F, 0.0F, 0.0F),
                rotL(0.1F, -1.243F, 0.0F, 0.0F),
                rotL(0.11F, -1.565F, 0.0F, 0.0F),
                rotL(0.12F, -1.918F, 0.0F, 0.0F),
                rotL(0.13F, -2.299F, 0.0F, 0.0F),
                rotL(0.14F, -2.704F, 0.0F, 0.0F),
                rotL(0.15F, -3.126F, 0.0F, 0.0F),
                rotL(0.16F, -3.56F, 0.0F, 0.0F),
                rotL(0.18F, -4.44F, 0.0F, 0.0F),
                rotL(0.19F, -4.874F, 0.0F, 0.0F),
                rotL(0.2F, -5.296F, 0.0F, 0.0F),
                rotL(0.21F, -5.701F, 0.0F, 0.0F),
                rotL(0.22F, -6.082F, 0.0F, 0.0F),
                rotL(0.23F, -6.435F, 0.0F, 0.0F),
                rotL(0.24F, -6.757F, 0.0F, 0.0F),
                rotL(0.25F, -7.043F, 0.0F, 0.0F),
                rotL(0.26F, -7.291F, 0.0F, 0.0F),
                rotL(0.27F, -7.5F, 0.0F, 0.0F),
                rotL(0.28F, -7.669F, 0.0F, 0.0F),
                rotL(0.29F, -7.798F, 0.0F, 0.0F),
                rotL(0.3F, -7.892F, 0.0F, 0.0F),
                rotL(0.31F, -7.952F, 0.0F, 0.0F),
                rotL(0.32F, -7.985F, 0.0F, 0.0F),
                rotL(0.33F, -7.998F, 0.0F, 0.0F),
                rotL(0.34F, -8.0F, 0.0F, 0.0F),
                rotL(0.35F, -7.975F, 0.0F, 0.0F),
                rotL(0.36F, -7.812F, 0.0F, 0.0F),
                rotL(0.37F, -7.415F, 0.0F, 0.0F),
                rotL(0.38F, -6.726F, 0.0F, 0.0F),
                rotL(0.39F, -5.723F, 0.0F, 0.0F),
                rotL(0.4F, -4.412F, 0.0F, 0.0F),
                rotL(0.41F, -2.826F, 0.0F, 0.0F),
                rotL(0.42F, -1.016F, 0.0F, 0.0F),
                rotL(0.43F, 0.951F, 0.0F, 0.0F),
                rotL(0.45F, 5.049F, 0.0F, 0.0F),
                rotL(0.46F, 7.016F, 0.0F, 0.0F),
                rotL(0.47F, 8.826F, 0.0F, 0.0F),
                rotL(0.48F, 10.412F, 0.0F, 0.0F),
                rotL(0.49F, 11.723F, 0.0F, 0.0F),
                rotL(0.5F, 12.726F, 0.0F, 0.0F),
                rotL(0.51F, 13.415F, 0.0F, 0.0F)
            ));
        }
        private static void ch_27_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.52F, 13.812F, 0.0F, 0.0F),
                rotL(0.53F, 13.975F, 0.0F, 0.0F),
                rotL(0.54F, 14.0F, 0.0F, 0.0F),
                rotL(0.55F, 13.996F, 0.0F, 0.0F),
                rotL(0.56F, 13.969F, 0.0F, 0.0F),
                rotL(0.57F, 13.904F, 0.0F, 0.0F),
                rotL(0.58F, 13.787F, 0.0F, 0.0F),
                rotL(0.59F, 13.613F, 0.0F, 0.0F),
                rotL(0.6F, 13.379F, 0.0F, 0.0F),
                rotL(0.61F, 13.087F, 0.0F, 0.0F),
                rotL(0.62F, 12.741F, 0.0F, 0.0F),
                rotL(0.63F, 12.349F, 0.0F, 0.0F),
                rotL(0.64F, 11.92F, 0.0F, 0.0F),
                rotL(0.65F, 11.467F, 0.0F, 0.0F),
                rotL(0.67F, 10.533F, 0.0F, 0.0F),
                rotL(0.68F, 10.08F, 0.0F, 0.0F),
                rotL(0.69F, 9.651F, 0.0F, 0.0F),
                rotL(0.7F, 9.259F, 0.0F, 0.0F),
                rotL(0.71F, 8.913F, 0.0F, 0.0F),
                rotL(0.72F, 8.621F, 0.0F, 0.0F),
                rotL(0.73F, 8.387F, 0.0F, 0.0F),
                rotL(0.74F, 8.213F, 0.0F, 0.0F),
                rotL(0.75F, 8.096F, 0.0F, 0.0F),
                rotL(0.76F, 8.031F, 0.0F, 0.0F),
                rotL(0.77F, 8.004F, 0.0F, 0.0F),
                rotL(0.79F, 7.999F, 0.0F, 0.0F),
                rotL(0.8F, 7.992F, 0.0F, 0.0F),
                rotL(0.81F, 7.974F, 0.0F, 0.0F),
                rotL(0.82F, 7.94F, 0.0F, 0.0F),
                rotL(0.83F, 7.888F, 0.0F, 0.0F),
                rotL(0.84F, 7.814F, 0.0F, 0.0F),
                rotL(0.85F, 7.716F, 0.0F, 0.0F),
                rotL(0.86F, 7.593F, 0.0F, 0.0F),
                rotL(0.87F, 7.444F, 0.0F, 0.0F),
                rotL(0.88F, 7.269F, 0.0F, 0.0F),
                rotL(0.89F, 7.068F, 0.0F, 0.0F),
                rotL(0.9F, 6.842F, 0.0F, 0.0F),
                rotL(0.91F, 6.593F, 0.0F, 0.0F),
                rotL(0.92F, 6.321F, 0.0F, 0.0F),
                rotL(0.93F, 6.029F, 0.0F, 0.0F),
                rotL(0.94F, 5.719F, 0.0F, 0.0F),
                rotL(0.95F, 5.394F, 0.0F, 0.0F),
                rotL(0.96F, 5.057F, 0.0F, 0.0F),
                rotL(0.97F, 4.71F, 0.0F, 0.0F),
                rotL(1.01F, 3.29F, 0.0F, 0.0F),
                rotL(1.02F, 2.943F, 0.0F, 0.0F),
                rotL(1.03F, 2.606F, 0.0F, 0.0F),
                rotL(1.04F, 2.281F, 0.0F, 0.0F),
                rotL(1.05F, 1.971F, 0.0F, 0.0F),
                rotL(1.06F, 1.679F, 0.0F, 0.0F)
            ));
        }
        private static void ch_27_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.07F, 1.407F, 0.0F, 0.0F),
                rotL(1.08F, 1.158F, 0.0F, 0.0F),
                rotL(1.09F, 0.932F, 0.0F, 0.0F),
                rotL(1.1F, 0.731F, 0.0F, 0.0F),
                rotL(1.11F, 0.556F, 0.0F, 0.0F),
                rotL(1.12F, 0.407F, 0.0F, 0.0F),
                rotL(1.13F, 0.284F, 0.0F, 0.0F),
                rotL(1.14F, 0.186F, 0.0F, 0.0F),
                rotL(1.15F, 0.112F, 0.0F, 0.0F),
                rotL(1.16F, 0.06F, 0.0F, 0.0F),
                rotL(1.17F, 0.026F, 0.0F, 0.0F),
                rotL(1.18F, 0.008F, 0.0F, 0.0F),
                rotL(1.19F, 0.001F, 0.0F, 0.0F),
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_27(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(114);
            ch_27_p0(kfs);
            ch_27_p1(kfs);
            ch_27_p2(kfs);
            b.addAnimation("shin_br", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_28_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, -0.001F, 0.0F, 0.0F),
                rotL(0.02F, -0.011F, 0.0F, 0.0F),
                rotL(0.03F, -0.036F, 0.0F, 0.0F),
                rotL(0.04F, -0.081F, 0.0F, 0.0F),
                rotL(0.05F, -0.151F, 0.0F, 0.0F),
                rotL(0.06F, -0.249F, 0.0F, 0.0F),
                rotL(0.07F, -0.375F, 0.0F, 0.0F),
                rotL(0.08F, -0.532F, 0.0F, 0.0F),
                rotL(0.09F, -0.718F, 0.0F, 0.0F),
                rotL(0.1F, -0.932F, 0.0F, 0.0F),
                rotL(0.11F, -1.173F, 0.0F, 0.0F),
                rotL(0.12F, -1.439F, 0.0F, 0.0F),
                rotL(0.13F, -1.725F, 0.0F, 0.0F),
                rotL(0.14F, -2.028F, 0.0F, 0.0F),
                rotL(0.15F, -2.344F, 0.0F, 0.0F),
                rotL(0.19F, -3.656F, 0.0F, 0.0F),
                rotL(0.2F, -3.972F, 0.0F, 0.0F),
                rotL(0.21F, -4.275F, 0.0F, 0.0F),
                rotL(0.22F, -4.561F, 0.0F, 0.0F),
                rotL(0.23F, -4.827F, 0.0F, 0.0F),
                rotL(0.24F, -5.068F, 0.0F, 0.0F),
                rotL(0.25F, -5.282F, 0.0F, 0.0F),
                rotL(0.26F, -5.468F, 0.0F, 0.0F),
                rotL(0.27F, -5.625F, 0.0F, 0.0F),
                rotL(0.28F, -5.751F, 0.0F, 0.0F),
                rotL(0.29F, -5.849F, 0.0F, 0.0F),
                rotL(0.3F, -5.919F, 0.0F, 0.0F),
                rotL(0.31F, -5.964F, 0.0F, 0.0F),
                rotL(0.32F, -5.989F, 0.0F, 0.0F),
                rotL(0.33F, -5.999F, 0.0F, 0.0F),
                rotL(0.34F, -6.0F, 0.0F, 0.0F),
                rotL(0.35F, -6.025F, 0.0F, 0.0F),
                rotL(0.36F, -6.188F, 0.0F, 0.0F),
                rotL(0.37F, -6.585F, 0.0F, 0.0F),
                rotL(0.38F, -7.274F, 0.0F, 0.0F),
                rotL(0.39F, -8.277F, 0.0F, 0.0F),
                rotL(0.4F, -9.588F, 0.0F, 0.0F),
                rotL(0.41F, -11.174F, 0.0F, 0.0F),
                rotL(0.42F, -12.984F, 0.0F, 0.0F),
                rotL(0.43F, -14.951F, 0.0F, 0.0F),
                rotL(0.45F, -19.049F, 0.0F, 0.0F),
                rotL(0.46F, -21.016F, 0.0F, 0.0F),
                rotL(0.47F, -22.826F, 0.0F, 0.0F),
                rotL(0.48F, -24.412F, 0.0F, 0.0F),
                rotL(0.49F, -25.723F, 0.0F, 0.0F),
                rotL(0.5F, -26.726F, 0.0F, 0.0F),
                rotL(0.51F, -27.415F, 0.0F, 0.0F),
                rotL(0.52F, -27.812F, 0.0F, 0.0F),
                rotL(0.53F, -27.975F, 0.0F, 0.0F)
            ));
        }
        private static void ch_28_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.54F, -28.0F, 0.0F, 0.0F),
                rotL(0.55F, -27.98F, 0.0F, 0.0F),
                rotL(0.56F, -27.847F, 0.0F, 0.0F),
                rotL(0.57F, -27.518F, 0.0F, 0.0F),
                rotL(0.58F, -26.935F, 0.0F, 0.0F),
                rotL(0.59F, -26.064F, 0.0F, 0.0F),
                rotL(0.6F, -24.895F, 0.0F, 0.0F),
                rotL(0.61F, -23.433F, 0.0F, 0.0F),
                rotL(0.62F, -21.704F, 0.0F, 0.0F),
                rotL(0.63F, -19.744F, 0.0F, 0.0F),
                rotL(0.64F, -17.601F, 0.0F, 0.0F),
                rotL(0.65F, -15.333F, 0.0F, 0.0F),
                rotL(0.67F, -10.667F, 0.0F, 0.0F),
                rotL(0.68F, -8.399F, 0.0F, 0.0F),
                rotL(0.69F, -6.256F, 0.0F, 0.0F),
                rotL(0.7F, -4.296F, 0.0F, 0.0F),
                rotL(0.71F, -2.567F, 0.0F, 0.0F),
                rotL(0.72F, -1.105F, 0.0F, 0.0F),
                rotL(0.73F, 0.064F, 0.0F, 0.0F),
                rotL(0.74F, 0.935F, 0.0F, 0.0F),
                rotL(0.75F, 1.518F, 0.0F, 0.0F),
                rotL(0.76F, 1.847F, 0.0F, 0.0F),
                rotL(0.77F, 1.98F, 0.0F, 0.0F),
                rotL(0.78F, 2.0F, 0.0F, 0.0F),
                rotL(0.8F, 1.998F, 0.0F, 0.0F),
                rotL(0.82F, 1.985F, 0.0F, 0.0F),
                rotL(0.83F, 1.972F, 0.0F, 0.0F),
                rotL(0.84F, 1.953F, 0.0F, 0.0F),
                rotL(0.85F, 1.929F, 0.0F, 0.0F),
                rotL(0.86F, 1.898F, 0.0F, 0.0F),
                rotL(0.87F, 1.861F, 0.0F, 0.0F),
                rotL(0.88F, 1.817F, 0.0F, 0.0F),
                rotL(0.89F, 1.767F, 0.0F, 0.0F),
                rotL(0.9F, 1.711F, 0.0F, 0.0F),
                rotL(0.92F, 1.58F, 0.0F, 0.0F),
                rotL(0.94F, 1.43F, 0.0F, 0.0F),
                rotL(0.96F, 1.264F, 0.0F, 0.0F),
                rotL(1.02F, 0.736F, 0.0F, 0.0F),
                rotL(1.04F, 0.57F, 0.0F, 0.0F),
                rotL(1.06F, 0.42F, 0.0F, 0.0F),
                rotL(1.07F, 0.352F, 0.0F, 0.0F),
                rotL(1.08F, 0.289F, 0.0F, 0.0F),
                rotL(1.09F, 0.233F, 0.0F, 0.0F),
                rotL(1.1F, 0.183F, 0.0F, 0.0F),
                rotL(1.11F, 0.139F, 0.0F, 0.0F),
                rotL(1.12F, 0.102F, 0.0F, 0.0F),
                rotL(1.13F, 0.071F, 0.0F, 0.0F),
                rotL(1.15F, 0.028F, 0.0F, 0.0F),
                rotL(1.16F, 0.015F, 0.0F, 0.0F),
                rotL(1.18F, 0.002F, 0.0F, 0.0F)
            ));
        }
        private static void ch_28_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.2F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_28(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(101);
            ch_28_p0(kfs);
            ch_28_p1(kfs);
            ch_28_p2(kfs);
            b.addAnimation("paw_br", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        static AnimationDefinition create() {
            AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(1.2F);
            ch_0(b);
            ch_1(b);
            ch_2(b);
            ch_3(b);
            ch_4(b);
            ch_5(b);
            ch_6(b);
            ch_7(b);
            ch_8(b);
            ch_9(b);
            ch_10(b);
            ch_11(b);
            ch_12(b);
            ch_13(b);
            ch_14(b);
            ch_15(b);
            ch_16(b);
            ch_17(b);
            ch_18(b);
            ch_19(b);
            ch_20(b);
            ch_21(b);
            ch_22(b);
            ch_23(b);
            ch_24(b);
            ch_25(b);
            ch_26(b);
            ch_27(b);
            ch_28(b);
            return b.build();
        }
    }

    private static final class BlinkOutAnimBuilder {
        private static void ch_0_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.011F, 0.0F, 0.018F),
                rotL(0.02F, 0.08F, 0.0F, 0.128F),
                rotL(0.03F, 0.244F, 0.0F, 0.39F),
                rotL(0.04F, 0.518F, 0.0F, 0.828F),
                rotL(0.05F, 0.9F, 0.0F, 1.44F),
                rotL(0.06F, 1.376F, 0.0F, 2.202F),
                rotL(0.07F, 1.92F, 0.0F, 3.072F),
                rotL(0.09F, 3.08F, 0.0F, 4.928F),
                rotL(0.1F, 3.624F, 0.0F, 5.798F),
                rotL(0.11F, 4.1F, 0.0F, 6.56F),
                rotL(0.12F, 4.482F, 0.0F, 7.172F),
                rotL(0.13F, 4.756F, 0.0F, 7.61F),
                rotL(0.14F, 4.92F, 0.0F, 7.872F),
                rotL(0.15F, 4.989F, 0.0F, 7.982F),
                rotL(0.16F, 5.0F, 0.0F, 8.0F),
                rotL(0.17F, 4.998F, 0.0F, 7.995F),
                rotL(0.18F, 4.981F, 0.0F, 7.96F),
                rotL(0.19F, 4.939F, 0.0F, 7.871F),
                rotL(0.2F, 4.862F, 0.0F, 7.706F),
                rotL(0.21F, 4.742F, 0.0F, 7.449F),
                rotL(0.22F, 4.572F, 0.0F, 7.087F),
                rotL(0.23F, 4.349F, 0.0F, 6.612F),
                rotL(0.24F, 4.071F, 0.0F, 6.018F),
                rotL(0.25F, 3.736F, 0.0F, 5.303F),
                rotL(0.26F, 3.344F, 0.0F, 4.467F),
                rotL(0.27F, 2.898F, 0.0F, 3.515F),
                rotL(0.28F, 2.399F, 0.0F, 2.451F),
                rotL(0.29F, 1.852F, 0.0F, 1.284F),
                rotL(0.3F, 1.261F, 0.0F, 0.023F),
                rotL(0.31F, 0.632F, 0.0F, -1.319F),
                rotL(0.32F, -0.03F, 0.0F, -2.73F),
                rotL(0.33F, -0.717F, 0.0F, -4.196F),
                rotL(0.34F, -1.423F, 0.0F, -5.701F),
                rotL(0.35F, -2.14F, 0.0F, -7.231F),
                rotL(0.36F, -2.86F, 0.0F, -8.769F),
                rotL(0.37F, -3.577F, 0.0F, -10.299F),
                rotL(0.38F, -4.283F, 0.0F, -11.804F),
                rotL(0.39F, -4.97F, 0.0F, -13.27F),
                rotL(0.4F, -5.632F, 0.0F, -14.681F),
                rotL(0.41F, -6.261F, 0.0F, -16.023F),
                rotL(0.42F, -6.852F, 0.0F, -17.284F),
                rotL(0.43F, -7.399F, 0.0F, -18.451F),
                rotL(0.44F, -7.898F, 0.0F, -19.515F),
                rotL(0.45F, -8.344F, 0.0F, -20.467F),
                rotL(0.46F, -8.736F, 0.0F, -21.303F),
                rotL(0.47F, -9.071F, 0.0F, -22.018F),
                rotL(0.48F, -9.349F, 0.0F, -22.612F),
                rotL(0.49F, -9.572F, 0.0F, -23.087F),
                rotL(0.5F, -9.742F, 0.0F, -23.449F)
            ));
        }
        private static void ch_0_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.51F, -9.862F, 0.0F, -23.706F),
                rotL(0.52F, -9.939F, 0.0F, -23.871F),
                rotL(0.53F, -9.981F, 0.0F, -23.96F),
                rotL(0.54F, -9.998F, 0.0F, -23.995F),
                rotL(0.55F, -10.0F, 0.0F, -24.0F)
            ));
        }
        private static void ch_0(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(55);
            ch_0_p0(kfs);
            ch_0_p1(kfs);
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_1(AnimationDefinition.Builder b) {
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                posL(0.0F, 0.0F, 0.0F, 0.0F),
                posL(0.01F, 0.0F, 0.026F, 0.001F),
                posL(0.02F, 0.0F, 0.067F, 0.006F),
                posL(0.03F, 0.0F, 0.166F, 0.02F),
                posL(0.04F, 0.0F, 0.321F, 0.041F),
                posL(0.05F, 0.0F, 0.549F, 0.072F),
                posL(0.06F, 0.0F, 0.837F, 0.11F),
                posL(0.07F, 0.0F, 1.161F, 0.154F),
                posL(0.08F, 0.0F, 1.508F, 0.2F),
                posL(0.09F, 0.0F, 1.871F, 0.246F),
                posL(0.1F, 0.0F, 2.219F, 0.29F),
                posL(0.11F, 0.0F, 2.533F, 0.328F),
                posL(0.12F, 0.0F, 2.784F, 0.359F),
                posL(0.13F, 0.0F, 2.955F, 0.38F),
                posL(0.14F, 0.0F, 3.066F, 0.394F),
                posL(0.15F, 0.0F, 3.112F, 0.399F),
                posL(0.17F, 0.0F, 3.115F, 0.4F),
                posL(0.18F, 0.0F, 3.098F, 0.397F),
                posL(0.19F, 0.0F, 3.039F, 0.39F),
                posL(0.2F, 0.0F, 2.955F, 0.378F),
                posL(0.21F, 0.0F, 2.802F, 0.359F),
                posL(0.22F, 0.0F, 2.599F, 0.332F),
                posL(0.23F, 0.0F, 2.343F, 0.296F),
                posL(0.24F, 0.0F, 2.007F, 0.251F),
                posL(0.25F, 0.0F, 1.872F, 0.198F),
                posL(0.26F, 0.0F, 1.91F, 0.135F),
                posL(0.27F, 0.0F, 1.953F, 0.064F),
                posL(0.28F, 0.0F, 2.001F, -0.016F),
                posL(0.29F, 0.0F, 2.054F, -0.104F),
                posL(0.3F, 0.0F, 2.111F, -0.198F),
                posL(0.31F, 0.0F, 2.172F, -0.299F),
                posL(0.33F, 0.0F, 2.303F, -0.515F),
                posL(0.38F, 0.0F, 2.647F, -1.085F),
                posL(0.4F, 0.0F, 2.778F, -1.301F),
                posL(0.41F, 0.0F, 2.839F, -1.402F),
                posL(0.42F, 0.0F, 2.896F, -1.496F),
                posL(0.43F, 0.0F, 2.949F, -1.584F),
                posL(0.44F, 0.0F, 2.997F, -1.664F),
                posL(0.45F, 0.0F, 3.04F, -1.735F),
                posL(0.46F, 0.0F, 3.078F, -1.798F),
                posL(0.47F, 0.0F, 3.11F, -1.851F),
                posL(0.48F, 0.0F, 3.137F, -1.896F),
                posL(0.49F, 0.0F, 3.159F, -1.932F),
                posL(0.5F, 0.0F, 3.175F, -1.959F),
                posL(0.51F, 0.0F, 3.187F, -1.978F),
                posL(0.53F, 0.0F, 3.198F, -1.997F),
                posL(0.55F, 0.0F, 3.2F, -2.0F)
            ));
        }
        private static void ch_2(AnimationDefinition.Builder b) {
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.SCALE,
                sclL(0.0F, 1.0F, 1.0F, 1.0F),
                sclL(0.02F, 1.002F, 1.002F, 1.002F),
                sclL(0.04F, 1.014F, 1.014F, 1.014F),
                sclL(0.11F, 1.115F, 1.115F, 1.115F),
                sclL(0.13F, 1.133F, 1.133F, 1.133F),
                sclL(0.18F, 1.139F, 1.139F, 1.139F),
                sclL(0.2F, 1.13F, 1.13F, 1.13F),
                sclL(0.22F, 1.107F, 1.107F, 1.107F),
                sclL(0.23F, 1.091F, 1.091F, 1.091F),
                sclL(0.25F, 1.044F, 1.044F, 1.044F),
                sclL(0.27F, 0.98F, 0.98F, 0.98F),
                sclL(0.29F, 0.901F, 0.901F, 0.901F),
                sclL(0.32F, 0.758F, 0.758F, 0.758F),
                sclL(0.39F, 0.382F, 0.382F, 0.382F),
                sclL(0.41F, 0.284F, 0.284F, 0.284F),
                sclL(0.43F, 0.198F, 0.198F, 0.198F),
                sclL(0.45F, 0.126F, 0.126F, 0.126F),
                sclL(0.47F, 0.071F, 0.071F, 0.071F),
                sclL(0.48F, 0.049F, 0.049F, 0.049F),
                sclL(0.5F, 0.02F, 0.02F, 0.02F),
                sclL(0.51F, 0.01F, 0.01F, 0.01F),
                sclL(0.55F, 0.01F, 0.01F, 0.01F)
            ));
        }
        private static void ch_3(AnimationDefinition.Builder b) {
            b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_4(AnimationDefinition.Builder b) {
            b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.POSITION,
                posL(0.0F, 0.0F, 0.0F, 0.0F),
                posL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_5(AnimationDefinition.Builder b) {
            b.addAnimation("mid_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_6(AnimationDefinition.Builder b) {
            b.addAnimation("pelvis_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_7(AnimationDefinition.Builder b) {
            b.addAnimation("neck_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8(AnimationDefinition.Builder b) {
            b.addAnimation("head_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, -0.053F, 0.0F, 0.0F),
                rotL(0.02F, -0.385F, 0.0F, 0.0F),
                rotL(0.03F, -1.17F, 0.0F, 0.0F),
                rotL(0.04F, -2.484F, 0.0F, 0.0F),
                rotL(0.05F, -4.32F, 0.0F, 0.0F),
                rotL(0.06F, -6.605F, 0.0F, 0.0F),
                rotL(0.07F, -9.217F, 0.0F, 0.0F),
                rotL(0.09F, -14.783F, 0.0F, 0.0F),
                rotL(0.1F, -17.395F, 0.0F, 0.0F),
                rotL(0.11F, -19.68F, 0.0F, 0.0F),
                rotL(0.12F, -21.516F, 0.0F, 0.0F),
                rotL(0.13F, -22.83F, 0.0F, 0.0F),
                rotL(0.14F, -23.615F, 0.0F, 0.0F),
                rotL(0.15F, -23.947F, 0.0F, 0.0F),
                rotL(0.16F, -24.0F, 0.0F, 0.0F),
                rotL(0.17F, -23.992F, 0.0F, 0.0F),
                rotL(0.18F, -23.94F, 0.0F, 0.0F),
                rotL(0.19F, -23.806F, 0.0F, 0.0F),
                rotL(0.2F, -23.559F, 0.0F, 0.0F),
                rotL(0.21F, -23.173F, 0.0F, 0.0F),
                rotL(0.22F, -22.631F, 0.0F, 0.0F),
                rotL(0.23F, -21.918F, 0.0F, 0.0F),
                rotL(0.24F, -21.027F, 0.0F, 0.0F),
                rotL(0.25F, -19.955F, 0.0F, 0.0F),
                rotL(0.26F, -18.701F, 0.0F, 0.0F),
                rotL(0.27F, -17.272F, 0.0F, 0.0F),
                rotL(0.28F, -15.677F, 0.0F, 0.0F),
                rotL(0.29F, -13.926F, 0.0F, 0.0F),
                rotL(0.3F, -12.035F, 0.0F, 0.0F),
                rotL(0.31F, -10.022F, 0.0F, 0.0F),
                rotL(0.32F, -7.905F, 0.0F, 0.0F),
                rotL(0.33F, -5.706F, 0.0F, 0.0F),
                rotL(0.34F, -3.448F, 0.0F, 0.0F),
                rotL(0.35F, -1.153F, 0.0F, 0.0F),
                rotL(0.36F, 1.153F, 0.0F, 0.0F),
                rotL(0.37F, 3.448F, 0.0F, 0.0F),
                rotL(0.38F, 5.706F, 0.0F, 0.0F),
                rotL(0.39F, 7.905F, 0.0F, 0.0F),
                rotL(0.4F, 10.022F, 0.0F, 0.0F),
                rotL(0.41F, 12.035F, 0.0F, 0.0F),
                rotL(0.42F, 13.926F, 0.0F, 0.0F),
                rotL(0.43F, 15.677F, 0.0F, 0.0F),
                rotL(0.44F, 17.272F, 0.0F, 0.0F),
                rotL(0.45F, 18.701F, 0.0F, 0.0F),
                rotL(0.46F, 19.955F, 0.0F, 0.0F),
                rotL(0.47F, 21.027F, 0.0F, 0.0F),
                rotL(0.48F, 21.918F, 0.0F, 0.0F),
                rotL(0.49F, 22.631F, 0.0F, 0.0F),
                rotL(0.5F, 23.173F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.51F, 23.559F, 0.0F, 0.0F),
                rotL(0.52F, 23.806F, 0.0F, 0.0F),
                rotL(0.53F, 23.94F, 0.0F, 0.0F),
                rotL(0.54F, 23.992F, 0.0F, 0.0F),
                rotL(0.55F, 24.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(55);
            ch_9_p0(kfs);
            ch_9_p1(kfs);
            b.addAnimation("jaw_ul_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_10_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, -0.053F, 0.0F, 0.0F),
                rotL(0.02F, -0.385F, 0.0F, 0.0F),
                rotL(0.03F, -1.17F, 0.0F, 0.0F),
                rotL(0.04F, -2.484F, 0.0F, 0.0F),
                rotL(0.05F, -4.32F, 0.0F, 0.0F),
                rotL(0.06F, -6.605F, 0.0F, 0.0F),
                rotL(0.07F, -9.217F, 0.0F, 0.0F),
                rotL(0.09F, -14.783F, 0.0F, 0.0F),
                rotL(0.1F, -17.395F, 0.0F, 0.0F),
                rotL(0.11F, -19.68F, 0.0F, 0.0F),
                rotL(0.12F, -21.516F, 0.0F, 0.0F),
                rotL(0.13F, -22.83F, 0.0F, 0.0F),
                rotL(0.14F, -23.615F, 0.0F, 0.0F),
                rotL(0.15F, -23.947F, 0.0F, 0.0F),
                rotL(0.16F, -24.0F, 0.0F, 0.0F),
                rotL(0.17F, -23.992F, 0.0F, 0.0F),
                rotL(0.18F, -23.94F, 0.0F, 0.0F),
                rotL(0.19F, -23.806F, 0.0F, 0.0F),
                rotL(0.2F, -23.559F, 0.0F, 0.0F),
                rotL(0.21F, -23.173F, 0.0F, 0.0F),
                rotL(0.22F, -22.631F, 0.0F, 0.0F),
                rotL(0.23F, -21.918F, 0.0F, 0.0F),
                rotL(0.24F, -21.027F, 0.0F, 0.0F),
                rotL(0.25F, -19.955F, 0.0F, 0.0F),
                rotL(0.26F, -18.701F, 0.0F, 0.0F),
                rotL(0.27F, -17.272F, 0.0F, 0.0F),
                rotL(0.28F, -15.677F, 0.0F, 0.0F),
                rotL(0.29F, -13.926F, 0.0F, 0.0F),
                rotL(0.3F, -12.035F, 0.0F, 0.0F),
                rotL(0.31F, -10.022F, 0.0F, 0.0F),
                rotL(0.32F, -7.905F, 0.0F, 0.0F),
                rotL(0.33F, -5.706F, 0.0F, 0.0F),
                rotL(0.34F, -3.448F, 0.0F, 0.0F),
                rotL(0.35F, -1.153F, 0.0F, 0.0F),
                rotL(0.36F, 1.153F, 0.0F, 0.0F),
                rotL(0.37F, 3.448F, 0.0F, 0.0F),
                rotL(0.38F, 5.706F, 0.0F, 0.0F),
                rotL(0.39F, 7.905F, 0.0F, 0.0F),
                rotL(0.4F, 10.022F, 0.0F, 0.0F),
                rotL(0.41F, 12.035F, 0.0F, 0.0F),
                rotL(0.42F, 13.926F, 0.0F, 0.0F),
                rotL(0.43F, 15.677F, 0.0F, 0.0F),
                rotL(0.44F, 17.272F, 0.0F, 0.0F),
                rotL(0.45F, 18.701F, 0.0F, 0.0F),
                rotL(0.46F, 19.955F, 0.0F, 0.0F),
                rotL(0.47F, 21.027F, 0.0F, 0.0F),
                rotL(0.48F, 21.918F, 0.0F, 0.0F),
                rotL(0.49F, 22.631F, 0.0F, 0.0F),
                rotL(0.5F, 23.173F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.51F, 23.559F, 0.0F, 0.0F),
                rotL(0.52F, 23.806F, 0.0F, 0.0F),
                rotL(0.53F, 23.94F, 0.0F, 0.0F),
                rotL(0.54F, 23.992F, 0.0F, 0.0F),
                rotL(0.55F, 24.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(55);
            ch_10_p0(kfs);
            ch_10_p1(kfs);
            b.addAnimation("jaw_ur_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_11_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, -0.053F, 0.0F, 0.0F),
                rotL(0.02F, -0.385F, 0.0F, 0.0F),
                rotL(0.03F, -1.17F, 0.0F, 0.0F),
                rotL(0.04F, -2.484F, 0.0F, 0.0F),
                rotL(0.05F, -4.32F, 0.0F, 0.0F),
                rotL(0.06F, -6.605F, 0.0F, 0.0F),
                rotL(0.07F, -9.217F, 0.0F, 0.0F),
                rotL(0.09F, -14.783F, 0.0F, 0.0F),
                rotL(0.1F, -17.395F, 0.0F, 0.0F),
                rotL(0.11F, -19.68F, 0.0F, 0.0F),
                rotL(0.12F, -21.516F, 0.0F, 0.0F),
                rotL(0.13F, -22.83F, 0.0F, 0.0F),
                rotL(0.14F, -23.615F, 0.0F, 0.0F),
                rotL(0.15F, -23.947F, 0.0F, 0.0F),
                rotL(0.16F, -24.0F, 0.0F, 0.0F),
                rotL(0.17F, -23.992F, 0.0F, 0.0F),
                rotL(0.18F, -23.94F, 0.0F, 0.0F),
                rotL(0.19F, -23.806F, 0.0F, 0.0F),
                rotL(0.2F, -23.559F, 0.0F, 0.0F),
                rotL(0.21F, -23.173F, 0.0F, 0.0F),
                rotL(0.22F, -22.631F, 0.0F, 0.0F),
                rotL(0.23F, -21.918F, 0.0F, 0.0F),
                rotL(0.24F, -21.027F, 0.0F, 0.0F),
                rotL(0.25F, -19.955F, 0.0F, 0.0F),
                rotL(0.26F, -18.701F, 0.0F, 0.0F),
                rotL(0.27F, -17.272F, 0.0F, 0.0F),
                rotL(0.28F, -15.677F, 0.0F, 0.0F),
                rotL(0.29F, -13.926F, 0.0F, 0.0F),
                rotL(0.3F, -12.035F, 0.0F, 0.0F),
                rotL(0.31F, -10.022F, 0.0F, 0.0F),
                rotL(0.32F, -7.905F, 0.0F, 0.0F),
                rotL(0.33F, -5.706F, 0.0F, 0.0F),
                rotL(0.34F, -3.448F, 0.0F, 0.0F),
                rotL(0.35F, -1.153F, 0.0F, 0.0F),
                rotL(0.36F, 1.153F, 0.0F, 0.0F),
                rotL(0.37F, 3.448F, 0.0F, 0.0F),
                rotL(0.38F, 5.706F, 0.0F, 0.0F),
                rotL(0.39F, 7.905F, 0.0F, 0.0F),
                rotL(0.4F, 10.022F, 0.0F, 0.0F),
                rotL(0.41F, 12.035F, 0.0F, 0.0F),
                rotL(0.42F, 13.926F, 0.0F, 0.0F),
                rotL(0.43F, 15.677F, 0.0F, 0.0F),
                rotL(0.44F, 17.272F, 0.0F, 0.0F),
                rotL(0.45F, 18.701F, 0.0F, 0.0F),
                rotL(0.46F, 19.955F, 0.0F, 0.0F),
                rotL(0.47F, 21.027F, 0.0F, 0.0F),
                rotL(0.48F, 21.918F, 0.0F, 0.0F),
                rotL(0.49F, 22.631F, 0.0F, 0.0F),
                rotL(0.5F, 23.173F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.51F, 23.559F, 0.0F, 0.0F),
                rotL(0.52F, 23.806F, 0.0F, 0.0F),
                rotL(0.53F, 23.94F, 0.0F, 0.0F),
                rotL(0.54F, 23.992F, 0.0F, 0.0F),
                rotL(0.55F, 24.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(55);
            ch_11_p0(kfs);
            ch_11_p1(kfs);
            b.addAnimation("jaw_dl_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_12_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, -0.053F, 0.0F, 0.0F),
                rotL(0.02F, -0.385F, 0.0F, 0.0F),
                rotL(0.03F, -1.17F, 0.0F, 0.0F),
                rotL(0.04F, -2.484F, 0.0F, 0.0F),
                rotL(0.05F, -4.32F, 0.0F, 0.0F),
                rotL(0.06F, -6.605F, 0.0F, 0.0F),
                rotL(0.07F, -9.217F, 0.0F, 0.0F),
                rotL(0.09F, -14.783F, 0.0F, 0.0F),
                rotL(0.1F, -17.395F, 0.0F, 0.0F),
                rotL(0.11F, -19.68F, 0.0F, 0.0F),
                rotL(0.12F, -21.516F, 0.0F, 0.0F),
                rotL(0.13F, -22.83F, 0.0F, 0.0F),
                rotL(0.14F, -23.615F, 0.0F, 0.0F),
                rotL(0.15F, -23.947F, 0.0F, 0.0F),
                rotL(0.16F, -24.0F, 0.0F, 0.0F),
                rotL(0.17F, -23.992F, 0.0F, 0.0F),
                rotL(0.18F, -23.94F, 0.0F, 0.0F),
                rotL(0.19F, -23.806F, 0.0F, 0.0F),
                rotL(0.2F, -23.559F, 0.0F, 0.0F),
                rotL(0.21F, -23.173F, 0.0F, 0.0F),
                rotL(0.22F, -22.631F, 0.0F, 0.0F),
                rotL(0.23F, -21.918F, 0.0F, 0.0F),
                rotL(0.24F, -21.027F, 0.0F, 0.0F),
                rotL(0.25F, -19.955F, 0.0F, 0.0F),
                rotL(0.26F, -18.701F, 0.0F, 0.0F),
                rotL(0.27F, -17.272F, 0.0F, 0.0F),
                rotL(0.28F, -15.677F, 0.0F, 0.0F),
                rotL(0.29F, -13.926F, 0.0F, 0.0F),
                rotL(0.3F, -12.035F, 0.0F, 0.0F),
                rotL(0.31F, -10.022F, 0.0F, 0.0F),
                rotL(0.32F, -7.905F, 0.0F, 0.0F),
                rotL(0.33F, -5.706F, 0.0F, 0.0F),
                rotL(0.34F, -3.448F, 0.0F, 0.0F),
                rotL(0.35F, -1.153F, 0.0F, 0.0F),
                rotL(0.36F, 1.153F, 0.0F, 0.0F),
                rotL(0.37F, 3.448F, 0.0F, 0.0F),
                rotL(0.38F, 5.706F, 0.0F, 0.0F),
                rotL(0.39F, 7.905F, 0.0F, 0.0F),
                rotL(0.4F, 10.022F, 0.0F, 0.0F),
                rotL(0.41F, 12.035F, 0.0F, 0.0F),
                rotL(0.42F, 13.926F, 0.0F, 0.0F),
                rotL(0.43F, 15.677F, 0.0F, 0.0F),
                rotL(0.44F, 17.272F, 0.0F, 0.0F),
                rotL(0.45F, 18.701F, 0.0F, 0.0F),
                rotL(0.46F, 19.955F, 0.0F, 0.0F),
                rotL(0.47F, 21.027F, 0.0F, 0.0F),
                rotL(0.48F, 21.918F, 0.0F, 0.0F),
                rotL(0.49F, 22.631F, 0.0F, 0.0F),
                rotL(0.5F, 23.173F, 0.0F, 0.0F)
            ));
        }
        private static void ch_12_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.51F, 23.559F, 0.0F, 0.0F),
                rotL(0.52F, 23.806F, 0.0F, 0.0F),
                rotL(0.53F, 23.94F, 0.0F, 0.0F),
                rotL(0.54F, 23.992F, 0.0F, 0.0F),
                rotL(0.55F, 24.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_12(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(55);
            ch_12_p0(kfs);
            ch_12_p1(kfs);
            b.addAnimation("jaw_dr_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_13_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.031F, -0.027F, 0.0F),
                rotL(0.02F, 0.225F, -0.193F, 0.0F),
                rotL(0.03F, 0.683F, -0.585F, 0.0F),
                rotL(0.04F, 1.449F, -1.242F, 0.0F),
                rotL(0.05F, 2.52F, -2.16F, 0.0F),
                rotL(0.06F, 3.853F, -3.302F, 0.0F),
                rotL(0.07F, 5.376F, -4.608F, 0.0F),
                rotL(0.09F, 8.624F, -7.392F, 0.0F),
                rotL(0.1F, 10.147F, -8.698F, 0.0F),
                rotL(0.11F, 11.48F, -9.84F, 0.0F),
                rotL(0.12F, 12.551F, -10.758F, 0.0F),
                rotL(0.13F, 13.317F, -11.415F, 0.0F),
                rotL(0.14F, 13.775F, -11.807F, 0.0F),
                rotL(0.15F, 13.969F, -11.973F, 0.0F),
                rotL(0.16F, 14.0F, -12.0F, 0.0F),
                rotL(0.17F, 14.001F, -11.996F, 0.0F),
                rotL(0.18F, 14.005F, -11.97F, 0.0F),
                rotL(0.19F, 14.016F, -11.903F, 0.0F),
                rotL(0.2F, 14.037F, -11.779F, 0.0F),
                rotL(0.21F, 14.069F, -11.587F, 0.0F),
                rotL(0.22F, 14.114F, -11.315F, 0.0F),
                rotL(0.23F, 14.173F, -10.959F, 0.0F),
                rotL(0.24F, 14.248F, -10.514F, 0.0F),
                rotL(0.25F, 14.337F, -9.977F, 0.0F),
                rotL(0.26F, 14.442F, -9.351F, 0.0F),
                rotL(0.27F, 14.561F, -8.636F, 0.0F),
                rotL(0.28F, 14.694F, -7.838F, 0.0F),
                rotL(0.29F, 14.84F, -6.963F, 0.0F),
                rotL(0.3F, 14.997F, -6.018F, 0.0F),
                rotL(0.31F, 15.165F, -5.011F, 0.0F),
                rotL(0.32F, 15.341F, -3.953F, 0.0F),
                rotL(0.33F, 15.524F, -2.853F, 0.0F),
                rotL(0.34F, 15.713F, -1.724F, 0.0F),
                rotL(0.35F, 15.904F, -0.577F, 0.0F),
                rotL(0.36F, 16.096F, 0.577F, 0.0F),
                rotL(0.37F, 16.287F, 1.724F, 0.0F),
                rotL(0.38F, 16.476F, 2.853F, 0.0F),
                rotL(0.39F, 16.659F, 3.953F, 0.0F),
                rotL(0.4F, 16.835F, 5.011F, 0.0F),
                rotL(0.41F, 17.003F, 6.018F, 0.0F),
                rotL(0.42F, 17.16F, 6.963F, 0.0F),
                rotL(0.43F, 17.306F, 7.838F, 0.0F),
                rotL(0.44F, 17.439F, 8.636F, 0.0F),
                rotL(0.45F, 17.558F, 9.351F, 0.0F),
                rotL(0.46F, 17.663F, 9.977F, 0.0F),
                rotL(0.47F, 17.752F, 10.514F, 0.0F),
                rotL(0.48F, 17.827F, 10.959F, 0.0F),
                rotL(0.49F, 17.886F, 11.315F, 0.0F),
                rotL(0.5F, 17.931F, 11.587F, 0.0F)
            ));
        }
        private static void ch_13_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.51F, 17.963F, 11.779F, 0.0F),
                rotL(0.52F, 17.984F, 11.903F, 0.0F),
                rotL(0.53F, 17.995F, 11.97F, 0.0F),
                rotL(0.54F, 17.999F, 11.996F, 0.0F),
                rotL(0.55F, 18.0F, 12.0F, 0.0F)
            ));
        }
        private static void ch_13(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(55);
            ch_13_p0(kfs);
            ch_13_p1(kfs);
            b.addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_14_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.018F, -0.031F, 0.0F),
                rotL(0.02F, 0.128F, -0.225F, 0.0F),
                rotL(0.03F, 0.39F, -0.683F, 0.0F),
                rotL(0.04F, 0.828F, -1.449F, 0.0F),
                rotL(0.05F, 1.44F, -2.52F, 0.0F),
                rotL(0.06F, 2.202F, -3.853F, 0.0F),
                rotL(0.07F, 3.072F, -5.376F, 0.0F),
                rotL(0.09F, 4.928F, -8.624F, 0.0F),
                rotL(0.1F, 5.798F, -10.147F, 0.0F),
                rotL(0.11F, 6.56F, -11.48F, 0.0F),
                rotL(0.12F, 7.172F, -12.551F, 0.0F),
                rotL(0.13F, 7.61F, -13.317F, 0.0F),
                rotL(0.14F, 7.872F, -13.775F, 0.0F),
                rotL(0.15F, 7.982F, -13.969F, 0.0F),
                rotL(0.16F, 8.0F, -14.0F, 0.0F),
                rotL(0.17F, 7.999F, -13.998F, 0.0F),
                rotL(0.18F, 7.99F, -13.983F, 0.0F),
                rotL(0.19F, 7.968F, -13.943F, 0.0F),
                rotL(0.2F, 7.926F, -13.871F, 0.0F),
                rotL(0.21F, 7.862F, -13.759F, 0.0F),
                rotL(0.22F, 7.772F, -13.601F, 0.0F),
                rotL(0.23F, 7.653F, -13.393F, 0.0F),
                rotL(0.24F, 7.505F, -13.133F, 0.0F),
                rotL(0.25F, 7.326F, -12.82F, 0.0F),
                rotL(0.26F, 7.117F, -12.455F, 0.0F),
                rotL(0.27F, 6.879F, -12.038F, 0.0F),
                rotL(0.28F, 6.613F, -11.572F, 0.0F),
                rotL(0.29F, 6.321F, -11.062F, 0.0F),
                rotL(0.3F, 6.006F, -10.51F, 0.0F),
                rotL(0.31F, 5.67F, -9.923F, 0.0F),
                rotL(0.32F, 5.318F, -9.306F, 0.0F),
                rotL(0.33F, 4.951F, -8.664F, 0.0F),
                rotL(0.34F, 4.575F, -8.006F, 0.0F),
                rotL(0.37F, 3.425F, -5.994F, 0.0F),
                rotL(0.38F, 3.049F, -5.336F, 0.0F),
                rotL(0.39F, 2.682F, -4.694F, 0.0F),
                rotL(0.4F, 2.33F, -4.077F, 0.0F),
                rotL(0.41F, 1.994F, -3.49F, 0.0F),
                rotL(0.42F, 1.679F, -2.938F, 0.0F),
                rotL(0.43F, 1.387F, -2.428F, 0.0F),
                rotL(0.44F, 1.121F, -1.962F, 0.0F),
                rotL(0.45F, 0.883F, -1.545F, 0.0F),
                rotL(0.46F, 0.674F, -1.18F, 0.0F),
                rotL(0.47F, 0.495F, -0.867F, 0.0F),
                rotL(0.48F, 0.347F, -0.607F, 0.0F),
                rotL(0.49F, 0.228F, -0.399F, 0.0F),
                rotL(0.5F, 0.138F, -0.241F, 0.0F),
                rotL(0.51F, 0.074F, -0.129F, 0.0F),
                rotL(0.52F, 0.032F, -0.057F, 0.0F)
            ));
        }
        private static void ch_14_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.53F, 0.01F, -0.017F, 0.0F),
                rotL(0.54F, 0.001F, -0.002F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_14(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(53);
            ch_14_p0(kfs);
            ch_14_p1(kfs);
            b.addAnimation("tail_2_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_15_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.009F, -0.035F, 0.0F),
                rotL(0.02F, 0.064F, -0.257F, 0.0F),
                rotL(0.03F, 0.195F, -0.78F, 0.0F),
                rotL(0.04F, 0.414F, -1.656F, 0.0F),
                rotL(0.05F, 0.72F, -2.88F, 0.0F),
                rotL(0.06F, 1.101F, -4.403F, 0.0F),
                rotL(0.07F, 1.536F, -6.144F, 0.0F),
                rotL(0.09F, 2.464F, -9.856F, 0.0F),
                rotL(0.1F, 2.899F, -11.597F, 0.0F),
                rotL(0.11F, 3.28F, -13.12F, 0.0F),
                rotL(0.12F, 3.586F, -14.344F, 0.0F),
                rotL(0.13F, 3.805F, -15.22F, 0.0F),
                rotL(0.14F, 3.936F, -15.743F, 0.0F),
                rotL(0.15F, 3.991F, -15.965F, 0.0F),
                rotL(0.16F, 4.0F, -16.0F, 0.0F),
                rotL(0.17F, 3.999F, -15.997F, 0.0F),
                rotL(0.18F, 3.995F, -15.98F, 0.0F),
                rotL(0.19F, 3.984F, -15.935F, 0.0F),
                rotL(0.2F, 3.963F, -15.853F, 0.0F),
                rotL(0.21F, 3.931F, -15.724F, 0.0F),
                rotL(0.22F, 3.886F, -15.544F, 0.0F),
                rotL(0.23F, 3.827F, -15.306F, 0.0F),
                rotL(0.24F, 3.752F, -15.009F, 0.0F),
                rotL(0.25F, 3.663F, -14.652F, 0.0F),
                rotL(0.26F, 3.558F, -14.234F, 0.0F),
                rotL(0.27F, 3.439F, -13.757F, 0.0F),
                rotL(0.28F, 3.306F, -13.226F, 0.0F),
                rotL(0.29F, 3.16F, -12.642F, 0.0F),
                rotL(0.3F, 3.003F, -12.012F, 0.0F),
                rotL(0.31F, 2.835F, -11.341F, 0.0F),
                rotL(0.32F, 2.659F, -10.635F, 0.0F),
                rotL(0.33F, 2.476F, -9.902F, 0.0F),
                rotL(0.34F, 2.287F, -9.149F, 0.0F),
                rotL(0.37F, 1.713F, -6.851F, 0.0F),
                rotL(0.38F, 1.524F, -6.098F, 0.0F),
                rotL(0.39F, 1.341F, -5.365F, 0.0F),
                rotL(0.4F, 1.165F, -4.659F, 0.0F),
                rotL(0.41F, 0.997F, -3.988F, 0.0F),
                rotL(0.42F, 0.84F, -3.358F, 0.0F),
                rotL(0.43F, 0.694F, -2.774F, 0.0F),
                rotL(0.44F, 0.561F, -2.243F, 0.0F),
                rotL(0.45F, 0.442F, -1.766F, 0.0F),
                rotL(0.46F, 0.337F, -1.348F, 0.0F),
                rotL(0.47F, 0.248F, -0.991F, 0.0F),
                rotL(0.48F, 0.173F, -0.694F, 0.0F),
                rotL(0.49F, 0.114F, -0.456F, 0.0F),
                rotL(0.5F, 0.069F, -0.276F, 0.0F),
                rotL(0.51F, 0.037F, -0.147F, 0.0F),
                rotL(0.52F, 0.016F, -0.065F, 0.0F)
            ));
        }
        private static void ch_15_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.53F, 0.005F, -0.02F, 0.0F),
                rotL(0.54F, 0.001F, -0.003F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_15(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(53);
            ch_15_p0(kfs);
            ch_15_p1(kfs);
            b.addAnimation("tail_3_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_16(AnimationDefinition.Builder b) {
            b.addAnimation("tail_4_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_17(AnimationDefinition.Builder b) {
            b.addAnimation("tail_5_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_18(AnimationDefinition.Builder b) {
            b.addAnimation("leg_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_19(AnimationDefinition.Builder b) {
            b.addAnimation("shin_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_20(AnimationDefinition.Builder b) {
            b.addAnimation("paw_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_21(AnimationDefinition.Builder b) {
            b.addAnimation("leg_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_22(AnimationDefinition.Builder b) {
            b.addAnimation("shin_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_23(AnimationDefinition.Builder b) {
            b.addAnimation("paw_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_24(AnimationDefinition.Builder b) {
            b.addAnimation("leg_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_25(AnimationDefinition.Builder b) {
            b.addAnimation("shin_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_26(AnimationDefinition.Builder b) {
            b.addAnimation("paw_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_27(AnimationDefinition.Builder b) {
            b.addAnimation("leg_br", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_28(AnimationDefinition.Builder b) {
            b.addAnimation("shin_br", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_29(AnimationDefinition.Builder b) {
            b.addAnimation("paw_br", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        static AnimationDefinition create() {
            AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(0.55F);
            ch_0(b);
            ch_1(b);
            ch_2(b);
            ch_3(b);
            ch_4(b);
            ch_5(b);
            ch_6(b);
            ch_7(b);
            ch_8(b);
            ch_9(b);
            ch_10(b);
            ch_11(b);
            ch_12(b);
            ch_13(b);
            ch_14(b);
            ch_15(b);
            ch_16(b);
            ch_17(b);
            ch_18(b);
            ch_19(b);
            ch_20(b);
            ch_21(b);
            ch_22(b);
            ch_23(b);
            ch_24(b);
            ch_25(b);
            ch_26(b);
            ch_27(b);
            ch_28(b);
            ch_29(b);
            return b.build();
        }
    }

    private static final class BlinkInAnimBuilder {
        private static void ch_0_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -10.0F, 0.0F, -24.0F),
                rotL(0.01F, -9.994F, 0.0F, -23.987F),
                rotL(0.02F, -9.954F, 0.0F, -23.902F),
                rotL(0.03F, -9.854F, 0.0F, -23.688F),
                rotL(0.04F, -9.674F, 0.0F, -23.302F),
                rotL(0.05F, -9.401F, 0.0F, -22.717F),
                rotL(0.06F, -9.027F, 0.0F, -21.916F),
                rotL(0.07F, -8.551F, 0.0F, -20.895F),
                rotL(0.08F, -7.974F, 0.0F, -19.659F),
                rotL(0.09F, -7.304F, 0.0F, -18.223F),
                rotL(0.1F, -6.551F, 0.0F, -16.609F),
                rotL(0.11F, -5.728F, 0.0F, -14.845F),
                rotL(0.12F, -4.85F, 0.0F, -12.964F),
                rotL(0.13F, -3.934F, 0.0F, -11.002F),
                rotL(0.15F, -2.066F, 0.0F, -6.998F),
                rotL(0.16F, -1.15F, 0.0F, -5.036F),
                rotL(0.17F, -0.272F, 0.0F, -3.155F),
                rotL(0.18F, 0.551F, 0.0F, -1.391F),
                rotL(0.19F, 1.304F, 0.0F, 0.223F),
                rotL(0.2F, 1.974F, 0.0F, 1.659F),
                rotL(0.21F, 2.551F, 0.0F, 2.895F),
                rotL(0.22F, 3.027F, 0.0F, 3.916F),
                rotL(0.23F, 3.401F, 0.0F, 4.717F),
                rotL(0.24F, 3.674F, 0.0F, 5.302F),
                rotL(0.25F, 3.854F, 0.0F, 5.688F),
                rotL(0.26F, 3.954F, 0.0F, 5.902F),
                rotL(0.27F, 3.994F, 0.0F, 5.987F),
                rotL(0.28F, 4.0F, 0.0F, 6.0F),
                rotL(0.29F, 3.998F, 0.0F, 5.997F),
                rotL(0.3F, 3.985F, 0.0F, 5.978F),
                rotL(0.31F, 3.954F, 0.0F, 5.931F),
                rotL(0.32F, 3.897F, 0.0F, 5.846F),
                rotL(0.33F, 3.811F, 0.0F, 5.717F),
                rotL(0.34F, 3.694F, 0.0F, 5.542F),
                rotL(0.35F, 3.546F, 0.0F, 5.319F),
                rotL(0.36F, 3.367F, 0.0F, 5.051F),
                rotL(0.37F, 3.16F, 0.0F, 4.741F),
                rotL(0.38F, 2.93F, 0.0F, 4.394F),
                rotL(0.39F, 2.679F, 0.0F, 4.018F),
                rotL(0.4F, 2.413F, 0.0F, 3.62F),
                rotL(0.43F, 1.587F, 0.0F, 2.38F),
                rotL(0.44F, 1.321F, 0.0F, 1.982F),
                rotL(0.45F, 1.07F, 0.0F, 1.606F),
                rotL(0.46F, 0.84F, 0.0F, 1.259F),
                rotL(0.47F, 0.633F, 0.0F, 0.949F),
                rotL(0.48F, 0.454F, 0.0F, 0.681F),
                rotL(0.49F, 0.306F, 0.0F, 0.458F),
                rotL(0.5F, 0.189F, 0.0F, 0.283F),
                rotL(0.51F, 0.103F, 0.0F, 0.154F),
                rotL(0.52F, 0.046F, 0.0F, 0.069F)
            ));
        }
        private static void ch_0_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.53F, 0.015F, 0.0F, 0.022F),
                rotL(0.54F, 0.002F, 0.0F, 0.003F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_0(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(53);
            ch_0_p0(kfs);
            ch_0_p1(kfs);
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_1(AnimationDefinition.Builder b) {
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                posL(0.0F, 0.0F, 3.2F, -2.0F),
                posL(0.02F, 0.0F, 3.196F, -1.995F),
                posL(0.03F, 0.0F, 3.186F, -1.983F),
                posL(0.04F, 0.0F, 3.169F, -1.963F),
                posL(0.05F, 0.0F, 3.142F, -1.932F),
                posL(0.06F, 0.0F, 3.106F, -1.889F),
                posL(0.07F, 0.0F, 3.06F, -1.834F),
                posL(0.08F, 0.0F, 3.005F, -1.768F),
                posL(0.09F, 0.0F, 2.94F, -1.692F),
                posL(0.1F, 0.0F, 2.867F, -1.606F),
                posL(0.11F, 0.0F, 2.788F, -1.512F),
                posL(0.13F, 0.0F, 2.615F, -1.307F),
                posL(0.16F, 0.0F, 2.347F, -0.989F),
                posL(0.17F, 0.0F, 2.262F, -0.888F),
                posL(0.18F, 0.0F, 2.183F, -0.794F),
                posL(0.19F, 0.0F, 2.11F, -0.708F),
                posL(0.2F, 0.0F, 2.045F, -0.632F),
                posL(0.21F, 0.0F, 1.99F, -0.566F),
                posL(0.22F, 0.0F, 1.944F, -0.511F),
                posL(0.23F, 0.0F, 1.945F, -0.468F),
                posL(0.24F, 0.0F, 2.279F, -0.437F),
                posL(0.25F, 0.0F, 2.506F, -0.417F),
                posL(0.26F, 0.0F, 2.63F, -0.405F),
                posL(0.27F, 0.0F, 2.686F, -0.401F),
                posL(0.29F, 0.0F, 2.688F, -0.4F),
                posL(0.3F, 0.0F, 2.674F, -0.399F),
                posL(0.31F, 0.0F, 2.652F, -0.395F),
                posL(0.32F, 0.0F, 2.612F, -0.39F),
                posL(0.33F, 0.0F, 2.551F, -0.381F),
                posL(0.34F, 0.0F, 2.468F, -0.369F),
                posL(0.35F, 0.0F, 2.366F, -0.355F),
                posL(0.36F, 0.0F, 2.242F, -0.337F),
                posL(0.37F, 0.0F, 2.098F, -0.316F),
                posL(0.38F, 0.0F, 1.937F, -0.293F),
                posL(0.39F, 0.0F, 1.76F, -0.268F),
                posL(0.4F, 0.0F, 1.576F, -0.241F),
                posL(0.41F, 0.0F, 1.401F, -0.214F),
                posL(0.42F, 0.0F, 1.216F, -0.186F),
                posL(0.44F, 0.0F, 0.864F, -0.132F),
                posL(0.45F, 0.0F, 0.7F, -0.107F),
                posL(0.46F, 0.0F, 0.552F, -0.084F),
                posL(0.47F, 0.0F, 0.421F, -0.063F),
                posL(0.48F, 0.0F, 0.31F, -0.045F),
                posL(0.49F, 0.0F, 0.218F, -0.031F),
                posL(0.5F, 0.0F, 0.145F, -0.019F),
                posL(0.51F, 0.0F, 0.09F, -0.01F),
                posL(0.52F, 0.0F, 0.055F, -0.005F),
                posL(0.53F, 0.0F, 0.035F, -0.001F),
                posL(0.54F, 0.0F, 0.023F, 0.0F),
                posL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_2(AnimationDefinition.Builder b) {
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.SCALE,
                sclL(0.0F, 0.01F, 0.01F, 0.01F),
                sclL(0.03F, 0.012F, 0.012F, 0.012F),
                sclL(0.04F, 0.027F, 0.027F, 0.027F),
                sclL(0.05F, 0.049F, 0.049F, 0.049F),
                sclL(0.06F, 0.079F, 0.079F, 0.079F),
                sclL(0.07F, 0.118F, 0.118F, 0.118F),
                sclL(0.08F, 0.165F, 0.165F, 0.165F),
                sclL(0.09F, 0.22F, 0.22F, 0.22F),
                sclL(0.1F, 0.281F, 0.281F, 0.281F),
                sclL(0.12F, 0.419F, 0.419F, 0.419F),
                sclL(0.16F, 0.721F, 0.721F, 0.721F),
                sclL(0.18F, 0.859F, 0.859F, 0.859F),
                sclL(0.19F, 0.92F, 0.92F, 0.92F),
                sclL(0.2F, 0.975F, 0.975F, 0.975F),
                sclL(0.21F, 1.022F, 1.022F, 1.022F),
                sclL(0.22F, 1.061F, 1.061F, 1.061F),
                sclL(0.23F, 1.091F, 1.091F, 1.091F),
                sclL(0.24F, 1.113F, 1.113F, 1.113F),
                sclL(0.25F, 1.128F, 1.128F, 1.128F),
                sclL(0.27F, 1.14F, 1.14F, 1.14F),
                sclL(0.34F, 1.129F, 1.129F, 1.129F),
                sclL(0.48F, 1.016F, 1.016F, 1.016F),
                sclL(0.55F, 1.0F, 1.0F, 1.0F)
            ));
        }
        private static void ch_3(AnimationDefinition.Builder b) {
            b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_4(AnimationDefinition.Builder b) {
            b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.POSITION,
                posL(0.0F, 0.0F, 0.0F, 0.0F),
                posL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_5(AnimationDefinition.Builder b) {
            b.addAnimation("mid_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_6(AnimationDefinition.Builder b) {
            b.addAnimation("pelvis_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_7(AnimationDefinition.Builder b) {
            b.addAnimation("neck_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8(AnimationDefinition.Builder b) {
            b.addAnimation("head_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 24.0F, 0.0F, 0.0F),
                rotL(0.01F, 23.98F, 0.0F, 0.0F),
                rotL(0.02F, 23.85F, 0.0F, 0.0F),
                rotL(0.03F, 23.521F, 0.0F, 0.0F),
                rotL(0.04F, 22.93F, 0.0F, 0.0F),
                rotL(0.05F, 22.032F, 0.0F, 0.0F),
                rotL(0.06F, 20.804F, 0.0F, 0.0F),
                rotL(0.07F, 19.238F, 0.0F, 0.0F),
                rotL(0.08F, 17.344F, 0.0F, 0.0F),
                rotL(0.09F, 15.142F, 0.0F, 0.0F),
                rotL(0.1F, 12.667F, 0.0F, 0.0F),
                rotL(0.11F, 9.962F, 0.0F, 0.0F),
                rotL(0.12F, 7.077F, 0.0F, 0.0F),
                rotL(0.13F, 4.07F, 0.0F, 0.0F),
                rotL(0.15F, -2.07F, 0.0F, 0.0F),
                rotL(0.16F, -5.077F, 0.0F, 0.0F),
                rotL(0.17F, -7.962F, 0.0F, 0.0F),
                rotL(0.18F, -10.667F, 0.0F, 0.0F),
                rotL(0.19F, -13.142F, 0.0F, 0.0F),
                rotL(0.2F, -15.344F, 0.0F, 0.0F),
                rotL(0.21F, -17.238F, 0.0F, 0.0F),
                rotL(0.22F, -18.804F, 0.0F, 0.0F),
                rotL(0.23F, -20.032F, 0.0F, 0.0F),
                rotL(0.24F, -20.93F, 0.0F, 0.0F),
                rotL(0.25F, -21.521F, 0.0F, 0.0F),
                rotL(0.26F, -21.85F, 0.0F, 0.0F),
                rotL(0.27F, -21.98F, 0.0F, 0.0F),
                rotL(0.28F, -22.0F, 0.0F, 0.0F),
                rotL(0.29F, -21.989F, 0.0F, 0.0F),
                rotL(0.3F, -21.92F, 0.0F, 0.0F),
                rotL(0.31F, -21.746F, 0.0F, 0.0F),
                rotL(0.32F, -21.434F, 0.0F, 0.0F),
                rotL(0.33F, -20.962F, 0.0F, 0.0F),
                rotL(0.34F, -20.319F, 0.0F, 0.0F),
                rotL(0.35F, -19.503F, 0.0F, 0.0F),
                rotL(0.36F, -18.519F, 0.0F, 0.0F),
                rotL(0.37F, -17.383F, 0.0F, 0.0F),
                rotL(0.38F, -16.112F, 0.0F, 0.0F),
                rotL(0.39F, -14.733F, 0.0F, 0.0F),
                rotL(0.4F, -13.273F, 0.0F, 0.0F),
                rotL(0.41F, -11.763F, 0.0F, 0.0F),
                rotL(0.42F, -10.237F, 0.0F, 0.0F),
                rotL(0.43F, -8.727F, 0.0F, 0.0F),
                rotL(0.44F, -7.267F, 0.0F, 0.0F),
                rotL(0.45F, -5.888F, 0.0F, 0.0F),
                rotL(0.46F, -4.617F, 0.0F, 0.0F),
                rotL(0.47F, -3.481F, 0.0F, 0.0F),
                rotL(0.48F, -2.497F, 0.0F, 0.0F),
                rotL(0.49F, -1.681F, 0.0F, 0.0F),
                rotL(0.5F, -1.038F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.51F, -0.566F, 0.0F, 0.0F),
                rotL(0.52F, -0.254F, 0.0F, 0.0F),
                rotL(0.53F, -0.08F, 0.0F, 0.0F),
                rotL(0.54F, -0.011F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(55);
            ch_9_p0(kfs);
            ch_9_p1(kfs);
            b.addAnimation("jaw_ul_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_10_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 24.0F, 0.0F, 0.0F),
                rotL(0.01F, 23.98F, 0.0F, 0.0F),
                rotL(0.02F, 23.85F, 0.0F, 0.0F),
                rotL(0.03F, 23.521F, 0.0F, 0.0F),
                rotL(0.04F, 22.93F, 0.0F, 0.0F),
                rotL(0.05F, 22.032F, 0.0F, 0.0F),
                rotL(0.06F, 20.804F, 0.0F, 0.0F),
                rotL(0.07F, 19.238F, 0.0F, 0.0F),
                rotL(0.08F, 17.344F, 0.0F, 0.0F),
                rotL(0.09F, 15.142F, 0.0F, 0.0F),
                rotL(0.1F, 12.667F, 0.0F, 0.0F),
                rotL(0.11F, 9.962F, 0.0F, 0.0F),
                rotL(0.12F, 7.077F, 0.0F, 0.0F),
                rotL(0.13F, 4.07F, 0.0F, 0.0F),
                rotL(0.15F, -2.07F, 0.0F, 0.0F),
                rotL(0.16F, -5.077F, 0.0F, 0.0F),
                rotL(0.17F, -7.962F, 0.0F, 0.0F),
                rotL(0.18F, -10.667F, 0.0F, 0.0F),
                rotL(0.19F, -13.142F, 0.0F, 0.0F),
                rotL(0.2F, -15.344F, 0.0F, 0.0F),
                rotL(0.21F, -17.238F, 0.0F, 0.0F),
                rotL(0.22F, -18.804F, 0.0F, 0.0F),
                rotL(0.23F, -20.032F, 0.0F, 0.0F),
                rotL(0.24F, -20.93F, 0.0F, 0.0F),
                rotL(0.25F, -21.521F, 0.0F, 0.0F),
                rotL(0.26F, -21.85F, 0.0F, 0.0F),
                rotL(0.27F, -21.98F, 0.0F, 0.0F),
                rotL(0.28F, -22.0F, 0.0F, 0.0F),
                rotL(0.29F, -21.989F, 0.0F, 0.0F),
                rotL(0.3F, -21.92F, 0.0F, 0.0F),
                rotL(0.31F, -21.746F, 0.0F, 0.0F),
                rotL(0.32F, -21.434F, 0.0F, 0.0F),
                rotL(0.33F, -20.962F, 0.0F, 0.0F),
                rotL(0.34F, -20.319F, 0.0F, 0.0F),
                rotL(0.35F, -19.503F, 0.0F, 0.0F),
                rotL(0.36F, -18.519F, 0.0F, 0.0F),
                rotL(0.37F, -17.383F, 0.0F, 0.0F),
                rotL(0.38F, -16.112F, 0.0F, 0.0F),
                rotL(0.39F, -14.733F, 0.0F, 0.0F),
                rotL(0.4F, -13.273F, 0.0F, 0.0F),
                rotL(0.41F, -11.763F, 0.0F, 0.0F),
                rotL(0.42F, -10.237F, 0.0F, 0.0F),
                rotL(0.43F, -8.727F, 0.0F, 0.0F),
                rotL(0.44F, -7.267F, 0.0F, 0.0F),
                rotL(0.45F, -5.888F, 0.0F, 0.0F),
                rotL(0.46F, -4.617F, 0.0F, 0.0F),
                rotL(0.47F, -3.481F, 0.0F, 0.0F),
                rotL(0.48F, -2.497F, 0.0F, 0.0F),
                rotL(0.49F, -1.681F, 0.0F, 0.0F),
                rotL(0.5F, -1.038F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.51F, -0.566F, 0.0F, 0.0F),
                rotL(0.52F, -0.254F, 0.0F, 0.0F),
                rotL(0.53F, -0.08F, 0.0F, 0.0F),
                rotL(0.54F, -0.011F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(55);
            ch_10_p0(kfs);
            ch_10_p1(kfs);
            b.addAnimation("jaw_ur_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_11_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 24.0F, 0.0F, 0.0F),
                rotL(0.01F, 23.98F, 0.0F, 0.0F),
                rotL(0.02F, 23.85F, 0.0F, 0.0F),
                rotL(0.03F, 23.521F, 0.0F, 0.0F),
                rotL(0.04F, 22.93F, 0.0F, 0.0F),
                rotL(0.05F, 22.032F, 0.0F, 0.0F),
                rotL(0.06F, 20.804F, 0.0F, 0.0F),
                rotL(0.07F, 19.238F, 0.0F, 0.0F),
                rotL(0.08F, 17.344F, 0.0F, 0.0F),
                rotL(0.09F, 15.142F, 0.0F, 0.0F),
                rotL(0.1F, 12.667F, 0.0F, 0.0F),
                rotL(0.11F, 9.962F, 0.0F, 0.0F),
                rotL(0.12F, 7.077F, 0.0F, 0.0F),
                rotL(0.13F, 4.07F, 0.0F, 0.0F),
                rotL(0.15F, -2.07F, 0.0F, 0.0F),
                rotL(0.16F, -5.077F, 0.0F, 0.0F),
                rotL(0.17F, -7.962F, 0.0F, 0.0F),
                rotL(0.18F, -10.667F, 0.0F, 0.0F),
                rotL(0.19F, -13.142F, 0.0F, 0.0F),
                rotL(0.2F, -15.344F, 0.0F, 0.0F),
                rotL(0.21F, -17.238F, 0.0F, 0.0F),
                rotL(0.22F, -18.804F, 0.0F, 0.0F),
                rotL(0.23F, -20.032F, 0.0F, 0.0F),
                rotL(0.24F, -20.93F, 0.0F, 0.0F),
                rotL(0.25F, -21.521F, 0.0F, 0.0F),
                rotL(0.26F, -21.85F, 0.0F, 0.0F),
                rotL(0.27F, -21.98F, 0.0F, 0.0F),
                rotL(0.28F, -22.0F, 0.0F, 0.0F),
                rotL(0.29F, -21.989F, 0.0F, 0.0F),
                rotL(0.3F, -21.92F, 0.0F, 0.0F),
                rotL(0.31F, -21.746F, 0.0F, 0.0F),
                rotL(0.32F, -21.434F, 0.0F, 0.0F),
                rotL(0.33F, -20.962F, 0.0F, 0.0F),
                rotL(0.34F, -20.319F, 0.0F, 0.0F),
                rotL(0.35F, -19.503F, 0.0F, 0.0F),
                rotL(0.36F, -18.519F, 0.0F, 0.0F),
                rotL(0.37F, -17.383F, 0.0F, 0.0F),
                rotL(0.38F, -16.112F, 0.0F, 0.0F),
                rotL(0.39F, -14.733F, 0.0F, 0.0F),
                rotL(0.4F, -13.273F, 0.0F, 0.0F),
                rotL(0.41F, -11.763F, 0.0F, 0.0F),
                rotL(0.42F, -10.237F, 0.0F, 0.0F),
                rotL(0.43F, -8.727F, 0.0F, 0.0F),
                rotL(0.44F, -7.267F, 0.0F, 0.0F),
                rotL(0.45F, -5.888F, 0.0F, 0.0F),
                rotL(0.46F, -4.617F, 0.0F, 0.0F),
                rotL(0.47F, -3.481F, 0.0F, 0.0F),
                rotL(0.48F, -2.497F, 0.0F, 0.0F),
                rotL(0.49F, -1.681F, 0.0F, 0.0F),
                rotL(0.5F, -1.038F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.51F, -0.566F, 0.0F, 0.0F),
                rotL(0.52F, -0.254F, 0.0F, 0.0F),
                rotL(0.53F, -0.08F, 0.0F, 0.0F),
                rotL(0.54F, -0.011F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(55);
            ch_11_p0(kfs);
            ch_11_p1(kfs);
            b.addAnimation("jaw_dl_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_12_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 24.0F, 0.0F, 0.0F),
                rotL(0.01F, 23.98F, 0.0F, 0.0F),
                rotL(0.02F, 23.85F, 0.0F, 0.0F),
                rotL(0.03F, 23.521F, 0.0F, 0.0F),
                rotL(0.04F, 22.93F, 0.0F, 0.0F),
                rotL(0.05F, 22.032F, 0.0F, 0.0F),
                rotL(0.06F, 20.804F, 0.0F, 0.0F),
                rotL(0.07F, 19.238F, 0.0F, 0.0F),
                rotL(0.08F, 17.344F, 0.0F, 0.0F),
                rotL(0.09F, 15.142F, 0.0F, 0.0F),
                rotL(0.1F, 12.667F, 0.0F, 0.0F),
                rotL(0.11F, 9.962F, 0.0F, 0.0F),
                rotL(0.12F, 7.077F, 0.0F, 0.0F),
                rotL(0.13F, 4.07F, 0.0F, 0.0F),
                rotL(0.15F, -2.07F, 0.0F, 0.0F),
                rotL(0.16F, -5.077F, 0.0F, 0.0F),
                rotL(0.17F, -7.962F, 0.0F, 0.0F),
                rotL(0.18F, -10.667F, 0.0F, 0.0F),
                rotL(0.19F, -13.142F, 0.0F, 0.0F),
                rotL(0.2F, -15.344F, 0.0F, 0.0F),
                rotL(0.21F, -17.238F, 0.0F, 0.0F),
                rotL(0.22F, -18.804F, 0.0F, 0.0F),
                rotL(0.23F, -20.032F, 0.0F, 0.0F),
                rotL(0.24F, -20.93F, 0.0F, 0.0F),
                rotL(0.25F, -21.521F, 0.0F, 0.0F),
                rotL(0.26F, -21.85F, 0.0F, 0.0F),
                rotL(0.27F, -21.98F, 0.0F, 0.0F),
                rotL(0.28F, -22.0F, 0.0F, 0.0F),
                rotL(0.29F, -21.989F, 0.0F, 0.0F),
                rotL(0.3F, -21.92F, 0.0F, 0.0F),
                rotL(0.31F, -21.746F, 0.0F, 0.0F),
                rotL(0.32F, -21.434F, 0.0F, 0.0F),
                rotL(0.33F, -20.962F, 0.0F, 0.0F),
                rotL(0.34F, -20.319F, 0.0F, 0.0F),
                rotL(0.35F, -19.503F, 0.0F, 0.0F),
                rotL(0.36F, -18.519F, 0.0F, 0.0F),
                rotL(0.37F, -17.383F, 0.0F, 0.0F),
                rotL(0.38F, -16.112F, 0.0F, 0.0F),
                rotL(0.39F, -14.733F, 0.0F, 0.0F),
                rotL(0.4F, -13.273F, 0.0F, 0.0F),
                rotL(0.41F, -11.763F, 0.0F, 0.0F),
                rotL(0.42F, -10.237F, 0.0F, 0.0F),
                rotL(0.43F, -8.727F, 0.0F, 0.0F),
                rotL(0.44F, -7.267F, 0.0F, 0.0F),
                rotL(0.45F, -5.888F, 0.0F, 0.0F),
                rotL(0.46F, -4.617F, 0.0F, 0.0F),
                rotL(0.47F, -3.481F, 0.0F, 0.0F),
                rotL(0.48F, -2.497F, 0.0F, 0.0F),
                rotL(0.49F, -1.681F, 0.0F, 0.0F),
                rotL(0.5F, -1.038F, 0.0F, 0.0F)
            ));
        }
        private static void ch_12_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.51F, -0.566F, 0.0F, 0.0F),
                rotL(0.52F, -0.254F, 0.0F, 0.0F),
                rotL(0.53F, -0.08F, 0.0F, 0.0F),
                rotL(0.54F, -0.011F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_12(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(55);
            ch_12_p0(kfs);
            ch_12_p1(kfs);
            b.addAnimation("jaw_dr_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_13_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 18.0F, 12.0F, 0.0F),
                rotL(0.01F, 17.998F, 11.991F, 0.0F),
                rotL(0.02F, 17.987F, 11.928F, 0.0F),
                rotL(0.03F, 17.958F, 11.771F, 0.0F),
                rotL(0.04F, 17.907F, 11.488F, 0.0F),
                rotL(0.05F, 17.829F, 11.059F, 0.0F),
                rotL(0.06F, 17.722F, 10.471F, 0.0F),
                rotL(0.07F, 17.586F, 9.723F, 0.0F),
                rotL(0.08F, 17.421F, 8.817F, 0.0F),
                rotL(0.09F, 17.23F, 7.764F, 0.0F),
                rotL(0.1F, 17.015F, 6.58F, 0.0F),
                rotL(0.11F, 16.779F, 5.286F, 0.0F),
                rotL(0.12F, 16.528F, 3.907F, 0.0F),
                rotL(0.13F, 16.267F, 2.468F, 0.0F),
                rotL(0.15F, 15.733F, -0.468F, 0.0F),
                rotL(0.16F, 15.472F, -1.907F, 0.0F),
                rotL(0.17F, 15.221F, -3.286F, 0.0F),
                rotL(0.18F, 14.985F, -4.58F, 0.0F),
                rotL(0.19F, 14.77F, -5.764F, 0.0F),
                rotL(0.2F, 14.579F, -6.817F, 0.0F),
                rotL(0.21F, 14.414F, -7.723F, 0.0F),
                rotL(0.22F, 14.278F, -8.471F, 0.0F),
                rotL(0.23F, 14.171F, -9.059F, 0.0F),
                rotL(0.24F, 14.093F, -9.488F, 0.0F),
                rotL(0.25F, 14.042F, -9.771F, 0.0F),
                rotL(0.26F, 14.013F, -9.928F, 0.0F),
                rotL(0.27F, 14.002F, -9.991F, 0.0F),
                rotL(0.28F, 14.0F, -10.0F, 0.0F),
                rotL(0.29F, 13.993F, -9.995F, 0.0F),
                rotL(0.3F, 13.949F, -9.964F, 0.0F),
                rotL(0.31F, 13.839F, -9.885F, 0.0F),
                rotL(0.32F, 13.64F, -9.743F, 0.0F),
                rotL(0.33F, 13.34F, -9.528F, 0.0F),
                rotL(0.34F, 12.93F, -9.236F, 0.0F),
                rotL(0.35F, 12.411F, -8.865F, 0.0F),
                rotL(0.36F, 11.785F, -8.418F, 0.0F),
                rotL(0.37F, 11.062F, -7.901F, 0.0F),
                rotL(0.38F, 10.253F, -7.324F, 0.0F),
                rotL(0.39F, 9.376F, -6.697F, 0.0F),
                rotL(0.4F, 8.446F, -6.033F, 0.0F),
                rotL(0.41F, 7.486F, -5.347F, 0.0F),
                rotL(0.42F, 6.514F, -4.653F, 0.0F),
                rotL(0.43F, 5.554F, -3.967F, 0.0F),
                rotL(0.44F, 4.624F, -3.303F, 0.0F),
                rotL(0.45F, 3.747F, -2.676F, 0.0F),
                rotL(0.46F, 2.938F, -2.099F, 0.0F),
                rotL(0.47F, 2.215F, -1.582F, 0.0F),
                rotL(0.48F, 1.589F, -1.135F, 0.0F),
                rotL(0.49F, 1.07F, -0.764F, 0.0F),
                rotL(0.5F, 0.66F, -0.472F, 0.0F)
            ));
        }
        private static void ch_13_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.51F, 0.36F, -0.257F, 0.0F),
                rotL(0.52F, 0.161F, -0.115F, 0.0F),
                rotL(0.53F, 0.051F, -0.036F, 0.0F),
                rotL(0.54F, 0.007F, -0.005F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_13(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(55);
            ch_13_p0(kfs);
            ch_13_p1(kfs);
            b.addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_14_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.01F, 0.003F, -0.005F, 0.0F),
                rotL(0.02F, 0.02F, -0.039F, 0.0F),
                rotL(0.03F, 0.062F, -0.125F, 0.0F),
                rotL(0.04F, 0.14F, -0.279F, 0.0F),
                rotL(0.05F, 0.257F, -0.513F, 0.0F),
                rotL(0.06F, 0.417F, -0.834F, 0.0F),
                rotL(0.07F, 0.621F, -1.242F, 0.0F),
                rotL(0.08F, 0.868F, -1.736F, 0.0F),
                rotL(0.09F, 1.155F, -2.311F, 0.0F),
                rotL(0.1F, 1.478F, -2.956F, 0.0F),
                rotL(0.11F, 1.831F, -3.662F, 0.0F),
                rotL(0.12F, 2.207F, -4.415F, 0.0F),
                rotL(0.13F, 2.6F, -5.199F, 0.0F),
                rotL(0.15F, 3.4F, -6.801F, 0.0F),
                rotL(0.16F, 3.793F, -7.585F, 0.0F),
                rotL(0.17F, 4.169F, -8.338F, 0.0F),
                rotL(0.18F, 4.522F, -9.044F, 0.0F),
                rotL(0.19F, 4.845F, -9.689F, 0.0F),
                rotL(0.2F, 5.132F, -10.264F, 0.0F),
                rotL(0.21F, 5.379F, -10.758F, 0.0F),
                rotL(0.22F, 5.583F, -11.166F, 0.0F),
                rotL(0.23F, 5.743F, -11.487F, 0.0F),
                rotL(0.24F, 5.86F, -11.721F, 0.0F),
                rotL(0.25F, 5.938F, -11.875F, 0.0F),
                rotL(0.26F, 5.98F, -11.961F, 0.0F),
                rotL(0.27F, 5.997F, -11.995F, 0.0F),
                rotL(0.28F, 6.0F, -12.0F, 0.0F),
                rotL(0.29F, 5.997F, -11.994F, 0.0F),
                rotL(0.3F, 5.978F, -11.956F, 0.0F),
                rotL(0.31F, 5.931F, -11.862F, 0.0F),
                rotL(0.32F, 5.846F, -11.691F, 0.0F),
                rotL(0.33F, 5.717F, -11.434F, 0.0F),
                rotL(0.34F, 5.542F, -11.083F, 0.0F),
                rotL(0.35F, 5.319F, -10.638F, 0.0F),
                rotL(0.36F, 5.051F, -10.101F, 0.0F),
                rotL(0.37F, 4.741F, -9.481F, 0.0F),
                rotL(0.38F, 4.394F, -8.789F, 0.0F),
                rotL(0.39F, 4.018F, -8.036F, 0.0F),
                rotL(0.4F, 3.62F, -7.24F, 0.0F),
                rotL(0.41F, 3.208F, -6.416F, 0.0F),
                rotL(0.42F, 2.792F, -5.584F, 0.0F),
                rotL(0.43F, 2.38F, -4.76F, 0.0F),
                rotL(0.44F, 1.982F, -3.964F, 0.0F),
                rotL(0.45F, 1.606F, -3.211F, 0.0F),
                rotL(0.46F, 1.259F, -2.519F, 0.0F),
                rotL(0.47F, 0.949F, -1.899F, 0.0F),
                rotL(0.48F, 0.681F, -1.362F, 0.0F),
                rotL(0.49F, 0.458F, -0.917F, 0.0F),
                rotL(0.5F, 0.283F, -0.566F, 0.0F)
            ));
        }
        private static void ch_14_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.51F, 0.154F, -0.309F, 0.0F),
                rotL(0.52F, 0.069F, -0.138F, 0.0F),
                rotL(0.53F, 0.022F, -0.044F, 0.0F),
                rotL(0.54F, 0.003F, -0.006F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_14(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(55);
            ch_14_p0(kfs);
            ch_14_p1(kfs);
            b.addAnimation("tail_2_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_15(AnimationDefinition.Builder b) {
            b.addAnimation("tail_3_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_16(AnimationDefinition.Builder b) {
            b.addAnimation("tail_4_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_17(AnimationDefinition.Builder b) {
            b.addAnimation("tail_5_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_18(AnimationDefinition.Builder b) {
            b.addAnimation("leg_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_19(AnimationDefinition.Builder b) {
            b.addAnimation("shin_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_20(AnimationDefinition.Builder b) {
            b.addAnimation("paw_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_21(AnimationDefinition.Builder b) {
            b.addAnimation("leg_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_22(AnimationDefinition.Builder b) {
            b.addAnimation("shin_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_23(AnimationDefinition.Builder b) {
            b.addAnimation("paw_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_24(AnimationDefinition.Builder b) {
            b.addAnimation("leg_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_25(AnimationDefinition.Builder b) {
            b.addAnimation("shin_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_26(AnimationDefinition.Builder b) {
            b.addAnimation("paw_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_27(AnimationDefinition.Builder b) {
            b.addAnimation("leg_br", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_28(AnimationDefinition.Builder b) {
            b.addAnimation("shin_br", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_29(AnimationDefinition.Builder b) {
            b.addAnimation("paw_br", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.55F, 0.0F, 0.0F, 0.0F)
            ));
        }
        static AnimationDefinition create() {
            AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(0.55F);
            ch_0(b);
            ch_1(b);
            ch_2(b);
            ch_3(b);
            ch_4(b);
            ch_5(b);
            ch_6(b);
            ch_7(b);
            ch_8(b);
            ch_9(b);
            ch_10(b);
            ch_11(b);
            ch_12(b);
            ch_13(b);
            ch_14(b);
            ch_15(b);
            ch_16(b);
            ch_17(b);
            ch_18(b);
            ch_19(b);
            ch_20(b);
            ch_21(b);
            ch_22(b);
            ch_23(b);
            ch_24(b);
            ch_25(b);
            ch_26(b);
            ch_27(b);
            ch_28(b);
            ch_29(b);
            return b.build();
        }
    }

    private static final class ClimbIdleAnimBuilder {
        private static void ch_0_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -87.0F, 0.0F, 0.0F),
                rotL(0.08F, -87.281F, -0.214F, -0.143F),
                rotL(0.12F, -87.41F, -0.319F, -0.213F),
                rotL(0.16F, -87.526F, -0.422F, -0.281F),
                rotL(0.2F, -87.626F, -0.521F, -0.347F),
                rotL(0.22F, -87.668F, -0.569F, -0.379F),
                rotL(0.26F, -87.736F, -0.661F, -0.441F),
                rotL(0.28F, -87.761F, -0.705F, -0.47F),
                rotL(0.3F, -87.78F, -0.748F, -0.499F),
                rotL(0.32F, -87.793F, -0.789F, -0.526F),
                rotL(0.34F, -87.799F, -0.829F, -0.553F),
                rotL(0.36F, -87.799F, -0.867F, -0.578F),
                rotL(0.38F, -87.793F, -0.904F, -0.603F),
                rotL(0.4F, -87.78F, -0.938F, -0.625F),
                rotL(0.42F, -87.761F, -0.971F, -0.647F),
                rotL(0.44F, -87.736F, -1.002F, -0.668F),
                rotL(0.48F, -87.668F, -1.057F, -0.705F),
                rotL(0.5F, -87.626F, -1.081F, -0.721F),
                rotL(0.54F, -87.526F, -1.123F, -0.749F),
                rotL(0.58F, -87.41F, -1.157F, -0.771F),
                rotL(0.62F, -87.281F, -1.181F, -0.787F),
                rotL(0.68F, -87.072F, -1.199F, -0.799F),
                rotL(0.72F, -86.928F, -1.199F, -0.799F),
                rotL(0.78F, -86.719F, -1.181F, -0.787F),
                rotL(0.82F, -86.59F, -1.157F, -0.771F),
                rotL(0.86F, -86.474F, -1.123F, -0.749F),
                rotL(0.9F, -86.374F, -1.081F, -0.721F),
                rotL(0.92F, -86.332F, -1.057F, -0.705F),
                rotL(0.96F, -86.264F, -1.002F, -0.668F),
                rotL(0.98F, -86.239F, -0.971F, -0.647F),
                rotL(1.0F, -86.22F, -0.938F, -0.625F),
                rotL(1.02F, -86.207F, -0.904F, -0.603F),
                rotL(1.04F, -86.201F, -0.867F, -0.578F),
                rotL(1.06F, -86.201F, -0.829F, -0.553F),
                rotL(1.08F, -86.207F, -0.789F, -0.526F),
                rotL(1.1F, -86.22F, -0.748F, -0.499F),
                rotL(1.12F, -86.239F, -0.705F, -0.47F),
                rotL(1.14F, -86.264F, -0.661F, -0.441F),
                rotL(1.18F, -86.332F, -0.569F, -0.379F),
                rotL(1.2F, -86.374F, -0.521F, -0.347F),
                rotL(1.24F, -86.474F, -0.422F, -0.281F),
                rotL(1.28F, -86.59F, -0.319F, -0.213F),
                rotL(1.34F, -86.787F, -0.161F, -0.107F),
                rotL(1.46F, -87.213F, 0.161F, 0.107F),
                rotL(1.5F, -87.347F, 0.267F, 0.178F),
                rotL(1.54F, -87.47F, 0.371F, 0.247F),
                rotL(1.58F, -87.578F, 0.472F, 0.314F),
                rotL(1.6F, -87.626F, 0.521F, 0.347F),
                rotL(1.62F, -87.668F, 0.569F, 0.379F),
                rotL(1.66F, -87.736F, 0.661F, 0.441F)
            ));
        }
        private static void ch_0_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.68F, -87.761F, 0.705F, 0.47F),
                rotL(1.7F, -87.78F, 0.748F, 0.499F),
                rotL(1.72F, -87.793F, 0.789F, 0.526F),
                rotL(1.74F, -87.799F, 0.829F, 0.553F),
                rotL(1.76F, -87.799F, 0.867F, 0.578F),
                rotL(1.78F, -87.793F, 0.904F, 0.603F),
                rotL(1.8F, -87.78F, 0.938F, 0.625F),
                rotL(1.82F, -87.761F, 0.971F, 0.647F),
                rotL(1.84F, -87.736F, 1.002F, 0.668F),
                rotL(1.88F, -87.668F, 1.057F, 0.705F),
                rotL(1.9F, -87.626F, 1.081F, 0.721F),
                rotL(1.94F, -87.526F, 1.123F, 0.749F),
                rotL(1.98F, -87.41F, 1.157F, 0.771F),
                rotL(2.02F, -87.281F, 1.181F, 0.787F),
                rotL(2.08F, -87.072F, 1.199F, 0.799F),
                rotL(2.12F, -86.928F, 1.199F, 0.799F),
                rotL(2.18F, -86.719F, 1.181F, 0.787F),
                rotL(2.22F, -86.59F, 1.157F, 0.771F),
                rotL(2.26F, -86.474F, 1.123F, 0.749F),
                rotL(2.3F, -86.374F, 1.081F, 0.721F),
                rotL(2.32F, -86.332F, 1.057F, 0.705F),
                rotL(2.36F, -86.264F, 1.002F, 0.668F),
                rotL(2.38F, -86.239F, 0.971F, 0.647F),
                rotL(2.4F, -86.22F, 0.938F, 0.625F),
                rotL(2.42F, -86.207F, 0.904F, 0.603F),
                rotL(2.44F, -86.201F, 0.867F, 0.578F),
                rotL(2.46F, -86.201F, 0.829F, 0.553F),
                rotL(2.48F, -86.207F, 0.789F, 0.526F),
                rotL(2.5F, -86.22F, 0.748F, 0.499F),
                rotL(2.52F, -86.239F, 0.705F, 0.47F),
                rotL(2.54F, -86.264F, 0.661F, 0.441F),
                rotL(2.58F, -86.332F, 0.569F, 0.379F),
                rotL(2.6F, -86.374F, 0.521F, 0.347F),
                rotL(2.64F, -86.474F, 0.422F, 0.281F),
                rotL(2.68F, -86.59F, 0.319F, 0.213F),
                rotL(2.74F, -86.787F, 0.161F, 0.107F),
                rotL(2.8F, -87.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_0(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(87);
            ch_0_p0(kfs);
            ch_0_p1(kfs);
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_1(AnimationDefinition.Builder b) {
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                posL(0.0F, 0.0F, 1.45F, 2.22F),
                posL(0.2F, -0.052F, 1.56F, 2.142F),
                posL(0.3F, -0.075F, 1.587F, 2.123F),
                posL(0.4F, -0.094F, 1.587F, 2.123F),
                posL(0.5F, -0.108F, 1.56F, 2.142F),
                posL(0.88F, -0.11F, 1.349F, 2.292F),
                posL(1.0F, -0.094F, 1.313F, 2.317F),
                posL(1.1F, -0.075F, 1.313F, 2.317F),
                posL(1.22F, -0.047F, 1.349F, 2.292F),
                posL(1.6F, 0.052F, 1.56F, 2.142F),
                posL(1.7F, 0.075F, 1.587F, 2.123F),
                posL(1.8F, 0.094F, 1.587F, 2.123F),
                posL(1.9F, 0.108F, 1.56F, 2.142F),
                posL(2.28F, 0.11F, 1.349F, 2.292F),
                posL(2.4F, 0.094F, 1.313F, 2.317F),
                posL(2.5F, 0.075F, 1.313F, 2.317F),
                posL(2.62F, 0.047F, 1.349F, 2.292F),
                posL(2.8F, 0.0F, 1.45F, 2.22F)
            ));
        }
        private static void ch_2_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -1.5F, 0.0F, 0.0F),
                rotL(0.08F, -1.219F, -0.393F, 0.0F),
                rotL(0.12F, -1.09F, -0.585F, 0.0F),
                rotL(0.16F, -0.974F, -0.773F, 0.0F),
                rotL(0.2F, -0.875F, -0.955F, 0.0F),
                rotL(0.22F, -0.832F, -1.042F, 0.0F),
                rotL(0.24F, -0.795F, -1.128F, 0.0F),
                rotL(0.26F, -0.764F, -1.212F, 0.0F),
                rotL(0.28F, -0.739F, -1.293F, 0.0F),
                rotL(0.3F, -0.72F, -1.372F, 0.0F),
                rotL(0.32F, -0.707F, -1.448F, 0.0F),
                rotL(0.34F, -0.701F, -1.52F, 0.0F),
                rotL(0.36F, -0.701F, -1.59F, 0.0F),
                rotL(0.38F, -0.707F, -1.657F, 0.0F),
                rotL(0.4F, -0.72F, -1.72F, 0.0F),
                rotL(0.42F, -0.739F, -1.78F, 0.0F),
                rotL(0.44F, -0.764F, -1.836F, 0.0F),
                rotL(0.46F, -0.795F, -1.889F, 0.0F),
                rotL(0.48F, -0.832F, -1.937F, 0.0F),
                rotL(0.52F, -0.922F, -2.023F, 0.0F),
                rotL(0.56F, -1.03F, -2.092F, 0.0F),
                rotL(0.6F, -1.153F, -2.145F, 0.0F),
                rotL(0.64F, -1.287F, -2.18F, 0.0F),
                rotL(0.68F, -1.428F, -2.198F, 0.0F),
                rotL(0.72F, -1.572F, -2.198F, 0.0F),
                rotL(0.76F, -1.713F, -2.18F, 0.0F),
                rotL(0.8F, -1.847F, -2.145F, 0.0F),
                rotL(0.84F, -1.97F, -2.092F, 0.0F),
                rotL(0.88F, -2.078F, -2.023F, 0.0F),
                rotL(0.9F, -2.126F, -1.982F, 0.0F),
                rotL(0.92F, -2.168F, -1.937F, 0.0F),
                rotL(0.96F, -2.236F, -1.836F, 0.0F),
                rotL(0.98F, -2.261F, -1.78F, 0.0F),
                rotL(1.0F, -2.28F, -1.72F, 0.0F),
                rotL(1.02F, -2.293F, -1.657F, 0.0F),
                rotL(1.04F, -2.299F, -1.59F, 0.0F),
                rotL(1.06F, -2.299F, -1.52F, 0.0F),
                rotL(1.08F, -2.293F, -1.448F, 0.0F),
                rotL(1.1F, -2.28F, -1.372F, 0.0F),
                rotL(1.12F, -2.261F, -1.293F, 0.007F),
                rotL(1.14F, -2.236F, -1.212F, 0.03F),
                rotL(1.16F, -2.204F, -1.128F, 0.066F),
                rotL(1.18F, -2.168F, -1.042F, 0.113F),
                rotL(1.2F, -2.126F, -0.955F, 0.17F),
                rotL(1.24F, -2.026F, -0.773F, 0.3F),
                rotL(1.28F, -1.91F, -0.585F, 0.43F),
                rotL(1.3F, -1.847F, -0.489F, 0.487F),
                rotL(1.32F, -1.781F, -0.393F, 0.534F),
                rotL(1.34F, -1.713F, -0.295F, 0.57F),
                rotL(1.36F, -1.643F, -0.197F, 0.593F)
            ));
        }
        private static void ch_2_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.38F, -1.572F, -0.099F, 0.6F),
                rotL(1.4F, -1.5F, 0.0F, 0.593F),
                rotL(1.42F, -1.428F, 0.099F, 0.57F),
                rotL(1.44F, -1.357F, 0.197F, 0.534F),
                rotL(1.46F, -1.287F, 0.295F, 0.487F),
                rotL(1.48F, -1.219F, 0.393F, 0.43F),
                rotL(1.52F, -1.09F, 0.585F, 0.3F),
                rotL(1.56F, -0.974F, 0.773F, 0.17F),
                rotL(1.58F, -0.922F, 0.865F, 0.113F),
                rotL(1.6F, -0.875F, 0.955F, 0.066F),
                rotL(1.62F, -0.832F, 1.042F, 0.03F),
                rotL(1.64F, -0.795F, 1.128F, 0.007F),
                rotL(1.66F, -0.764F, 1.212F, 0.0F),
                rotL(1.68F, -0.739F, 1.293F, 0.0F),
                rotL(1.7F, -0.72F, 1.372F, 0.0F),
                rotL(1.72F, -0.707F, 1.448F, 0.0F),
                rotL(1.74F, -0.701F, 1.52F, 0.0F),
                rotL(1.76F, -0.701F, 1.59F, 0.0F),
                rotL(1.78F, -0.707F, 1.657F, 0.0F),
                rotL(1.8F, -0.72F, 1.72F, 0.0F),
                rotL(1.82F, -0.739F, 1.78F, 0.0F),
                rotL(1.84F, -0.764F, 1.836F, 0.0F),
                rotL(1.86F, -0.795F, 1.889F, 0.0F),
                rotL(1.88F, -0.832F, 1.937F, 0.0F),
                rotL(1.92F, -0.922F, 2.023F, 0.0F),
                rotL(1.96F, -1.03F, 2.092F, 0.0F),
                rotL(2.0F, -1.153F, 2.145F, 0.0F),
                rotL(2.04F, -1.287F, 2.18F, 0.0F),
                rotL(2.08F, -1.428F, 2.198F, 0.0F),
                rotL(2.12F, -1.572F, 2.198F, 0.0F),
                rotL(2.16F, -1.713F, 2.18F, 0.0F),
                rotL(2.2F, -1.847F, 2.145F, 0.0F),
                rotL(2.24F, -1.97F, 2.092F, 0.0F),
                rotL(2.28F, -2.078F, 2.023F, 0.0F),
                rotL(2.3F, -2.126F, 1.982F, 0.0F),
                rotL(2.32F, -2.168F, 1.937F, 0.0F),
                rotL(2.36F, -2.236F, 1.836F, 0.0F),
                rotL(2.38F, -2.261F, 1.78F, 0.0F),
                rotL(2.4F, -2.28F, 1.72F, 0.0F),
                rotL(2.42F, -2.293F, 1.657F, 0.0F),
                rotL(2.44F, -2.299F, 1.59F, 0.0F),
                rotL(2.46F, -2.299F, 1.52F, 0.0F),
                rotL(2.48F, -2.293F, 1.448F, 0.0F),
                rotL(2.5F, -2.28F, 1.372F, 0.0F),
                rotL(2.52F, -2.261F, 1.293F, 0.0F),
                rotL(2.54F, -2.236F, 1.212F, 0.0F),
                rotL(2.58F, -2.168F, 1.042F, 0.0F),
                rotL(2.6F, -2.126F, 0.955F, 0.0F),
                rotL(2.64F, -2.026F, 0.773F, 0.0F),
                rotL(2.68F, -1.91F, 0.585F, 0.0F)
            ));
        }
        private static void ch_2_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.74F, -1.713F, 0.295F, 0.0F),
                rotL(2.8F, -1.5F, 0.0F, 0.0F)
            ));
        }
        private static void ch_2(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(102);
            ch_2_p0(kfs);
            ch_2_p1(kfs);
            ch_2_p2(kfs);
            b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_3(AnimationDefinition.Builder b) {
            b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.POSITION,
                posL(0.0F, 0.0F, 0.0F, 0.0F),
                posL(0.22F, 0.0F, 0.067F, 0.0F),
                posL(0.36F, 0.0F, 0.08F, 0.0F),
                posL(0.54F, 0.0F, 0.053F, 0.0F),
                posL(0.92F, 0.0F, -0.067F, 0.0F),
                posL(1.06F, 0.0F, -0.08F, 0.0F),
                posL(1.24F, 0.0F, -0.053F, 0.0F),
                posL(1.62F, 0.0F, 0.067F, 0.0F),
                posL(1.76F, 0.0F, 0.08F, 0.0F),
                posL(1.94F, 0.0F, 0.053F, 0.0F),
                posL(2.32F, 0.0F, -0.067F, 0.0F),
                posL(2.46F, 0.0F, -0.08F, 0.0F),
                posL(2.64F, 0.0F, -0.053F, 0.0F),
                posL(2.8F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_4_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 1.5F, 0.0F, 0.0F),
                rotL(0.1F, 1.283F, 0.401F, 0.0F),
                rotL(0.16F, 1.171F, 0.632F, 0.0F),
                rotL(0.2F, 1.109F, 0.781F, 0.0F),
                rotL(0.24F, 1.06F, 0.923F, 0.0F),
                rotL(0.28F, 1.024F, 1.058F, 0.0F),
                rotL(0.32F, 1.004F, 1.184F, 0.0F),
                rotL(0.36F, 1.0F, 1.301F, 0.0F),
                rotL(0.4F, 1.012F, 1.407F, 0.0F),
                rotL(0.44F, 1.04F, 1.502F, 0.0F),
                rotL(0.48F, 1.083F, 1.585F, 0.0F),
                rotL(0.52F, 1.139F, 1.655F, 0.0F),
                rotL(0.56F, 1.206F, 1.712F, 0.0F),
                rotL(0.6F, 1.283F, 1.755F, 0.0F),
                rotL(0.64F, 1.367F, 1.784F, 0.0F),
                rotL(0.68F, 1.455F, 1.798F, 0.0F),
                rotL(0.72F, 1.545F, 1.798F, 0.0F),
                rotL(0.76F, 1.633F, 1.784F, 0.0F),
                rotL(0.8F, 1.717F, 1.755F, 0.0F),
                rotL(0.84F, 1.794F, 1.712F, 0.0F),
                rotL(0.88F, 1.861F, 1.655F, 0.0F),
                rotL(0.92F, 1.917F, 1.585F, 0.0F),
                rotL(0.96F, 1.96F, 1.502F, 0.0F),
                rotL(1.0F, 1.988F, 1.407F, 0.0F),
                rotL(1.04F, 2.0F, 1.301F, 0.0F),
                rotL(1.08F, 1.996F, 1.184F, 0.0F),
                rotL(1.12F, 1.976F, 1.058F, 0.0F),
                rotL(1.16F, 1.94F, 0.923F, 0.0F),
                rotL(1.2F, 1.891F, 0.781F, 0.0F),
                rotL(1.24F, 1.829F, 0.632F, 0.0F),
                rotL(1.3F, 1.717F, 0.401F, 0.0F),
                rotL(1.5F, 1.283F, -0.401F, 0.0F),
                rotL(1.56F, 1.171F, -0.632F, 0.0F),
                rotL(1.6F, 1.109F, -0.781F, 0.0F),
                rotL(1.64F, 1.06F, -0.923F, 0.0F),
                rotL(1.68F, 1.024F, -1.058F, 0.0F),
                rotL(1.72F, 1.004F, -1.184F, 0.0F),
                rotL(1.76F, 1.0F, -1.301F, 0.0F),
                rotL(1.8F, 1.012F, -1.407F, 0.0F),
                rotL(1.84F, 1.04F, -1.502F, 0.0F),
                rotL(1.88F, 1.083F, -1.585F, 0.0F),
                rotL(1.92F, 1.139F, -1.655F, 0.0F),
                rotL(1.96F, 1.206F, -1.712F, 0.0F),
                rotL(2.0F, 1.283F, -1.755F, 0.0F),
                rotL(2.04F, 1.367F, -1.784F, 0.0F),
                rotL(2.08F, 1.455F, -1.798F, 0.0F),
                rotL(2.12F, 1.545F, -1.798F, 0.0F),
                rotL(2.16F, 1.633F, -1.784F, 0.0F),
                rotL(2.2F, 1.717F, -1.755F, 0.0F),
                rotL(2.24F, 1.794F, -1.712F, 0.0F)
            ));
        }
        private static void ch_4_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.28F, 1.861F, -1.655F, 0.0F),
                rotL(2.32F, 1.917F, -1.585F, 0.0F),
                rotL(2.36F, 1.96F, -1.502F, 0.0F),
                rotL(2.4F, 1.988F, -1.407F, 0.0F),
                rotL(2.44F, 2.0F, -1.301F, 0.0F),
                rotL(2.48F, 1.996F, -1.184F, 0.0F),
                rotL(2.52F, 1.976F, -1.058F, 0.0F),
                rotL(2.56F, 1.94F, -0.923F, 0.0F),
                rotL(2.6F, 1.891F, -0.781F, 0.0F),
                rotL(2.64F, 1.829F, -0.632F, 0.0F),
                rotL(2.7F, 1.717F, -0.401F, 0.0F),
                rotL(2.8F, 1.5F, 0.0F, 0.0F)
            ));
        }
        private static void ch_4(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(62);
            ch_4_p0(kfs);
            ch_4_p1(kfs);
            b.addAnimation("mid_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_5_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 2.5F, 0.0F, 0.0F),
                rotL(0.1F, 2.326F, 0.489F, 0.0F),
                rotL(0.16F, 2.237F, 0.773F, 0.0F),
                rotL(0.2F, 2.187F, 0.955F, 0.0F),
                rotL(0.26F, 2.132F, 1.212F, 0.0F),
                rotL(0.3F, 2.11F, 1.372F, 0.0F),
                rotL(0.34F, 2.1F, 1.52F, 0.0F),
                rotL(0.38F, 2.104F, 1.657F, 0.0F),
                rotL(0.42F, 2.12F, 1.78F, 0.0F),
                rotL(0.46F, 2.148F, 1.889F, 0.0F),
                rotL(0.5F, 2.187F, 1.982F, 0.0F),
                rotL(0.54F, 2.237F, 2.06F, 0.0F),
                rotL(0.58F, 2.295F, 2.121F, 0.0F),
                rotL(0.62F, 2.36F, 2.165F, 0.0F),
                rotL(0.66F, 2.429F, 2.191F, 0.0F),
                rotL(0.7F, 2.5F, 2.2F, 0.0F),
                rotL(0.74F, 2.571F, 2.191F, 0.0F),
                rotL(0.78F, 2.64F, 2.165F, 0.0F),
                rotL(0.82F, 2.705F, 2.121F, 0.0F),
                rotL(0.86F, 2.763F, 2.06F, 0.0F),
                rotL(0.9F, 2.813F, 1.982F, 0.0F),
                rotL(0.94F, 2.852F, 1.889F, 0.0F),
                rotL(0.98F, 2.88F, 1.78F, 0.0F),
                rotL(1.02F, 2.896F, 1.657F, 0.0F),
                rotL(1.06F, 2.9F, 1.52F, 0.0F),
                rotL(1.1F, 2.89F, 1.372F, 0.0F),
                rotL(1.14F, 2.868F, 1.212F, 0.0F),
                rotL(1.18F, 2.834F, 1.042F, 0.0F),
                rotL(1.24F, 2.763F, 0.773F, 0.0F),
                rotL(1.3F, 2.674F, 0.489F, 0.0F),
                rotL(1.5F, 2.326F, -0.489F, 0.0F),
                rotL(1.56F, 2.237F, -0.773F, 0.0F),
                rotL(1.6F, 2.187F, -0.955F, 0.0F),
                rotL(1.66F, 2.132F, -1.212F, 0.0F),
                rotL(1.7F, 2.11F, -1.372F, 0.0F),
                rotL(1.74F, 2.1F, -1.52F, 0.0F),
                rotL(1.78F, 2.104F, -1.657F, 0.0F),
                rotL(1.82F, 2.12F, -1.78F, 0.0F),
                rotL(1.86F, 2.148F, -1.889F, 0.0F),
                rotL(1.9F, 2.187F, -1.982F, 0.0F),
                rotL(1.94F, 2.237F, -2.06F, 0.0F),
                rotL(1.98F, 2.295F, -2.121F, 0.0F),
                rotL(2.02F, 2.36F, -2.165F, 0.0F),
                rotL(2.06F, 2.429F, -2.191F, 0.0F),
                rotL(2.1F, 2.5F, -2.2F, 0.0F),
                rotL(2.14F, 2.571F, -2.191F, 0.0F),
                rotL(2.18F, 2.64F, -2.165F, 0.0F),
                rotL(2.22F, 2.705F, -2.121F, 0.0F),
                rotL(2.26F, 2.763F, -2.06F, 0.0F),
                rotL(2.3F, 2.813F, -1.982F, 0.0F)
            ));
        }
        private static void ch_5_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.34F, 2.852F, -1.889F, 0.0F),
                rotL(2.38F, 2.88F, -1.78F, 0.0F),
                rotL(2.42F, 2.896F, -1.657F, 0.0F),
                rotL(2.46F, 2.9F, -1.52F, 0.0F),
                rotL(2.5F, 2.89F, -1.372F, 0.0F),
                rotL(2.54F, 2.868F, -1.212F, 0.0F),
                rotL(2.58F, 2.834F, -1.042F, 0.0F),
                rotL(2.64F, 2.763F, -0.773F, 0.0F),
                rotL(2.7F, 2.674F, -0.489F, 0.0F),
                rotL(2.8F, 2.5F, 0.0F, 0.0F)
            ));
        }
        private static void ch_5(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(60);
            ch_5_p0(kfs);
            ch_5_p1(kfs);
            b.addAnimation("pelvis_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_6_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 16.0F, 0.0F, 0.0F),
                rotL(0.06F, 15.521F, -0.738F, 0.0F),
                rotL(0.08F, 15.367F, -0.982F, 0.0F),
                rotL(0.1F, 15.219F, -1.224F, 0.0F),
                rotL(0.12F, 15.077F, -1.463F, 0.0F),
                rotL(0.14F, 14.942F, -1.7F, 0.0F),
                rotL(0.16F, 14.816F, -1.933F, 0.0F),
                rotL(0.18F, 14.699F, -2.162F, 0.0F),
                rotL(0.2F, 14.593F, -2.386F, 0.0F),
                rotL(0.22F, 14.498F, -2.606F, 0.0F),
                rotL(0.24F, 14.415F, -2.821F, 0.0F),
                rotL(0.26F, 14.345F, -3.03F, 0.0F),
                rotL(0.28F, 14.288F, -3.233F, 0.0F),
                rotL(0.3F, 14.245F, -3.429F, 0.0F),
                rotL(0.32F, 14.216F, -3.619F, 0.0F),
                rotL(0.34F, 14.202F, -3.801F, 0.0F),
                rotL(0.36F, 14.202F, -3.975F, 0.0F),
                rotL(0.38F, 14.216F, -4.142F, 0.0F),
                rotL(0.4F, 14.245F, -4.3F, 0.0F),
                rotL(0.42F, 14.288F, -4.45F, 0.0F),
                rotL(0.44F, 14.345F, -4.59F, 0.0F),
                rotL(0.46F, 14.415F, -4.721F, 0.0F),
                rotL(0.48F, 14.498F, -4.843F, 0.0F),
                rotL(0.5F, 14.593F, -4.955F, 0.0F),
                rotL(0.52F, 14.699F, -5.057F, 0.0F),
                rotL(0.54F, 14.816F, -5.149F, 0.0F),
                rotL(0.56F, 14.942F, -5.231F, 0.0F),
                rotL(0.58F, 15.077F, -5.302F, 0.0F),
                rotL(0.6F, 15.219F, -5.362F, 0.0F),
                rotL(0.62F, 15.367F, -5.412F, 0.0F),
                rotL(0.64F, 15.521F, -5.45F, 0.0F),
                rotL(0.66F, 15.679F, -5.478F, 0.0F),
                rotL(0.68F, 15.839F, -5.495F, 0.0F),
                rotL(0.7F, 16.0F, -5.5F, 0.0F),
                rotL(0.72F, 16.161F, -5.495F, 0.0F),
                rotL(0.74F, 16.321F, -5.478F, 0.0F),
                rotL(0.76F, 16.479F, -5.45F, 0.0F),
                rotL(0.78F, 16.633F, -5.412F, 0.0F),
                rotL(0.8F, 16.781F, -5.362F, 0.0F),
                rotL(0.82F, 16.923F, -5.302F, 0.0F),
                rotL(0.84F, 17.058F, -5.231F, 0.0F),
                rotL(0.86F, 17.184F, -5.149F, 0.0F),
                rotL(0.88F, 17.301F, -5.057F, 0.0F),
                rotL(0.9F, 17.407F, -4.955F, 0.0F),
                rotL(0.92F, 17.502F, -4.843F, 0.0F),
                rotL(0.94F, 17.585F, -4.721F, 0.0F),
                rotL(0.96F, 17.655F, -4.59F, 0.0F),
                rotL(0.98F, 17.712F, -4.45F, 0.0F),
                rotL(1.0F, 17.755F, -4.3F, 0.0F),
                rotL(1.02F, 17.784F, -4.142F, 0.0F)
            ));
        }
        private static void ch_6_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.04F, 17.798F, -3.975F, 0.0F),
                rotL(1.06F, 17.798F, -3.801F, 0.0F),
                rotL(1.08F, 17.784F, -3.619F, 0.0F),
                rotL(1.1F, 17.755F, -3.429F, 0.0F),
                rotL(1.12F, 17.712F, -3.233F, 0.0F),
                rotL(1.14F, 17.655F, -3.03F, 0.0F),
                rotL(1.16F, 17.585F, -2.821F, 0.0F),
                rotL(1.18F, 17.502F, -2.606F, 0.0F),
                rotL(1.2F, 17.407F, -2.386F, 0.0F),
                rotL(1.22F, 17.301F, -2.162F, 0.0F),
                rotL(1.24F, 17.184F, -1.933F, 0.0F),
                rotL(1.26F, 17.058F, -1.7F, 0.0F),
                rotL(1.28F, 16.923F, -1.463F, 0.0F),
                rotL(1.3F, 16.781F, -1.224F, 0.0F),
                rotL(1.32F, 16.633F, -0.982F, 0.0F),
                rotL(1.36F, 16.321F, -0.493F, 0.0F),
                rotL(1.46F, 15.521F, 0.738F, 0.0F),
                rotL(1.48F, 15.367F, 0.982F, 0.0F),
                rotL(1.5F, 15.219F, 1.224F, 0.0F),
                rotL(1.52F, 15.077F, 1.463F, 0.0F),
                rotL(1.54F, 14.942F, 1.7F, 0.0F),
                rotL(1.56F, 14.816F, 1.933F, 0.0F),
                rotL(1.58F, 14.699F, 2.162F, 0.0F),
                rotL(1.6F, 14.593F, 2.386F, 0.0F),
                rotL(1.62F, 14.498F, 2.606F, 0.0F),
                rotL(1.64F, 14.415F, 2.821F, 0.0F),
                rotL(1.66F, 14.345F, 3.03F, 0.0F),
                rotL(1.68F, 14.288F, 3.233F, 0.0F),
                rotL(1.7F, 14.245F, 3.429F, 0.0F),
                rotL(1.72F, 14.216F, 3.619F, 0.0F),
                rotL(1.74F, 14.202F, 3.801F, 0.0F),
                rotL(1.76F, 14.202F, 3.975F, 0.0F),
                rotL(1.78F, 14.216F, 4.142F, 0.0F),
                rotL(1.8F, 14.245F, 4.3F, 0.0F),
                rotL(1.82F, 14.288F, 4.45F, 0.0F),
                rotL(1.84F, 14.345F, 4.59F, 0.0F),
                rotL(1.86F, 14.415F, 4.721F, 0.0F),
                rotL(1.88F, 14.498F, 4.843F, 0.0F),
                rotL(1.9F, 14.593F, 4.955F, 0.0F),
                rotL(1.92F, 14.699F, 5.057F, 0.0F),
                rotL(1.94F, 14.816F, 5.149F, 0.0F),
                rotL(1.96F, 14.942F, 5.231F, 0.0F),
                rotL(1.98F, 15.077F, 5.302F, 0.0F),
                rotL(2.0F, 15.219F, 5.362F, 0.0F),
                rotL(2.02F, 15.367F, 5.412F, 0.0F),
                rotL(2.04F, 15.521F, 5.45F, 0.0F),
                rotL(2.06F, 15.679F, 5.478F, 0.0F),
                rotL(2.08F, 15.839F, 5.495F, 0.0F),
                rotL(2.1F, 16.0F, 5.5F, 0.0F),
                rotL(2.12F, 16.161F, 5.495F, 0.0F)
            ));
        }
        private static void ch_6_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.14F, 16.321F, 5.478F, 0.0F),
                rotL(2.16F, 16.479F, 5.45F, 0.0F),
                rotL(2.18F, 16.633F, 5.412F, 0.0F),
                rotL(2.2F, 16.781F, 5.362F, 0.0F),
                rotL(2.22F, 16.923F, 5.302F, 0.0F),
                rotL(2.24F, 17.058F, 5.231F, 0.0F),
                rotL(2.26F, 17.184F, 5.149F, 0.0F),
                rotL(2.28F, 17.301F, 5.057F, 0.0F),
                rotL(2.3F, 17.407F, 4.955F, 0.0F),
                rotL(2.32F, 17.502F, 4.843F, 0.0F),
                rotL(2.34F, 17.585F, 4.721F, 0.0F),
                rotL(2.36F, 17.655F, 4.59F, 0.0F),
                rotL(2.38F, 17.712F, 4.45F, 0.0F),
                rotL(2.4F, 17.755F, 4.3F, 0.0F),
                rotL(2.42F, 17.784F, 4.142F, 0.0F),
                rotL(2.44F, 17.798F, 3.975F, 0.0F),
                rotL(2.46F, 17.798F, 3.801F, 0.0F),
                rotL(2.48F, 17.784F, 3.619F, 0.0F),
                rotL(2.5F, 17.755F, 3.429F, 0.0F),
                rotL(2.52F, 17.712F, 3.233F, 0.0F),
                rotL(2.54F, 17.655F, 3.03F, 0.0F),
                rotL(2.56F, 17.585F, 2.821F, 0.0F),
                rotL(2.58F, 17.502F, 2.606F, 0.0F),
                rotL(2.6F, 17.407F, 2.386F, 0.0F),
                rotL(2.62F, 17.301F, 2.162F, 0.0F),
                rotL(2.64F, 17.184F, 1.933F, 0.0F),
                rotL(2.66F, 17.058F, 1.7F, 0.0F),
                rotL(2.68F, 16.923F, 1.463F, 0.0F),
                rotL(2.7F, 16.781F, 1.224F, 0.0F),
                rotL(2.72F, 16.633F, 0.982F, 0.0F),
                rotL(2.76F, 16.321F, 0.493F, 0.0F),
                rotL(2.8F, 16.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_6(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(132);
            ch_6_p0(kfs);
            ch_6_p1(kfs);
            ch_6_p2(kfs);
            b.addAnimation("neck_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_7_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 11.8F, 0.0F, 0.0F),
                rotL(0.02F, 11.802F, -0.426F, -0.157F),
                rotL(0.06F, 11.82F, -1.275F, -0.47F),
                rotL(0.1F, 11.855F, -2.114F, -0.779F),
                rotL(0.14F, 11.908F, -2.936F, -1.082F),
                rotL(0.16F, 11.94F, -3.338F, -1.23F),
                rotL(0.18F, 11.977F, -3.734F, -1.376F),
                rotL(0.2F, 12.018F, -4.122F, -1.519F),
                rotL(0.22F, 12.063F, -4.502F, -1.659F),
                rotL(0.24F, 12.111F, -4.872F, -1.795F),
                rotL(0.26F, 12.164F, -5.234F, -1.928F),
                rotL(0.28F, 12.22F, -5.584F, -2.057F),
                rotL(0.3F, 12.28F, -5.923F, -2.182F),
                rotL(0.32F, 12.343F, -6.25F, -2.303F),
                rotL(0.34F, 12.41F, -6.565F, -2.419F),
                rotL(0.36F, 12.48F, -6.867F, -2.53F),
                rotL(0.38F, 12.553F, -7.154F, -2.636F),
                rotL(0.4F, 12.628F, -7.427F, -2.736F),
                rotL(0.42F, 12.707F, -7.686F, -2.832F),
                rotL(0.44F, 12.788F, -7.928F, -2.921F),
                rotL(0.46F, 12.872F, -8.155F, -3.005F),
                rotL(0.48F, 12.957F, -8.366F, -3.082F),
                rotL(0.5F, 13.046F, -8.559F, -3.153F),
                rotL(0.52F, 13.135F, -8.736F, -3.218F),
                rotL(0.54F, 13.227F, -8.894F, -3.277F),
                rotL(0.56F, 13.32F, -9.035F, -3.329F),
                rotL(0.58F, 13.415F, -9.158F, -3.374F),
                rotL(0.6F, 13.511F, -9.262F, -3.412F),
                rotL(0.62F, 13.607F, -9.347F, -3.444F),
                rotL(0.64F, 13.705F, -9.414F, -3.468F),
                rotL(0.66F, 13.803F, -9.462F, -3.486F),
                rotL(0.68F, 13.901F, -9.49F, -3.497F),
                rotL(0.7F, 14.0F, -9.5F, -3.5F),
                rotL(0.72F, 14.099F, -9.49F, -3.497F),
                rotL(0.74F, 14.197F, -9.462F, -3.486F),
                rotL(0.76F, 14.295F, -9.414F, -3.468F),
                rotL(0.78F, 14.393F, -9.347F, -3.444F),
                rotL(0.8F, 14.489F, -9.262F, -3.412F),
                rotL(0.82F, 14.585F, -9.158F, -3.374F),
                rotL(0.84F, 14.68F, -9.035F, -3.329F),
                rotL(0.86F, 14.773F, -8.894F, -3.277F),
                rotL(0.88F, 14.865F, -8.736F, -3.218F),
                rotL(0.9F, 14.954F, -8.559F, -3.153F),
                rotL(0.92F, 15.043F, -8.366F, -3.082F),
                rotL(0.94F, 15.128F, -8.155F, -3.005F),
                rotL(0.96F, 15.212F, -7.928F, -2.921F),
                rotL(0.98F, 15.293F, -7.686F, -2.832F),
                rotL(1.0F, 15.372F, -7.427F, -2.736F),
                rotL(1.02F, 15.447F, -7.154F, -2.636F),
                rotL(1.04F, 15.52F, -6.867F, -2.53F)
            ));
        }
        private static void ch_7_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.06F, 15.59F, -6.565F, -2.419F),
                rotL(1.08F, 15.657F, -6.25F, -2.303F),
                rotL(1.1F, 15.72F, -5.923F, -2.182F),
                rotL(1.12F, 15.78F, -5.584F, -2.057F),
                rotL(1.14F, 15.836F, -5.234F, -1.928F),
                rotL(1.16F, 15.889F, -4.872F, -1.795F),
                rotL(1.18F, 15.937F, -4.502F, -1.659F),
                rotL(1.2F, 15.982F, -4.122F, -1.519F),
                rotL(1.22F, 16.023F, -3.734F, -1.376F),
                rotL(1.24F, 16.06F, -3.338F, -1.23F),
                rotL(1.26F, 16.092F, -2.936F, -1.082F),
                rotL(1.28F, 16.121F, -2.527F, -0.931F),
                rotL(1.32F, 16.165F, -1.696F, -0.625F),
                rotL(1.36F, 16.191F, -0.852F, -0.314F),
                rotL(1.38F, 16.198F, -0.426F, -0.157F),
                rotL(1.42F, 16.198F, 0.426F, 0.157F),
                rotL(1.46F, 16.18F, 1.275F, 0.47F),
                rotL(1.5F, 16.145F, 2.114F, 0.779F),
                rotL(1.52F, 16.121F, 2.527F, 0.931F),
                rotL(1.54F, 16.092F, 2.936F, 1.082F),
                rotL(1.56F, 16.06F, 3.338F, 1.23F),
                rotL(1.58F, 16.023F, 3.734F, 1.376F),
                rotL(1.6F, 15.982F, 4.122F, 1.519F),
                rotL(1.62F, 15.937F, 4.502F, 1.659F),
                rotL(1.64F, 15.889F, 4.872F, 1.795F),
                rotL(1.66F, 15.836F, 5.234F, 1.928F),
                rotL(1.68F, 15.78F, 5.584F, 2.057F),
                rotL(1.7F, 15.72F, 5.923F, 2.182F),
                rotL(1.72F, 15.657F, 6.25F, 2.303F),
                rotL(1.74F, 15.59F, 6.565F, 2.419F),
                rotL(1.76F, 15.52F, 6.867F, 2.53F),
                rotL(1.78F, 15.447F, 7.154F, 2.636F),
                rotL(1.8F, 15.372F, 7.427F, 2.736F),
                rotL(1.82F, 15.293F, 7.686F, 2.832F),
                rotL(1.84F, 15.212F, 7.928F, 2.921F),
                rotL(1.86F, 15.128F, 8.155F, 3.005F),
                rotL(1.88F, 15.043F, 8.366F, 3.082F),
                rotL(1.9F, 14.954F, 8.559F, 3.153F),
                rotL(1.92F, 14.865F, 8.736F, 3.218F),
                rotL(1.94F, 14.773F, 8.894F, 3.277F),
                rotL(1.96F, 14.68F, 9.035F, 3.329F),
                rotL(1.98F, 14.585F, 9.158F, 3.374F),
                rotL(2.0F, 14.489F, 9.262F, 3.412F),
                rotL(2.02F, 14.393F, 9.347F, 3.444F),
                rotL(2.04F, 14.295F, 9.414F, 3.468F),
                rotL(2.06F, 14.197F, 9.462F, 3.486F),
                rotL(2.08F, 14.099F, 9.49F, 3.497F),
                rotL(2.1F, 14.0F, 9.5F, 3.5F),
                rotL(2.12F, 13.901F, 9.49F, 3.497F),
                rotL(2.14F, 13.803F, 9.462F, 3.486F)
            ));
        }
        private static void ch_7_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.16F, 13.705F, 9.414F, 3.468F),
                rotL(2.18F, 13.607F, 9.347F, 3.444F),
                rotL(2.2F, 13.511F, 9.262F, 3.412F),
                rotL(2.22F, 13.415F, 9.158F, 3.374F),
                rotL(2.24F, 13.32F, 9.035F, 3.329F),
                rotL(2.26F, 13.227F, 8.894F, 3.277F),
                rotL(2.28F, 13.135F, 8.736F, 3.218F),
                rotL(2.3F, 13.046F, 8.559F, 3.153F),
                rotL(2.32F, 12.957F, 8.366F, 3.082F),
                rotL(2.34F, 12.872F, 8.155F, 3.005F),
                rotL(2.36F, 12.788F, 7.928F, 2.921F),
                rotL(2.38F, 12.707F, 7.686F, 2.832F),
                rotL(2.4F, 12.628F, 7.427F, 2.736F),
                rotL(2.42F, 12.553F, 7.154F, 2.636F),
                rotL(2.44F, 12.48F, 6.867F, 2.53F),
                rotL(2.46F, 12.41F, 6.565F, 2.419F),
                rotL(2.48F, 12.343F, 6.25F, 2.303F),
                rotL(2.5F, 12.28F, 5.923F, 2.182F),
                rotL(2.52F, 12.22F, 5.584F, 2.057F),
                rotL(2.54F, 12.164F, 5.234F, 1.928F),
                rotL(2.56F, 12.111F, 4.872F, 1.795F),
                rotL(2.58F, 12.063F, 4.502F, 1.659F),
                rotL(2.6F, 12.018F, 4.122F, 1.519F),
                rotL(2.62F, 11.977F, 3.734F, 1.376F),
                rotL(2.64F, 11.94F, 3.338F, 1.23F),
                rotL(2.66F, 11.908F, 2.936F, 1.082F),
                rotL(2.7F, 11.855F, 2.114F, 0.779F),
                rotL(2.74F, 11.82F, 1.275F, 0.47F),
                rotL(2.78F, 11.802F, 0.426F, 0.157F),
                rotL(2.8F, 11.8F, 0.0F, 0.0F)
            ));
        }
        private static void ch_7(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(130);
            ch_7_p0(kfs);
            ch_7_p1(kfs);
            ch_7_p2(kfs);
            b.addAnimation("head_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_8_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -10.25F, 0.0F, 0.0F),
                rotL(0.04F, -10.741F, 0.0F, 0.0F),
                rotL(0.06F, -10.982F, 0.0F, 0.0F),
                rotL(0.08F, -11.216F, 0.0F, 0.0F),
                rotL(0.1F, -11.443F, 0.0F, 0.0F),
                rotL(0.12F, -11.661F, 0.0F, 0.0F),
                rotL(0.14F, -11.866F, 0.0F, 0.0F),
                rotL(0.16F, -12.059F, 0.0F, 0.0F),
                rotL(0.18F, -12.238F, 0.0F, 0.0F),
                rotL(0.2F, -12.4F, 0.0F, 0.0F),
                rotL(0.22F, -12.545F, 0.0F, 0.0F),
                rotL(0.24F, -12.672F, 0.0F, 0.0F),
                rotL(0.26F, -12.779F, 0.0F, 0.0F),
                rotL(0.28F, -12.865F, 0.0F, 0.0F),
                rotL(0.3F, -12.931F, 0.0F, 0.0F),
                rotL(0.32F, -12.975F, 0.0F, 0.0F),
                rotL(0.34F, -12.997F, 0.0F, 0.0F),
                rotL(0.36F, -12.997F, 0.0F, 0.0F),
                rotL(0.38F, -12.975F, 0.0F, 0.0F),
                rotL(0.4F, -12.931F, 0.0F, 0.0F),
                rotL(0.42F, -12.865F, 0.0F, 0.0F),
                rotL(0.44F, -12.779F, 0.0F, 0.0F),
                rotL(0.46F, -12.672F, 0.0F, 0.0F),
                rotL(0.48F, -12.545F, 0.0F, 0.0F),
                rotL(0.5F, -12.4F, 0.0F, 0.0F),
                rotL(0.52F, -12.238F, 0.0F, 0.0F),
                rotL(0.54F, -12.059F, 0.0F, 0.0F),
                rotL(0.56F, -11.866F, 0.0F, 0.0F),
                rotL(0.58F, -11.661F, 0.0F, 0.0F),
                rotL(0.6F, -11.443F, 0.0F, 0.0F),
                rotL(0.62F, -11.216F, 0.0F, 0.0F),
                rotL(0.64F, -10.982F, 0.0F, 0.0F),
                rotL(0.74F, -9.759F, 0.0F, 0.0F),
                rotL(0.76F, -9.518F, 0.0F, 0.0F),
                rotL(0.78F, -9.284F, 0.0F, 0.0F),
                rotL(0.8F, -9.057F, 0.0F, 0.0F),
                rotL(0.82F, -8.839F, 0.0F, 0.0F),
                rotL(0.84F, -8.634F, 0.0F, 0.0F),
                rotL(0.86F, -8.441F, 0.0F, 0.0F),
                rotL(0.88F, -8.262F, 0.0F, 0.0F),
                rotL(0.9F, -8.1F, 0.0F, 0.0F),
                rotL(0.92F, -7.955F, 0.0F, 0.0F),
                rotL(0.94F, -7.828F, 0.0F, 0.0F),
                rotL(0.96F, -7.721F, 0.0F, 0.0F),
                rotL(0.98F, -7.635F, 0.0F, 0.0F),
                rotL(1.0F, -7.569F, 0.0F, 0.0F),
                rotL(1.02F, -7.525F, 0.0F, 0.0F),
                rotL(1.04F, -7.503F, 0.0F, 0.0F),
                rotL(1.06F, -7.503F, 0.0F, 0.0F),
                rotL(1.08F, -7.525F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.1F, -7.569F, 0.0F, 0.0F),
                rotL(1.12F, -7.635F, 0.0F, 0.0F),
                rotL(1.14F, -7.721F, 0.0F, 0.0F),
                rotL(1.16F, -7.828F, 0.0F, 0.0F),
                rotL(1.18F, -7.955F, 0.0F, 0.0F),
                rotL(1.2F, -8.1F, 0.0F, 0.0F),
                rotL(1.22F, -8.262F, 0.0F, 0.0F),
                rotL(1.24F, -8.441F, 0.0F, 0.0F),
                rotL(1.26F, -8.634F, 0.0F, 0.0F),
                rotL(1.28F, -8.839F, 0.0F, 0.0F),
                rotL(1.3F, -9.057F, 0.0F, 0.0F),
                rotL(1.32F, -9.284F, 0.0F, 0.0F),
                rotL(1.34F, -9.518F, 0.0F, 0.0F),
                rotL(1.44F, -10.741F, 0.0F, 0.0F),
                rotL(1.46F, -10.982F, 0.0F, 0.0F),
                rotL(1.48F, -11.216F, 0.0F, 0.0F),
                rotL(1.5F, -11.443F, 0.0F, 0.0F),
                rotL(1.52F, -11.661F, 0.0F, 0.0F),
                rotL(1.54F, -11.866F, 0.0F, 0.0F),
                rotL(1.56F, -12.059F, 0.0F, 0.0F),
                rotL(1.58F, -12.238F, 0.0F, 0.0F),
                rotL(1.6F, -12.4F, 0.0F, 0.0F),
                rotL(1.62F, -12.545F, 0.0F, 0.0F),
                rotL(1.64F, -12.672F, 0.0F, 0.0F),
                rotL(1.66F, -12.779F, 0.0F, 0.0F),
                rotL(1.68F, -12.865F, 0.0F, 0.0F),
                rotL(1.7F, -12.931F, 0.0F, 0.0F),
                rotL(1.72F, -12.975F, 0.0F, 0.0F),
                rotL(1.74F, -12.997F, 0.0F, 0.0F),
                rotL(1.76F, -12.997F, 0.0F, 0.0F),
                rotL(1.78F, -12.975F, 0.0F, 0.0F),
                rotL(1.8F, -12.931F, 0.0F, 0.0F),
                rotL(1.82F, -12.865F, 0.0F, 0.0F),
                rotL(1.84F, -12.779F, 0.0F, 0.0F),
                rotL(1.86F, -12.672F, 0.0F, 0.0F),
                rotL(1.88F, -12.545F, 0.0F, 0.0F),
                rotL(1.9F, -12.4F, 0.0F, 0.0F),
                rotL(1.92F, -12.238F, 0.0F, 0.0F),
                rotL(1.94F, -12.059F, 0.0F, 0.0F),
                rotL(1.96F, -11.866F, 0.0F, 0.0F),
                rotL(1.98F, -11.661F, 0.0F, 0.0F),
                rotL(2.0F, -11.443F, 0.0F, 0.0F),
                rotL(2.02F, -11.216F, 0.0F, 0.0F),
                rotL(2.04F, -10.982F, 0.0F, 0.0F),
                rotL(2.14F, -9.759F, 0.0F, 0.0F),
                rotL(2.16F, -9.518F, 0.0F, 0.0F),
                rotL(2.18F, -9.284F, 0.0F, 0.0F),
                rotL(2.2F, -9.057F, 0.0F, 0.0F),
                rotL(2.22F, -8.839F, 0.0F, 0.0F),
                rotL(2.24F, -8.634F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.26F, -8.441F, 0.0F, 0.0F),
                rotL(2.28F, -8.262F, 0.0F, 0.0F),
                rotL(2.3F, -8.1F, 0.0F, 0.0F),
                rotL(2.32F, -7.955F, 0.0F, 0.0F),
                rotL(2.34F, -7.828F, 0.0F, 0.0F),
                rotL(2.36F, -7.721F, 0.0F, 0.0F),
                rotL(2.38F, -7.635F, 0.0F, 0.0F),
                rotL(2.4F, -7.569F, 0.0F, 0.0F),
                rotL(2.42F, -7.525F, 0.0F, 0.0F),
                rotL(2.44F, -7.503F, 0.0F, 0.0F),
                rotL(2.46F, -7.503F, 0.0F, 0.0F),
                rotL(2.48F, -7.525F, 0.0F, 0.0F),
                rotL(2.5F, -7.569F, 0.0F, 0.0F),
                rotL(2.52F, -7.635F, 0.0F, 0.0F),
                rotL(2.54F, -7.721F, 0.0F, 0.0F),
                rotL(2.56F, -7.828F, 0.0F, 0.0F),
                rotL(2.58F, -7.955F, 0.0F, 0.0F),
                rotL(2.6F, -8.1F, 0.0F, 0.0F),
                rotL(2.62F, -8.262F, 0.0F, 0.0F),
                rotL(2.64F, -8.441F, 0.0F, 0.0F),
                rotL(2.66F, -8.634F, 0.0F, 0.0F),
                rotL(2.68F, -8.839F, 0.0F, 0.0F),
                rotL(2.7F, -9.057F, 0.0F, 0.0F),
                rotL(2.72F, -9.284F, 0.0F, 0.0F),
                rotL(2.74F, -9.518F, 0.0F, 0.0F),
                rotL(2.8F, -10.25F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(126);
            ch_8_p0(kfs);
            ch_8_p1(kfs);
            ch_8_p2(kfs);
            b.addAnimation("jaw_ul_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_9_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -11.687F, 0.0F, 0.0F),
                rotL(0.02F, -11.892F, 0.0F, 0.0F),
                rotL(0.04F, -12.083F, 0.0F, 0.0F),
                rotL(0.06F, -12.259F, 0.0F, 0.0F),
                rotL(0.08F, -12.419F, 0.0F, 0.0F),
                rotL(0.1F, -12.562F, 0.0F, 0.0F),
                rotL(0.12F, -12.686F, 0.0F, 0.0F),
                rotL(0.14F, -12.791F, 0.0F, 0.0F),
                rotL(0.16F, -12.875F, 0.0F, 0.0F),
                rotL(0.18F, -12.938F, 0.0F, 0.0F),
                rotL(0.2F, -12.979F, 0.0F, 0.0F),
                rotL(0.22F, -12.998F, 0.0F, 0.0F),
                rotL(0.24F, -12.996F, 0.0F, 0.0F),
                rotL(0.26F, -12.971F, 0.0F, 0.0F),
                rotL(0.28F, -12.924F, 0.0F, 0.0F),
                rotL(0.3F, -12.855F, 0.0F, 0.0F),
                rotL(0.32F, -12.766F, 0.0F, 0.0F),
                rotL(0.34F, -12.657F, 0.0F, 0.0F),
                rotL(0.36F, -12.528F, 0.0F, 0.0F),
                rotL(0.38F, -12.38F, 0.0F, 0.0F),
                rotL(0.4F, -12.216F, 0.0F, 0.0F),
                rotL(0.42F, -12.036F, 0.0F, 0.0F),
                rotL(0.44F, -11.841F, 0.0F, 0.0F),
                rotL(0.46F, -11.633F, 0.0F, 0.0F),
                rotL(0.48F, -11.415F, 0.0F, 0.0F),
                rotL(0.5F, -11.187F, 0.0F, 0.0F),
                rotL(0.52F, -10.951F, 0.0F, 0.0F),
                rotL(0.62F, -9.728F, 0.0F, 0.0F),
                rotL(0.64F, -9.488F, 0.0F, 0.0F),
                rotL(0.66F, -9.254F, 0.0F, 0.0F),
                rotL(0.68F, -9.029F, 0.0F, 0.0F),
                rotL(0.7F, -8.813F, 0.0F, 0.0F),
                rotL(0.72F, -8.608F, 0.0F, 0.0F),
                rotL(0.74F, -8.417F, 0.0F, 0.0F),
                rotL(0.76F, -8.241F, 0.0F, 0.0F),
                rotL(0.78F, -8.081F, 0.0F, 0.0F),
                rotL(0.8F, -7.938F, 0.0F, 0.0F),
                rotL(0.82F, -7.814F, 0.0F, 0.0F),
                rotL(0.84F, -7.709F, 0.0F, 0.0F),
                rotL(0.86F, -7.625F, 0.0F, 0.0F),
                rotL(0.88F, -7.562F, 0.0F, 0.0F),
                rotL(0.9F, -7.521F, 0.0F, 0.0F),
                rotL(0.92F, -7.502F, 0.0F, 0.0F),
                rotL(0.94F, -7.504F, 0.0F, 0.0F),
                rotL(0.96F, -7.529F, 0.0F, 0.0F),
                rotL(0.98F, -7.576F, 0.0F, 0.0F),
                rotL(1.0F, -7.644F, 0.0F, 0.0F),
                rotL(1.02F, -7.734F, 0.0F, 0.0F),
                rotL(1.04F, -7.843F, 0.0F, 0.0F),
                rotL(1.06F, -7.972F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.08F, -8.12F, 0.0F, 0.0F),
                rotL(1.1F, -8.284F, 0.0F, 0.0F),
                rotL(1.12F, -8.464F, 0.0F, 0.0F),
                rotL(1.14F, -8.659F, 0.0F, 0.0F),
                rotL(1.16F, -8.867F, 0.0F, 0.0F),
                rotL(1.18F, -9.085F, 0.0F, 0.0F),
                rotL(1.2F, -9.313F, 0.0F, 0.0F),
                rotL(1.22F, -9.549F, 0.0F, 0.0F),
                rotL(1.32F, -10.772F, 0.0F, 0.0F),
                rotL(1.34F, -11.012F, 0.0F, 0.0F),
                rotL(1.36F, -11.246F, 0.0F, 0.0F),
                rotL(1.38F, -11.471F, 0.0F, 0.0F),
                rotL(1.4F, -11.687F, 0.0F, 0.0F),
                rotL(1.42F, -11.892F, 0.0F, 0.0F),
                rotL(1.44F, -12.083F, 0.0F, 0.0F),
                rotL(1.46F, -12.259F, 0.0F, 0.0F),
                rotL(1.48F, -12.419F, 0.0F, 0.0F),
                rotL(1.5F, -12.562F, 0.0F, 0.0F),
                rotL(1.52F, -12.686F, 0.0F, 0.0F),
                rotL(1.54F, -12.791F, 0.0F, 0.0F),
                rotL(1.56F, -12.875F, 0.0F, 0.0F),
                rotL(1.58F, -12.938F, 0.0F, 0.0F),
                rotL(1.6F, -12.979F, 0.0F, 0.0F),
                rotL(1.62F, -12.998F, 0.0F, 0.0F),
                rotL(1.64F, -12.996F, 0.0F, 0.0F),
                rotL(1.66F, -12.971F, 0.0F, 0.0F),
                rotL(1.68F, -12.924F, 0.0F, 0.0F),
                rotL(1.7F, -12.855F, 0.0F, 0.0F),
                rotL(1.72F, -12.766F, 0.0F, 0.0F),
                rotL(1.74F, -12.657F, 0.0F, 0.0F),
                rotL(1.76F, -12.528F, 0.0F, 0.0F),
                rotL(1.78F, -12.38F, 0.0F, 0.0F),
                rotL(1.8F, -12.216F, 0.0F, 0.0F),
                rotL(1.82F, -12.036F, 0.0F, 0.0F),
                rotL(1.84F, -11.841F, 0.0F, 0.0F),
                rotL(1.86F, -11.633F, 0.0F, 0.0F),
                rotL(1.88F, -11.415F, 0.0F, 0.0F),
                rotL(1.9F, -11.187F, 0.0F, 0.0F),
                rotL(1.92F, -10.951F, 0.0F, 0.0F),
                rotL(2.02F, -9.728F, 0.0F, 0.0F),
                rotL(2.04F, -9.488F, 0.0F, 0.0F),
                rotL(2.06F, -9.254F, 0.0F, 0.0F),
                rotL(2.08F, -9.029F, 0.0F, 0.0F),
                rotL(2.1F, -8.813F, 0.0F, 0.0F),
                rotL(2.12F, -8.608F, 0.0F, 0.0F),
                rotL(2.14F, -8.417F, 0.0F, 0.0F),
                rotL(2.16F, -8.241F, 0.0F, 0.0F),
                rotL(2.18F, -8.081F, 0.0F, 0.0F),
                rotL(2.2F, -7.938F, 0.0F, 0.0F),
                rotL(2.22F, -7.814F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.24F, -7.709F, 0.0F, 0.0F),
                rotL(2.26F, -7.625F, 0.0F, 0.0F),
                rotL(2.28F, -7.562F, 0.0F, 0.0F),
                rotL(2.3F, -7.521F, 0.0F, 0.0F),
                rotL(2.32F, -7.502F, 0.0F, 0.0F),
                rotL(2.34F, -7.504F, 0.0F, 0.0F),
                rotL(2.36F, -7.529F, 0.0F, 0.0F),
                rotL(2.38F, -7.576F, 0.0F, 0.0F),
                rotL(2.4F, -7.644F, 0.0F, 0.0F),
                rotL(2.42F, -7.734F, 0.0F, 0.0F),
                rotL(2.44F, -7.843F, 0.0F, 0.0F),
                rotL(2.46F, -7.972F, 0.0F, 0.0F),
                rotL(2.48F, -8.12F, 0.0F, 0.0F),
                rotL(2.5F, -8.284F, 0.0F, 0.0F),
                rotL(2.52F, -8.464F, 0.0F, 0.0F),
                rotL(2.54F, -8.659F, 0.0F, 0.0F),
                rotL(2.56F, -8.867F, 0.0F, 0.0F),
                rotL(2.58F, -9.085F, 0.0F, 0.0F),
                rotL(2.6F, -9.313F, 0.0F, 0.0F),
                rotL(2.62F, -9.549F, 0.0F, 0.0F),
                rotL(2.72F, -10.772F, 0.0F, 0.0F),
                rotL(2.74F, -11.012F, 0.0F, 0.0F),
                rotL(2.76F, -11.246F, 0.0F, 0.0F),
                rotL(2.78F, -11.471F, 0.0F, 0.0F),
                rotL(2.8F, -11.687F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(125);
            ch_9_p0(kfs);
            ch_9_p1(kfs);
            ch_9_p2(kfs);
            b.addAnimation("jaw_ur_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_10_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -11.728F, 0.0F, 0.0F),
                rotL(0.02F, -11.821F, 0.0F, 0.0F),
                rotL(0.04F, -11.895F, 0.0F, 0.0F),
                rotL(0.06F, -11.949F, 0.0F, 0.0F),
                rotL(0.08F, -11.984F, 0.0F, 0.0F),
                rotL(0.1F, -11.999F, 0.0F, 0.0F),
                rotL(0.12F, -11.994F, 0.0F, 0.0F),
                rotL(0.14F, -11.969F, 0.0F, 0.0F),
                rotL(0.16F, -11.924F, 0.0F, 0.0F),
                rotL(0.18F, -11.859F, 0.0F, 0.0F),
                rotL(0.2F, -11.776F, 0.0F, 0.0F),
                rotL(0.22F, -11.674F, 0.0F, 0.0F),
                rotL(0.24F, -11.554F, 0.0F, 0.0F),
                rotL(0.26F, -11.418F, 0.0F, 0.0F),
                rotL(0.28F, -11.267F, 0.0F, 0.0F),
                rotL(0.3F, -11.101F, 0.0F, 0.0F),
                rotL(0.32F, -10.923F, 0.0F, 0.0F),
                rotL(0.34F, -10.733F, 0.0F, 0.0F),
                rotL(0.36F, -10.533F, 0.0F, 0.0F),
                rotL(0.38F, -10.325F, 0.0F, 0.0F),
                rotL(0.42F, -9.89F, 0.0F, 0.0F),
                rotL(0.5F, -8.997F, 0.0F, 0.0F),
                rotL(0.54F, -8.568F, 0.0F, 0.0F),
                rotL(0.56F, -8.364F, 0.0F, 0.0F),
                rotL(0.58F, -8.169F, 0.0F, 0.0F),
                rotL(0.6F, -7.985F, 0.0F, 0.0F),
                rotL(0.62F, -7.812F, 0.0F, 0.0F),
                rotL(0.64F, -7.654F, 0.0F, 0.0F),
                rotL(0.66F, -7.51F, 0.0F, 0.0F),
                rotL(0.68F, -7.383F, 0.0F, 0.0F),
                rotL(0.7F, -7.272F, 0.0F, 0.0F),
                rotL(0.72F, -7.179F, 0.0F, 0.0F),
                rotL(0.74F, -7.105F, 0.0F, 0.0F),
                rotL(0.76F, -7.051F, 0.0F, 0.0F),
                rotL(0.78F, -7.016F, 0.0F, 0.0F),
                rotL(0.8F, -7.001F, 0.0F, 0.0F),
                rotL(0.82F, -7.006F, 0.0F, 0.0F),
                rotL(0.84F, -7.031F, 0.0F, 0.0F),
                rotL(0.86F, -7.076F, 0.0F, 0.0F),
                rotL(0.88F, -7.141F, 0.0F, 0.0F),
                rotL(0.9F, -7.224F, 0.0F, 0.0F),
                rotL(0.92F, -7.326F, 0.0F, 0.0F),
                rotL(0.94F, -7.446F, 0.0F, 0.0F),
                rotL(0.96F, -7.582F, 0.0F, 0.0F),
                rotL(0.98F, -7.733F, 0.0F, 0.0F),
                rotL(1.0F, -7.899F, 0.0F, 0.0F),
                rotL(1.02F, -8.077F, 0.0F, 0.0F),
                rotL(1.04F, -8.267F, 0.0F, 0.0F),
                rotL(1.06F, -8.467F, 0.0F, 0.0F),
                rotL(1.08F, -8.675F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.12F, -9.11F, 0.0F, 0.0F),
                rotL(1.2F, -10.003F, 0.0F, 0.0F),
                rotL(1.24F, -10.432F, 0.0F, 0.0F),
                rotL(1.26F, -10.636F, 0.0F, 0.0F),
                rotL(1.28F, -10.831F, 0.0F, 0.0F),
                rotL(1.3F, -11.015F, 0.0F, 0.0F),
                rotL(1.32F, -11.188F, 0.0F, 0.0F),
                rotL(1.34F, -11.346F, 0.0F, 0.0F),
                rotL(1.36F, -11.49F, 0.0F, 0.0F),
                rotL(1.38F, -11.617F, 0.0F, 0.0F),
                rotL(1.4F, -11.728F, 0.0F, 0.0F),
                rotL(1.42F, -11.821F, 0.0F, 0.0F),
                rotL(1.44F, -11.895F, 0.0F, 0.0F),
                rotL(1.46F, -11.949F, 0.0F, 0.0F),
                rotL(1.48F, -11.984F, 0.0F, 0.0F),
                rotL(1.5F, -11.999F, 0.0F, 0.0F),
                rotL(1.52F, -11.994F, 0.0F, 0.0F),
                rotL(1.54F, -11.969F, 0.0F, 0.0F),
                rotL(1.56F, -11.924F, 0.0F, 0.0F),
                rotL(1.58F, -11.859F, 0.0F, 0.0F),
                rotL(1.6F, -11.776F, 0.0F, 0.0F),
                rotL(1.62F, -11.674F, 0.0F, 0.0F),
                rotL(1.64F, -11.554F, 0.0F, 0.0F),
                rotL(1.66F, -11.418F, 0.0F, 0.0F),
                rotL(1.68F, -11.267F, 0.0F, 0.0F),
                rotL(1.7F, -11.101F, 0.0F, 0.0F),
                rotL(1.72F, -10.923F, 0.0F, 0.0F),
                rotL(1.74F, -10.733F, 0.0F, 0.0F),
                rotL(1.76F, -10.533F, 0.0F, 0.0F),
                rotL(1.78F, -10.325F, 0.0F, 0.0F),
                rotL(1.82F, -9.89F, 0.0F, 0.0F),
                rotL(1.9F, -8.997F, 0.0F, 0.0F),
                rotL(1.94F, -8.568F, 0.0F, 0.0F),
                rotL(1.96F, -8.364F, 0.0F, 0.0F),
                rotL(1.98F, -8.169F, 0.0F, 0.0F),
                rotL(2.0F, -7.985F, 0.0F, 0.0F),
                rotL(2.02F, -7.812F, 0.0F, 0.0F),
                rotL(2.04F, -7.654F, 0.0F, 0.0F),
                rotL(2.06F, -7.51F, 0.0F, 0.0F),
                rotL(2.08F, -7.383F, 0.0F, 0.0F),
                rotL(2.1F, -7.272F, 0.0F, 0.0F),
                rotL(2.12F, -7.179F, 0.0F, 0.0F),
                rotL(2.14F, -7.105F, 0.0F, 0.0F),
                rotL(2.16F, -7.051F, 0.0F, 0.0F),
                rotL(2.18F, -7.016F, 0.0F, 0.0F),
                rotL(2.2F, -7.001F, 0.0F, 0.0F),
                rotL(2.22F, -7.006F, 0.0F, 0.0F),
                rotL(2.24F, -7.031F, 0.0F, 0.0F),
                rotL(2.26F, -7.076F, 0.0F, 0.0F),
                rotL(2.28F, -7.141F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.3F, -7.224F, 0.0F, 0.0F),
                rotL(2.32F, -7.326F, 0.0F, 0.0F),
                rotL(2.34F, -7.446F, 0.0F, 0.0F),
                rotL(2.36F, -7.582F, 0.0F, 0.0F),
                rotL(2.38F, -7.733F, 0.0F, 0.0F),
                rotL(2.4F, -7.899F, 0.0F, 0.0F),
                rotL(2.42F, -8.077F, 0.0F, 0.0F),
                rotL(2.44F, -8.267F, 0.0F, 0.0F),
                rotL(2.46F, -8.467F, 0.0F, 0.0F),
                rotL(2.48F, -8.675F, 0.0F, 0.0F),
                rotL(2.52F, -9.11F, 0.0F, 0.0F),
                rotL(2.6F, -10.003F, 0.0F, 0.0F),
                rotL(2.64F, -10.432F, 0.0F, 0.0F),
                rotL(2.66F, -10.636F, 0.0F, 0.0F),
                rotL(2.68F, -10.831F, 0.0F, 0.0F),
                rotL(2.7F, -11.015F, 0.0F, 0.0F),
                rotL(2.72F, -11.188F, 0.0F, 0.0F),
                rotL(2.74F, -11.346F, 0.0F, 0.0F),
                rotL(2.76F, -11.49F, 0.0F, 0.0F),
                rotL(2.78F, -11.617F, 0.0F, 0.0F),
                rotL(2.8F, -11.728F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(121);
            ch_10_p0(kfs);
            ch_10_p1(kfs);
            ch_10_p2(kfs);
            b.addAnimation("jaw_dl_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_11_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -11.992F, 0.0F, 0.0F),
                rotL(0.02F, -11.964F, 0.0F, 0.0F),
                rotL(0.04F, -11.917F, 0.0F, 0.0F),
                rotL(0.06F, -11.85F, 0.0F, 0.0F),
                rotL(0.08F, -11.764F, 0.0F, 0.0F),
                rotL(0.1F, -11.659F, 0.0F, 0.0F),
                rotL(0.12F, -11.538F, 0.0F, 0.0F),
                rotL(0.14F, -11.4F, 0.0F, 0.0F),
                rotL(0.16F, -11.247F, 0.0F, 0.0F),
                rotL(0.18F, -11.079F, 0.0F, 0.0F),
                rotL(0.2F, -10.899F, 0.0F, 0.0F),
                rotL(0.22F, -10.708F, 0.0F, 0.0F),
                rotL(0.24F, -10.507F, 0.0F, 0.0F),
                rotL(0.26F, -10.298F, 0.0F, 0.0F),
                rotL(0.3F, -9.862F, 0.0F, 0.0F),
                rotL(0.38F, -8.97F, 0.0F, 0.0F),
                rotL(0.4F, -8.753F, 0.0F, 0.0F),
                rotL(0.42F, -8.542F, 0.0F, 0.0F),
                rotL(0.44F, -8.339F, 0.0F, 0.0F),
                rotL(0.46F, -8.145F, 0.0F, 0.0F),
                rotL(0.48F, -7.962F, 0.0F, 0.0F),
                rotL(0.5F, -7.792F, 0.0F, 0.0F),
                rotL(0.52F, -7.635F, 0.0F, 0.0F),
                rotL(0.54F, -7.493F, 0.0F, 0.0F),
                rotL(0.56F, -7.367F, 0.0F, 0.0F),
                rotL(0.58F, -7.259F, 0.0F, 0.0F),
                rotL(0.6F, -7.169F, 0.0F, 0.0F),
                rotL(0.62F, -7.097F, 0.0F, 0.0F),
                rotL(0.64F, -7.045F, 0.0F, 0.0F),
                rotL(0.66F, -7.013F, 0.0F, 0.0F),
                rotL(0.68F, -7.0F, 0.0F, 0.0F),
                rotL(0.7F, -7.008F, 0.0F, 0.0F),
                rotL(0.72F, -7.036F, 0.0F, 0.0F),
                rotL(0.74F, -7.083F, 0.0F, 0.0F),
                rotL(0.76F, -7.15F, 0.0F, 0.0F),
                rotL(0.78F, -7.236F, 0.0F, 0.0F),
                rotL(0.8F, -7.34F, 0.0F, 0.0F),
                rotL(0.82F, -7.462F, 0.0F, 0.0F),
                rotL(0.84F, -7.6F, 0.0F, 0.0F),
                rotL(0.86F, -7.753F, 0.0F, 0.0F),
                rotL(0.88F, -7.921F, 0.0F, 0.0F),
                rotL(0.9F, -8.101F, 0.0F, 0.0F),
                rotL(0.92F, -8.292F, 0.0F, 0.0F),
                rotL(0.94F, -8.493F, 0.0F, 0.0F),
                rotL(0.96F, -8.702F, 0.0F, 0.0F),
                rotL(1.0F, -9.138F, 0.0F, 0.0F),
                rotL(1.08F, -10.03F, 0.0F, 0.0F),
                rotL(1.1F, -10.247F, 0.0F, 0.0F),
                rotL(1.12F, -10.458F, 0.0F, 0.0F),
                rotL(1.14F, -10.661F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.16F, -10.855F, 0.0F, 0.0F),
                rotL(1.18F, -11.038F, 0.0F, 0.0F),
                rotL(1.2F, -11.209F, 0.0F, 0.0F),
                rotL(1.22F, -11.365F, 0.0F, 0.0F),
                rotL(1.24F, -11.507F, 0.0F, 0.0F),
                rotL(1.26F, -11.633F, 0.0F, 0.0F),
                rotL(1.28F, -11.741F, 0.0F, 0.0F),
                rotL(1.3F, -11.831F, 0.0F, 0.0F),
                rotL(1.32F, -11.903F, 0.0F, 0.0F),
                rotL(1.34F, -11.955F, 0.0F, 0.0F),
                rotL(1.36F, -11.987F, 0.0F, 0.0F),
                rotL(1.38F, -12.0F, 0.0F, 0.0F),
                rotL(1.4F, -11.992F, 0.0F, 0.0F),
                rotL(1.42F, -11.964F, 0.0F, 0.0F),
                rotL(1.44F, -11.917F, 0.0F, 0.0F),
                rotL(1.46F, -11.85F, 0.0F, 0.0F),
                rotL(1.48F, -11.764F, 0.0F, 0.0F),
                rotL(1.5F, -11.659F, 0.0F, 0.0F),
                rotL(1.52F, -11.538F, 0.0F, 0.0F),
                rotL(1.54F, -11.4F, 0.0F, 0.0F),
                rotL(1.56F, -11.247F, 0.0F, 0.0F),
                rotL(1.58F, -11.079F, 0.0F, 0.0F),
                rotL(1.6F, -10.899F, 0.0F, 0.0F),
                rotL(1.62F, -10.708F, 0.0F, 0.0F),
                rotL(1.64F, -10.507F, 0.0F, 0.0F),
                rotL(1.66F, -10.298F, 0.0F, 0.0F),
                rotL(1.7F, -9.862F, 0.0F, 0.0F),
                rotL(1.78F, -8.97F, 0.0F, 0.0F),
                rotL(1.8F, -8.753F, 0.0F, 0.0F),
                rotL(1.82F, -8.542F, 0.0F, 0.0F),
                rotL(1.84F, -8.339F, 0.0F, 0.0F),
                rotL(1.86F, -8.145F, 0.0F, 0.0F),
                rotL(1.88F, -7.962F, 0.0F, 0.0F),
                rotL(1.9F, -7.792F, 0.0F, 0.0F),
                rotL(1.92F, -7.635F, 0.0F, 0.0F),
                rotL(1.94F, -7.493F, 0.0F, 0.0F),
                rotL(1.96F, -7.367F, 0.0F, 0.0F),
                rotL(1.98F, -7.259F, 0.0F, 0.0F),
                rotL(2.0F, -7.169F, 0.0F, 0.0F),
                rotL(2.02F, -7.097F, 0.0F, 0.0F),
                rotL(2.04F, -7.045F, 0.0F, 0.0F),
                rotL(2.06F, -7.013F, 0.0F, 0.0F),
                rotL(2.08F, -7.0F, 0.0F, 0.0F),
                rotL(2.1F, -7.008F, 0.0F, 0.0F),
                rotL(2.12F, -7.036F, 0.0F, 0.0F),
                rotL(2.14F, -7.083F, 0.0F, 0.0F),
                rotL(2.16F, -7.15F, 0.0F, 0.0F),
                rotL(2.18F, -7.236F, 0.0F, 0.0F),
                rotL(2.2F, -7.34F, 0.0F, 0.0F),
                rotL(2.22F, -7.462F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.24F, -7.6F, 0.0F, 0.0F),
                rotL(2.26F, -7.753F, 0.0F, 0.0F),
                rotL(2.28F, -7.921F, 0.0F, 0.0F),
                rotL(2.3F, -8.101F, 0.0F, 0.0F),
                rotL(2.32F, -8.292F, 0.0F, 0.0F),
                rotL(2.34F, -8.493F, 0.0F, 0.0F),
                rotL(2.36F, -8.702F, 0.0F, 0.0F),
                rotL(2.4F, -9.138F, 0.0F, 0.0F),
                rotL(2.48F, -10.03F, 0.0F, 0.0F),
                rotL(2.5F, -10.247F, 0.0F, 0.0F),
                rotL(2.52F, -10.458F, 0.0F, 0.0F),
                rotL(2.54F, -10.661F, 0.0F, 0.0F),
                rotL(2.56F, -10.855F, 0.0F, 0.0F),
                rotL(2.58F, -11.038F, 0.0F, 0.0F),
                rotL(2.6F, -11.209F, 0.0F, 0.0F),
                rotL(2.62F, -11.365F, 0.0F, 0.0F),
                rotL(2.64F, -11.507F, 0.0F, 0.0F),
                rotL(2.66F, -11.633F, 0.0F, 0.0F),
                rotL(2.68F, -11.741F, 0.0F, 0.0F),
                rotL(2.7F, -11.831F, 0.0F, 0.0F),
                rotL(2.72F, -11.903F, 0.0F, 0.0F),
                rotL(2.74F, -11.955F, 0.0F, 0.0F),
                rotL(2.76F, -11.987F, 0.0F, 0.0F),
                rotL(2.78F, -12.0F, 0.0F, 0.0F),
                rotL(2.8F, -11.992F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(125);
            ch_11_p0(kfs);
            ch_11_p1(kfs);
            ch_11_p2(kfs);
            b.addAnimation("jaw_dr_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_12_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -4.0F, 1.33F, 0.0F),
                rotL(0.06F, -4.0F, 0.741F, 0.0F),
                rotL(0.22F, -4.0F, -0.866F, 0.0F),
                rotL(0.28F, -4.0F, -1.451F, 0.0F),
                rotL(0.32F, -4.0F, -1.827F, 0.0F),
                rotL(0.36F, -4.0F, -2.188F, 0.0F),
                rotL(0.4F, -4.0F, -2.532F, 0.0F),
                rotL(0.42F, -4.0F, -2.696F, 0.0F),
                rotL(0.44F, -4.0F, -2.855F, 0.0F),
                rotL(0.46F, -4.0F, -3.008F, 0.0F),
                rotL(0.48F, -4.0F, -3.155F, 0.0F),
                rotL(0.5F, -4.0F, -3.296F, 0.0F),
                rotL(0.52F, -4.0F, -3.43F, 0.0F),
                rotL(0.54F, -4.0F, -3.558F, 0.0F),
                rotL(0.56F, -4.0F, -3.678F, 0.0F),
                rotL(0.58F, -4.0F, -3.79F, 0.0F),
                rotL(0.6F, -4.0F, -3.895F, 0.0F),
                rotL(0.62F, -4.0F, -3.993F, 0.0F),
                rotL(0.64F, -4.0F, -4.082F, 0.0F),
                rotL(0.66F, -4.0F, -4.162F, 0.0F),
                rotL(0.68F, -4.0F, -4.235F, 0.0F),
                rotL(0.7F, -4.0F, -4.299F, 0.0F),
                rotL(0.72F, -4.0F, -4.354F, 0.0F),
                rotL(0.74F, -4.0F, -4.401F, 0.0F),
                rotL(0.76F, -4.0F, -4.439F, 0.0F),
                rotL(0.78F, -4.0F, -4.467F, 0.0F),
                rotL(0.8F, -4.0F, -4.487F, 0.0F),
                rotL(0.82F, -4.0F, -4.498F, 0.0F),
                rotL(0.84F, -4.0F, -4.5F, 0.0F),
                rotL(0.86F, -4.0F, -4.492F, 0.0F),
                rotL(0.88F, -4.0F, -4.476F, 0.0F),
                rotL(0.9F, -4.0F, -4.45F, 0.0F),
                rotL(0.92F, -4.0F, -4.416F, 0.0F),
                rotL(0.94F, -4.0F, -4.373F, 0.0F),
                rotL(0.96F, -4.0F, -4.32F, 0.0F),
                rotL(0.98F, -4.0F, -4.26F, 0.0F),
                rotL(1.0F, -4.0F, -4.19F, 0.0F),
                rotL(1.02F, -4.0F, -4.112F, 0.0F),
                rotL(1.04F, -4.0F, -4.026F, 0.0F),
                rotL(1.06F, -4.0F, -3.932F, 0.0F),
                rotL(1.08F, -4.0F, -3.83F, 0.0F),
                rotL(1.1F, -4.0F, -3.72F, 0.0F),
                rotL(1.12F, -4.0F, -3.603F, 0.0F),
                rotL(1.14F, -4.0F, -3.478F, 0.0F),
                rotL(1.16F, -4.0F, -3.347F, 0.0F),
                rotL(1.18F, -4.0F, -3.208F, 0.0F),
                rotL(1.2F, -4.0F, -3.063F, 0.0F),
                rotL(1.24F, -4.0F, -2.756F, 0.0F),
                rotL(1.28F, -4.0F, -2.426F, 0.0F),
                rotL(1.32F, -4.0F, -2.076F, 0.0F)
            ));
        }
        private static void ch_12_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.36F, -4.0F, -1.71F, 0.0F),
                rotL(1.4F, -4.0F, -1.33F, 0.0F),
                rotL(1.46F, -4.0F, -0.741F, 0.0F),
                rotL(1.62F, -4.0F, 0.866F, 0.0F),
                rotL(1.68F, -4.0F, 1.451F, 0.0F),
                rotL(1.72F, -4.0F, 1.827F, 0.0F),
                rotL(1.76F, -4.0F, 2.188F, 0.0F),
                rotL(1.8F, -4.0F, 2.532F, 0.0F),
                rotL(1.84F, -4.0F, 2.855F, 0.0F),
                rotL(1.86F, -4.0F, 3.008F, 0.0F),
                rotL(1.88F, -4.0F, 3.155F, 0.0F),
                rotL(1.9F, -4.0F, 3.296F, 0.0F),
                rotL(1.92F, -4.0F, 3.43F, 0.0F),
                rotL(1.94F, -4.0F, 3.558F, 0.0F),
                rotL(1.96F, -4.0F, 3.678F, 0.0F),
                rotL(1.98F, -4.0F, 3.79F, 0.0F),
                rotL(2.0F, -4.0F, 3.895F, 0.0F),
                rotL(2.02F, -4.0F, 3.993F, 0.0F),
                rotL(2.04F, -4.0F, 4.082F, 0.0F),
                rotL(2.06F, -4.0F, 4.162F, 0.0F),
                rotL(2.08F, -4.0F, 4.235F, 0.0F),
                rotL(2.1F, -4.0F, 4.299F, 0.0F),
                rotL(2.12F, -4.0F, 4.354F, 0.0F),
                rotL(2.14F, -4.0F, 4.401F, 0.0F),
                rotL(2.16F, -4.0F, 4.439F, 0.0F),
                rotL(2.18F, -4.0F, 4.467F, 0.0F),
                rotL(2.2F, -4.0F, 4.487F, 0.0F),
                rotL(2.22F, -4.0F, 4.498F, 0.0F),
                rotL(2.24F, -4.0F, 4.5F, 0.0F),
                rotL(2.26F, -4.0F, 4.492F, 0.0F),
                rotL(2.28F, -4.0F, 4.476F, 0.0F),
                rotL(2.3F, -4.0F, 4.45F, 0.0F),
                rotL(2.32F, -4.0F, 4.416F, 0.0F),
                rotL(2.34F, -4.0F, 4.373F, 0.0F),
                rotL(2.36F, -4.0F, 4.32F, 0.0F),
                rotL(2.38F, -4.0F, 4.26F, 0.0F),
                rotL(2.4F, -4.0F, 4.19F, 0.0F),
                rotL(2.42F, -4.0F, 4.112F, 0.0F),
                rotL(2.44F, -4.0F, 4.026F, 0.0F),
                rotL(2.46F, -4.0F, 3.932F, 0.0F),
                rotL(2.48F, -4.0F, 3.83F, 0.0F),
                rotL(2.5F, -4.0F, 3.72F, 0.0F),
                rotL(2.52F, -4.0F, 3.603F, 0.0F),
                rotL(2.54F, -4.0F, 3.478F, 0.0F),
                rotL(2.56F, -4.0F, 3.347F, 0.0F),
                rotL(2.58F, -4.0F, 3.208F, 0.0F),
                rotL(2.6F, -4.0F, 3.063F, 0.0F),
                rotL(2.64F, -4.0F, 2.756F, 0.0F),
                rotL(2.68F, -4.0F, 2.426F, 0.0F),
                rotL(2.72F, -4.0F, 2.076F, 0.0F)
            ));
        }
        private static void ch_12_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.76F, -4.0F, 1.71F, 0.0F),
                rotL(2.8F, -4.0F, 1.33F, 0.0F)
            ));
        }
        private static void ch_12(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(102);
            ch_12_p0(kfs);
            ch_12_p1(kfs);
            ch_12_p2(kfs);
            b.addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_13_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -5.0F, 5.38F, 0.0F),
                rotL(0.02F, -5.0F, 5.14F, 0.0F),
                rotL(0.04F, -5.0F, 4.89F, 0.0F),
                rotL(0.06F, -5.0F, 4.63F, 0.0F),
                rotL(0.08F, -5.0F, 4.361F, 0.0F),
                rotL(0.1F, -5.0F, 4.082F, 0.0F),
                rotL(0.12F, -5.0F, 3.796F, 0.0F),
                rotL(0.14F, -5.0F, 3.502F, 0.0F),
                rotL(0.16F, -5.0F, 3.201F, 0.0F),
                rotL(0.2F, -5.0F, 2.58F, 0.0F),
                rotL(0.22F, -5.0F, 2.262F, 0.0F),
                rotL(0.26F, -5.0F, 1.611F, 0.0F),
                rotL(0.3F, -5.0F, 0.949F, 0.0F),
                rotL(0.42F, -5.0F, -1.065F, 0.0F),
                rotL(0.46F, -5.0F, -1.726F, 0.0F),
                rotL(0.48F, -5.0F, -2.052F, 0.0F),
                rotL(0.52F, -5.0F, -2.69F, 0.0F),
                rotL(0.54F, -5.0F, -3.002F, 0.0F),
                rotL(0.56F, -5.0F, -3.307F, 0.0F),
                rotL(0.58F, -5.0F, -3.606F, 0.0F),
                rotL(0.6F, -5.0F, -3.897F, 0.0F),
                rotL(0.62F, -5.0F, -4.181F, 0.0F),
                rotL(0.64F, -5.0F, -4.456F, 0.0F),
                rotL(0.66F, -5.0F, -4.722F, 0.0F),
                rotL(0.68F, -5.0F, -4.979F, 0.0F),
                rotL(0.7F, -5.0F, -5.225F, 0.0F),
                rotL(0.72F, -5.0F, -5.461F, 0.0F),
                rotL(0.74F, -5.0F, -5.686F, 0.0F),
                rotL(0.76F, -5.0F, -5.9F, 0.0F),
                rotL(0.78F, -5.0F, -6.102F, 0.0F),
                rotL(0.8F, -5.0F, -6.292F, 0.0F),
                rotL(0.82F, -5.0F, -6.468F, 0.0F),
                rotL(0.84F, -5.0F, -6.632F, 0.0F),
                rotL(0.86F, -5.0F, -6.783F, 0.0F),
                rotL(0.88F, -5.0F, -6.919F, 0.0F),
                rotL(0.9F, -5.0F, -7.042F, 0.0F),
                rotL(0.92F, -5.0F, -7.151F, 0.0F),
                rotL(0.94F, -5.0F, -7.245F, 0.0F),
                rotL(0.96F, -5.0F, -7.325F, 0.0F),
                rotL(0.98F, -5.0F, -7.39F, 0.0F),
                rotL(1.0F, -5.0F, -7.44F, 0.0F),
                rotL(1.02F, -5.0F, -7.475F, 0.0F),
                rotL(1.04F, -5.0F, -7.495F, 0.0F),
                rotL(1.06F, -5.0F, -7.5F, 0.0F),
                rotL(1.08F, -5.0F, -7.49F, 0.0F),
                rotL(1.1F, -5.0F, -7.464F, 0.0F),
                rotL(1.12F, -5.0F, -7.424F, 0.0F),
                rotL(1.14F, -5.0F, -7.369F, 0.0F),
                rotL(1.16F, -5.0F, -7.299F, 0.0F),
                rotL(1.18F, -5.0F, -7.214F, 0.0F)
            ));
        }
        private static void ch_13_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.2F, -5.0F, -7.114F, 0.0F),
                rotL(1.22F, -5.0F, -7.001F, 0.0F),
                rotL(1.24F, -5.0F, -6.873F, 0.0F),
                rotL(1.26F, -5.0F, -6.732F, 0.0F),
                rotL(1.28F, -5.0F, -6.576F, 0.0F),
                rotL(1.3F, -5.0F, -6.408F, 0.0F),
                rotL(1.32F, -5.0F, -6.227F, 0.0F),
                rotL(1.34F, -5.0F, -6.033F, 0.0F),
                rotL(1.36F, -5.0F, -5.827F, 0.0F),
                rotL(1.38F, -5.0F, -5.609F, 0.0F),
                rotL(1.4F, -5.0F, -5.38F, 0.0F),
                rotL(1.42F, -5.0F, -5.14F, 0.0F),
                rotL(1.44F, -5.0F, -4.89F, 0.0F),
                rotL(1.46F, -5.0F, -4.63F, 0.0F),
                rotL(1.48F, -5.0F, -4.361F, 0.0F),
                rotL(1.5F, -5.0F, -4.082F, 0.0F),
                rotL(1.52F, -5.0F, -3.796F, 0.0F),
                rotL(1.54F, -5.0F, -3.502F, 0.0F),
                rotL(1.56F, -5.0F, -3.201F, 0.0F),
                rotL(1.6F, -5.0F, -2.58F, 0.0F),
                rotL(1.62F, -5.0F, -2.262F, 0.0F),
                rotL(1.66F, -5.0F, -1.611F, 0.0F),
                rotL(1.7F, -5.0F, -0.949F, 0.0F),
                rotL(1.82F, -5.0F, 1.065F, 0.0F),
                rotL(1.86F, -5.0F, 1.726F, 0.0F),
                rotL(1.88F, -5.0F, 2.052F, 0.0F),
                rotL(1.92F, -5.0F, 2.69F, 0.0F),
                rotL(1.94F, -5.0F, 3.002F, 0.0F),
                rotL(1.96F, -5.0F, 3.307F, 0.0F),
                rotL(1.98F, -5.0F, 3.606F, 0.0F),
                rotL(2.0F, -5.0F, 3.897F, 0.0F),
                rotL(2.02F, -5.0F, 4.181F, 0.0F),
                rotL(2.04F, -5.0F, 4.456F, 0.0F),
                rotL(2.06F, -5.0F, 4.722F, 0.0F),
                rotL(2.08F, -5.0F, 4.979F, 0.0F),
                rotL(2.1F, -5.0F, 5.225F, 0.0F),
                rotL(2.12F, -5.0F, 5.461F, 0.0F),
                rotL(2.14F, -5.0F, 5.686F, 0.0F),
                rotL(2.16F, -5.0F, 5.9F, 0.0F),
                rotL(2.18F, -5.0F, 6.102F, 0.0F),
                rotL(2.2F, -5.0F, 6.292F, 0.0F),
                rotL(2.22F, -5.0F, 6.468F, 0.0F),
                rotL(2.24F, -5.0F, 6.632F, 0.0F),
                rotL(2.26F, -5.0F, 6.783F, 0.0F),
                rotL(2.28F, -5.0F, 6.919F, 0.0F),
                rotL(2.3F, -5.0F, 7.042F, 0.0F),
                rotL(2.32F, -5.0F, 7.151F, 0.0F),
                rotL(2.34F, -5.0F, 7.245F, 0.0F),
                rotL(2.36F, -5.0F, 7.325F, 0.0F),
                rotL(2.38F, -5.0F, 7.39F, 0.0F)
            ));
        }
        private static void ch_13_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.4F, -5.0F, 7.44F, 0.0F),
                rotL(2.42F, -5.0F, 7.475F, 0.0F),
                rotL(2.44F, -5.0F, 7.495F, 0.0F),
                rotL(2.46F, -5.0F, 7.5F, 0.0F),
                rotL(2.48F, -5.0F, 7.49F, 0.0F),
                rotL(2.5F, -5.0F, 7.464F, 0.0F),
                rotL(2.52F, -5.0F, 7.424F, 0.0F),
                rotL(2.54F, -5.0F, 7.369F, 0.0F),
                rotL(2.56F, -5.0F, 7.299F, 0.0F),
                rotL(2.58F, -5.0F, 7.214F, 0.0F),
                rotL(2.6F, -5.0F, 7.114F, 0.0F),
                rotL(2.62F, -5.0F, 7.001F, 0.0F),
                rotL(2.64F, -5.0F, 6.873F, 0.0F),
                rotL(2.66F, -5.0F, 6.732F, 0.0F),
                rotL(2.68F, -5.0F, 6.576F, 0.0F),
                rotL(2.7F, -5.0F, 6.408F, 0.0F),
                rotL(2.72F, -5.0F, 6.227F, 0.0F),
                rotL(2.74F, -5.0F, 6.033F, 0.0F),
                rotL(2.76F, -5.0F, 5.827F, 0.0F),
                rotL(2.78F, -5.0F, 5.609F, 0.0F),
                rotL(2.8F, -5.0F, 5.38F, 0.0F)
            ));
        }
        private static void ch_13(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(121);
            ch_13_p0(kfs);
            ch_13_p1(kfs);
            ch_13_p2(kfs);
            b.addAnimation("tail_2_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_14_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -6.0F, 10.117F, 0.0F),
                rotL(0.02F, -6.0F, 9.981F, 0.0F),
                rotL(0.04F, -6.0F, 9.825F, 0.0F),
                rotL(0.06F, -6.0F, 9.649F, 0.0F),
                rotL(0.08F, -6.0F, 9.453F, 0.0F),
                rotL(0.1F, -6.0F, 9.239F, 0.0F),
                rotL(0.12F, -6.0F, 9.005F, 0.0F),
                rotL(0.14F, -6.0F, 8.754F, 0.0F),
                rotL(0.16F, -6.0F, 8.485F, 0.0F),
                rotL(0.18F, -6.0F, 8.199F, 0.0F),
                rotL(0.2F, -6.0F, 7.897F, 0.0F),
                rotL(0.22F, -6.0F, 7.578F, 0.0F),
                rotL(0.24F, -6.0F, 7.245F, 0.0F),
                rotL(0.26F, -6.0F, 6.896F, 0.0F),
                rotL(0.28F, -6.0F, 6.534F, 0.0F),
                rotL(0.3F, -6.0F, 6.159F, 0.0F),
                rotL(0.32F, -6.0F, 5.771F, 0.0F),
                rotL(0.34F, -6.0F, 5.372F, 0.0F),
                rotL(0.36F, -6.0F, 4.962F, 0.0F),
                rotL(0.38F, -6.0F, 4.541F, 0.0F),
                rotL(0.4F, -6.0F, 4.112F, 0.0F),
                rotL(0.42F, -6.0F, 3.675F, 0.0F),
                rotL(0.44F, -6.0F, 3.229F, 0.0F),
                rotL(0.46F, -6.0F, 2.778F, 0.0F),
                rotL(0.5F, -6.0F, 1.859F, 0.0F),
                rotL(0.64F, -6.0F, -1.425F, 0.0F),
                rotL(0.68F, -6.0F, -2.352F, 0.0F),
                rotL(0.7F, -6.0F, -2.809F, 0.0F),
                rotL(0.72F, -6.0F, -3.26F, 0.0F),
                rotL(0.74F, -6.0F, -3.704F, 0.0F),
                rotL(0.76F, -6.0F, -4.141F, 0.0F),
                rotL(0.78F, -6.0F, -4.57F, 0.0F),
                rotL(0.8F, -6.0F, -4.99F, 0.0F),
                rotL(0.82F, -6.0F, -5.399F, 0.0F),
                rotL(0.84F, -6.0F, -5.798F, 0.0F),
                rotL(0.86F, -6.0F, -6.185F, 0.0F),
                rotL(0.88F, -6.0F, -6.559F, 0.0F),
                rotL(0.9F, -6.0F, -6.92F, 0.0F),
                rotL(0.92F, -6.0F, -7.268F, 0.0F),
                rotL(0.94F, -6.0F, -7.6F, 0.0F),
                rotL(0.96F, -6.0F, -7.918F, 0.0F),
                rotL(0.98F, -6.0F, -8.219F, 0.0F),
                rotL(1.0F, -6.0F, -8.504F, 0.0F),
                rotL(1.02F, -6.0F, -8.772F, 0.0F),
                rotL(1.04F, -6.0F, -9.022F, 0.0F),
                rotL(1.06F, -6.0F, -9.254F, 0.0F),
                rotL(1.08F, -6.0F, -9.467F, 0.0F),
                rotL(1.1F, -6.0F, -9.661F, 0.0F),
                rotL(1.12F, -6.0F, -9.836F, 0.0F),
                rotL(1.14F, -6.0F, -9.991F, 0.0F)
            ));
        }
        private static void ch_14_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.16F, -6.0F, -10.126F, 0.0F),
                rotL(1.18F, -6.0F, -10.24F, 0.0F),
                rotL(1.2F, -6.0F, -10.334F, 0.0F),
                rotL(1.22F, -6.0F, -10.407F, 0.0F),
                rotL(1.24F, -6.0F, -10.459F, 0.0F),
                rotL(1.26F, -6.0F, -10.49F, 0.0F),
                rotL(1.28F, -6.0F, -10.5F, 0.0F),
                rotL(1.3F, -6.0F, -10.489F, 0.0F),
                rotL(1.32F, -6.0F, -10.456F, 0.0F),
                rotL(1.34F, -6.0F, -10.403F, 0.0F),
                rotL(1.36F, -6.0F, -10.328F, 0.0F),
                rotL(1.38F, -6.0F, -10.233F, 0.0F),
                rotL(1.4F, -6.0F, -10.117F, 0.0F),
                rotL(1.42F, -6.0F, -9.981F, 0.0F),
                rotL(1.44F, -6.0F, -9.825F, 0.0F),
                rotL(1.46F, -6.0F, -9.649F, 0.0F),
                rotL(1.48F, -6.0F, -9.453F, 0.0F),
                rotL(1.5F, -6.0F, -9.239F, 0.0F),
                rotL(1.52F, -6.0F, -9.005F, 0.0F),
                rotL(1.54F, -6.0F, -8.754F, 0.0F),
                rotL(1.56F, -6.0F, -8.485F, 0.0F),
                rotL(1.58F, -6.0F, -8.199F, 0.0F),
                rotL(1.6F, -6.0F, -7.897F, 0.0F),
                rotL(1.62F, -6.0F, -7.578F, 0.0F),
                rotL(1.64F, -6.0F, -7.245F, 0.0F),
                rotL(1.66F, -6.0F, -6.896F, 0.0F),
                rotL(1.68F, -6.0F, -6.534F, 0.0F),
                rotL(1.7F, -6.0F, -6.159F, 0.0F),
                rotL(1.72F, -6.0F, -5.771F, 0.0F),
                rotL(1.74F, -6.0F, -5.372F, 0.0F),
                rotL(1.76F, -6.0F, -4.962F, 0.0F),
                rotL(1.78F, -6.0F, -4.541F, 0.0F),
                rotL(1.8F, -6.0F, -4.112F, 0.0F),
                rotL(1.82F, -6.0F, -3.675F, 0.0F),
                rotL(1.84F, -6.0F, -3.229F, 0.0F),
                rotL(1.86F, -6.0F, -2.778F, 0.0F),
                rotL(1.9F, -6.0F, -1.859F, 0.0F),
                rotL(2.04F, -6.0F, 1.425F, 0.0F),
                rotL(2.08F, -6.0F, 2.352F, 0.0F),
                rotL(2.1F, -6.0F, 2.809F, 0.0F),
                rotL(2.12F, -6.0F, 3.26F, 0.0F),
                rotL(2.14F, -6.0F, 3.704F, 0.0F),
                rotL(2.16F, -6.0F, 4.141F, 0.0F),
                rotL(2.18F, -6.0F, 4.57F, 0.0F),
                rotL(2.2F, -6.0F, 4.99F, 0.0F),
                rotL(2.22F, -6.0F, 5.399F, 0.0F),
                rotL(2.24F, -6.0F, 5.798F, 0.0F),
                rotL(2.26F, -6.0F, 6.185F, 0.0F),
                rotL(2.28F, -6.0F, 6.559F, 0.0F),
                rotL(2.3F, -6.0F, 6.92F, 0.0F)
            ));
        }
        private static void ch_14_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.32F, -6.0F, 7.268F, 0.0F),
                rotL(2.34F, -6.0F, 7.6F, 0.0F),
                rotL(2.36F, -6.0F, 7.918F, 0.0F),
                rotL(2.38F, -6.0F, 8.219F, 0.0F),
                rotL(2.4F, -6.0F, 8.504F, 0.0F),
                rotL(2.42F, -6.0F, 8.772F, 0.0F),
                rotL(2.44F, -6.0F, 9.022F, 0.0F),
                rotL(2.46F, -6.0F, 9.254F, 0.0F),
                rotL(2.48F, -6.0F, 9.467F, 0.0F),
                rotL(2.5F, -6.0F, 9.661F, 0.0F),
                rotL(2.52F, -6.0F, 9.836F, 0.0F),
                rotL(2.54F, -6.0F, 9.991F, 0.0F),
                rotL(2.56F, -6.0F, 10.126F, 0.0F),
                rotL(2.58F, -6.0F, 10.24F, 0.0F),
                rotL(2.6F, -6.0F, 10.334F, 0.0F),
                rotL(2.62F, -6.0F, 10.407F, 0.0F),
                rotL(2.64F, -6.0F, 10.459F, 0.0F),
                rotL(2.66F, -6.0F, 10.49F, 0.0F),
                rotL(2.68F, -6.0F, 10.5F, 0.0F),
                rotL(2.7F, -6.0F, 10.489F, 0.0F),
                rotL(2.72F, -6.0F, 10.456F, 0.0F),
                rotL(2.74F, -6.0F, 10.403F, 0.0F),
                rotL(2.76F, -6.0F, 10.328F, 0.0F),
                rotL(2.78F, -6.0F, 10.233F, 0.0F),
                rotL(2.8F, -6.0F, 10.117F, 0.0F)
            ));
        }
        private static void ch_14(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(125);
            ch_14_p0(kfs);
            ch_14_p1(kfs);
            ch_14_p2(kfs);
            b.addAnimation("tail_3_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_15_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -7.0F, 13.147F, 0.0F),
                rotL(0.02F, -7.0F, 13.271F, 0.0F),
                rotL(0.04F, -7.0F, 13.369F, 0.0F),
                rotL(0.06F, -7.0F, 13.44F, 0.0F),
                rotL(0.08F, -7.0F, 13.483F, 0.0F),
                rotL(0.1F, -7.0F, 13.5F, 0.0F),
                rotL(0.12F, -7.0F, 13.489F, 0.0F),
                rotL(0.14F, -7.0F, 13.451F, 0.0F),
                rotL(0.16F, -7.0F, 13.386F, 0.0F),
                rotL(0.18F, -7.0F, 13.294F, 0.0F),
                rotL(0.2F, -7.0F, 13.176F, 0.0F),
                rotL(0.22F, -7.0F, 13.031F, 0.0F),
                rotL(0.24F, -7.0F, 12.859F, 0.0F),
                rotL(0.26F, -7.0F, 12.662F, 0.0F),
                rotL(0.28F, -7.0F, 12.439F, 0.0F),
                rotL(0.3F, -7.0F, 12.191F, 0.0F),
                rotL(0.32F, -7.0F, 11.919F, 0.0F),
                rotL(0.34F, -7.0F, 11.622F, 0.0F),
                rotL(0.36F, -7.0F, 11.302F, 0.0F),
                rotL(0.38F, -7.0F, 10.96F, 0.0F),
                rotL(0.4F, -7.0F, 10.595F, 0.0F),
                rotL(0.42F, -7.0F, 10.209F, 0.0F),
                rotL(0.44F, -7.0F, 9.802F, 0.0F),
                rotL(0.46F, -7.0F, 9.376F, 0.0F),
                rotL(0.48F, -7.0F, 8.931F, 0.0F),
                rotL(0.5F, -7.0F, 8.468F, 0.0F),
                rotL(0.52F, -7.0F, 7.987F, 0.0F),
                rotL(0.54F, -7.0F, 7.491F, 0.0F),
                rotL(0.56F, -7.0F, 6.98F, 0.0F),
                rotL(0.58F, -7.0F, 6.454F, 0.0F),
                rotL(0.6F, -7.0F, 5.916F, 0.0F),
                rotL(0.62F, -7.0F, 5.365F, 0.0F),
                rotL(0.64F, -7.0F, 4.804F, 0.0F),
                rotL(0.66F, -7.0F, 4.233F, 0.0F),
                rotL(0.68F, -7.0F, 3.654F, 0.0F),
                rotL(0.7F, -7.0F, 3.067F, 0.0F),
                rotL(0.72F, -7.0F, 2.474F, 0.0F),
                rotL(0.76F, -7.0F, 1.275F, 0.0F),
                rotL(0.86F, -7.0F, -1.748F, 0.0F),
                rotL(0.9F, -7.0F, -2.941F, 0.0F),
                rotL(0.92F, -7.0F, -3.529F, 0.0F),
                rotL(0.94F, -7.0F, -4.11F, 0.0F),
                rotL(0.96F, -7.0F, -4.683F, 0.0F),
                rotL(0.98F, -7.0F, -5.246F, 0.0F),
                rotL(1.0F, -7.0F, -5.799F, 0.0F),
                rotL(1.02F, -7.0F, -6.34F, 0.0F),
                rotL(1.04F, -7.0F, -6.868F, 0.0F),
                rotL(1.06F, -7.0F, -7.383F, 0.0F),
                rotL(1.08F, -7.0F, -7.883F, 0.0F),
                rotL(1.1F, -7.0F, -8.366F, 0.0F)
            ));
        }
        private static void ch_15_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.12F, -7.0F, -8.833F, 0.0F),
                rotL(1.14F, -7.0F, -9.282F, 0.0F),
                rotL(1.16F, -7.0F, -9.713F, 0.0F),
                rotL(1.18F, -7.0F, -10.124F, 0.0F),
                rotL(1.2F, -7.0F, -10.514F, 0.0F),
                rotL(1.22F, -7.0F, -10.883F, 0.0F),
                rotL(1.24F, -7.0F, -11.231F, 0.0F),
                rotL(1.26F, -7.0F, -11.556F, 0.0F),
                rotL(1.28F, -7.0F, -11.857F, 0.0F),
                rotL(1.3F, -7.0F, -12.135F, 0.0F),
                rotL(1.32F, -7.0F, -12.388F, 0.0F),
                rotL(1.34F, -7.0F, -12.616F, 0.0F),
                rotL(1.36F, -7.0F, -12.819F, 0.0F),
                rotL(1.38F, -7.0F, -12.996F, 0.0F),
                rotL(1.4F, -7.0F, -13.147F, 0.0F),
                rotL(1.42F, -7.0F, -13.271F, 0.0F),
                rotL(1.44F, -7.0F, -13.369F, 0.0F),
                rotL(1.46F, -7.0F, -13.44F, 0.0F),
                rotL(1.48F, -7.0F, -13.483F, 0.0F),
                rotL(1.5F, -7.0F, -13.5F, 0.0F),
                rotL(1.52F, -7.0F, -13.489F, 0.0F),
                rotL(1.54F, -7.0F, -13.451F, 0.0F),
                rotL(1.56F, -7.0F, -13.386F, 0.0F),
                rotL(1.58F, -7.0F, -13.294F, 0.0F),
                rotL(1.6F, -7.0F, -13.176F, 0.0F),
                rotL(1.62F, -7.0F, -13.031F, 0.0F),
                rotL(1.64F, -7.0F, -12.859F, 0.0F),
                rotL(1.66F, -7.0F, -12.662F, 0.0F),
                rotL(1.68F, -7.0F, -12.439F, 0.0F),
                rotL(1.7F, -7.0F, -12.191F, 0.0F),
                rotL(1.72F, -7.0F, -11.919F, 0.0F),
                rotL(1.74F, -7.0F, -11.622F, 0.0F),
                rotL(1.76F, -7.0F, -11.302F, 0.0F),
                rotL(1.78F, -7.0F, -10.96F, 0.0F),
                rotL(1.8F, -7.0F, -10.595F, 0.0F),
                rotL(1.82F, -7.0F, -10.209F, 0.0F),
                rotL(1.84F, -7.0F, -9.802F, 0.0F),
                rotL(1.86F, -7.0F, -9.376F, 0.0F),
                rotL(1.88F, -7.0F, -8.931F, 0.0F),
                rotL(1.9F, -7.0F, -8.468F, 0.0F),
                rotL(1.92F, -7.0F, -7.987F, 0.0F),
                rotL(1.94F, -7.0F, -7.491F, 0.0F),
                rotL(1.96F, -7.0F, -6.98F, 0.0F),
                rotL(1.98F, -7.0F, -6.454F, 0.0F),
                rotL(2.0F, -7.0F, -5.916F, 0.0F),
                rotL(2.02F, -7.0F, -5.365F, 0.0F),
                rotL(2.04F, -7.0F, -4.804F, 0.0F),
                rotL(2.06F, -7.0F, -4.233F, 0.0F),
                rotL(2.08F, -7.0F, -3.654F, 0.0F),
                rotL(2.1F, -7.0F, -3.067F, 0.0F)
            ));
        }
        private static void ch_15_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.12F, -7.0F, -2.474F, 0.0F),
                rotL(2.16F, -7.0F, -1.275F, 0.0F),
                rotL(2.26F, -7.0F, 1.748F, 0.0F),
                rotL(2.3F, -7.0F, 2.941F, 0.0F),
                rotL(2.32F, -7.0F, 3.529F, 0.0F),
                rotL(2.34F, -7.0F, 4.11F, 0.0F),
                rotL(2.36F, -7.0F, 4.683F, 0.0F),
                rotL(2.38F, -7.0F, 5.246F, 0.0F),
                rotL(2.4F, -7.0F, 5.799F, 0.0F),
                rotL(2.42F, -7.0F, 6.34F, 0.0F),
                rotL(2.44F, -7.0F, 6.868F, 0.0F),
                rotL(2.46F, -7.0F, 7.383F, 0.0F),
                rotL(2.48F, -7.0F, 7.883F, 0.0F),
                rotL(2.5F, -7.0F, 8.366F, 0.0F),
                rotL(2.52F, -7.0F, 8.833F, 0.0F),
                rotL(2.54F, -7.0F, 9.282F, 0.0F),
                rotL(2.56F, -7.0F, 9.713F, 0.0F),
                rotL(2.58F, -7.0F, 10.124F, 0.0F),
                rotL(2.6F, -7.0F, 10.514F, 0.0F),
                rotL(2.62F, -7.0F, 10.883F, 0.0F),
                rotL(2.64F, -7.0F, 11.231F, 0.0F),
                rotL(2.66F, -7.0F, 11.556F, 0.0F),
                rotL(2.68F, -7.0F, 11.857F, 0.0F),
                rotL(2.7F, -7.0F, 12.135F, 0.0F),
                rotL(2.72F, -7.0F, 12.388F, 0.0F),
                rotL(2.74F, -7.0F, 12.616F, 0.0F),
                rotL(2.76F, -7.0F, 12.819F, 0.0F),
                rotL(2.78F, -7.0F, 12.996F, 0.0F),
                rotL(2.8F, -7.0F, 13.147F, 0.0F)
            ));
        }
        private static void ch_15(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(129);
            ch_15_p0(kfs);
            ch_15_p1(kfs);
            ch_15_p2(kfs);
            b.addAnimation("tail_4_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_16_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -5.0F, 11.931F, 0.0F),
                rotL(0.02F, -5.0F, 12.398F, 0.0F),
                rotL(0.04F, -5.0F, 12.839F, 0.0F),
                rotL(0.06F, -5.0F, 13.254F, 0.0F),
                rotL(0.08F, -5.0F, 13.643F, 0.0F),
                rotL(0.1F, -5.0F, 14.004F, 0.0F),
                rotL(0.12F, -5.0F, 14.337F, 0.0F),
                rotL(0.14F, -5.0F, 14.642F, 0.0F),
                rotL(0.16F, -5.0F, 14.916F, 0.0F),
                rotL(0.18F, -5.0F, 15.161F, 0.0F),
                rotL(0.2F, -5.0F, 15.375F, 0.0F),
                rotL(0.22F, -5.0F, 15.558F, 0.0F),
                rotL(0.24F, -5.0F, 15.71F, 0.0F),
                rotL(0.26F, -5.0F, 15.83F, 0.0F),
                rotL(0.28F, -5.0F, 15.919F, 0.0F),
                rotL(0.3F, -5.0F, 15.975F, 0.0F),
                rotL(0.32F, -5.0F, 15.999F, 0.0F),
                rotL(0.34F, -5.0F, 15.991F, 0.0F),
                rotL(0.36F, -5.0F, 15.951F, 0.0F),
                rotL(0.38F, -5.0F, 15.878F, 0.0F),
                rotL(0.4F, -5.0F, 15.774F, 0.0F),
                rotL(0.42F, -5.0F, 15.637F, 0.0F),
                rotL(0.44F, -5.0F, 15.47F, 0.0F),
                rotL(0.46F, -5.0F, 15.271F, 0.0F),
                rotL(0.48F, -5.0F, 15.041F, 0.0F),
                rotL(0.5F, -5.0F, 14.781F, 0.0F),
                rotL(0.52F, -5.0F, 14.492F, 0.0F),
                rotL(0.54F, -5.0F, 14.173F, 0.0F),
                rotL(0.56F, -5.0F, 13.826F, 0.0F),
                rotL(0.58F, -5.0F, 13.45F, 0.0F),
                rotL(0.6F, -5.0F, 13.048F, 0.0F),
                rotL(0.62F, -5.0F, 12.62F, 0.0F),
                rotL(0.64F, -5.0F, 12.165F, 0.0F),
                rotL(0.66F, -5.0F, 11.687F, 0.0F),
                rotL(0.68F, -5.0F, 11.185F, 0.0F),
                rotL(0.7F, -5.0F, 10.66F, 0.0F),
                rotL(0.72F, -5.0F, 10.114F, 0.0F),
                rotL(0.74F, -5.0F, 9.548F, 0.0F),
                rotL(0.76F, -5.0F, 8.962F, 0.0F),
                rotL(0.78F, -5.0F, 8.359F, 0.0F),
                rotL(0.8F, -5.0F, 7.738F, 0.0F),
                rotL(0.82F, -5.0F, 7.102F, 0.0F),
                rotL(0.84F, -5.0F, 6.452F, 0.0F),
                rotL(0.86F, -5.0F, 5.788F, 0.0F),
                rotL(0.88F, -5.0F, 5.113F, 0.0F),
                rotL(0.9F, -5.0F, 4.428F, 0.0F),
                rotL(0.92F, -5.0F, 3.734F, 0.0F),
                rotL(0.94F, -5.0F, 3.032F, 0.0F),
                rotL(0.98F, -5.0F, 1.611F, 0.0F),
                rotL(1.08F, -5.0F, -1.971F, 0.0F)
            ));
        }
        private static void ch_16_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.1F, -5.0F, -2.682F, 0.0F),
                rotL(1.12F, -5.0F, -3.387F, 0.0F),
                rotL(1.14F, -5.0F, -4.085F, 0.0F),
                rotL(1.16F, -5.0F, -4.775F, 0.0F),
                rotL(1.18F, -5.0F, -5.455F, 0.0F),
                rotL(1.2F, -5.0F, -6.124F, 0.0F),
                rotL(1.22F, -5.0F, -6.781F, 0.0F),
                rotL(1.24F, -5.0F, -7.425F, 0.0F),
                rotL(1.26F, -5.0F, -8.053F, 0.0F),
                rotL(1.28F, -5.0F, -8.665F, 0.0F),
                rotL(1.3F, -5.0F, -9.26F, 0.0F),
                rotL(1.32F, -5.0F, -9.836F, 0.0F),
                rotL(1.34F, -5.0F, -10.392F, 0.0F),
                rotL(1.36F, -5.0F, -10.928F, 0.0F),
                rotL(1.38F, -5.0F, -11.441F, 0.0F),
                rotL(1.4F, -5.0F, -11.931F, 0.0F),
                rotL(1.42F, -5.0F, -12.398F, 0.0F),
                rotL(1.44F, -5.0F, -12.839F, 0.0F),
                rotL(1.46F, -5.0F, -13.254F, 0.0F),
                rotL(1.48F, -5.0F, -13.643F, 0.0F),
                rotL(1.5F, -5.0F, -14.004F, 0.0F),
                rotL(1.52F, -5.0F, -14.337F, 0.0F),
                rotL(1.54F, -5.0F, -14.642F, 0.0F),
                rotL(1.56F, -5.0F, -14.916F, 0.0F),
                rotL(1.58F, -5.0F, -15.161F, 0.0F),
                rotL(1.6F, -5.0F, -15.375F, 0.0F),
                rotL(1.62F, -5.0F, -15.558F, 0.0F),
                rotL(1.64F, -5.0F, -15.71F, 0.0F),
                rotL(1.66F, -5.0F, -15.83F, 0.0F),
                rotL(1.68F, -5.0F, -15.919F, 0.0F),
                rotL(1.7F, -5.0F, -15.975F, 0.0F),
                rotL(1.72F, -5.0F, -15.999F, 0.0F),
                rotL(1.74F, -5.0F, -15.991F, 0.0F),
                rotL(1.76F, -5.0F, -15.951F, 0.0F),
                rotL(1.78F, -5.0F, -15.878F, 0.0F),
                rotL(1.8F, -5.0F, -15.774F, 0.0F),
                rotL(1.82F, -5.0F, -15.637F, 0.0F),
                rotL(1.84F, -5.0F, -15.47F, 0.0F),
                rotL(1.86F, -5.0F, -15.271F, 0.0F),
                rotL(1.88F, -5.0F, -15.041F, 0.0F),
                rotL(1.9F, -5.0F, -14.781F, 0.0F),
                rotL(1.92F, -5.0F, -14.492F, 0.0F),
                rotL(1.94F, -5.0F, -14.173F, 0.0F),
                rotL(1.96F, -5.0F, -13.826F, 0.0F),
                rotL(1.98F, -5.0F, -13.45F, 0.0F),
                rotL(2.0F, -5.0F, -13.048F, 0.0F),
                rotL(2.02F, -5.0F, -12.62F, 0.0F),
                rotL(2.04F, -5.0F, -12.165F, 0.0F),
                rotL(2.06F, -5.0F, -11.687F, 0.0F),
                rotL(2.08F, -5.0F, -11.185F, 0.0F)
            ));
        }
        private static void ch_16_p2(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.1F, -5.0F, -10.66F, 0.0F),
                rotL(2.12F, -5.0F, -10.114F, 0.0F),
                rotL(2.14F, -5.0F, -9.548F, 0.0F),
                rotL(2.16F, -5.0F, -8.962F, 0.0F),
                rotL(2.18F, -5.0F, -8.359F, 0.0F),
                rotL(2.2F, -5.0F, -7.738F, 0.0F),
                rotL(2.22F, -5.0F, -7.102F, 0.0F),
                rotL(2.24F, -5.0F, -6.452F, 0.0F),
                rotL(2.26F, -5.0F, -5.788F, 0.0F),
                rotL(2.28F, -5.0F, -5.113F, 0.0F),
                rotL(2.3F, -5.0F, -4.428F, 0.0F),
                rotL(2.32F, -5.0F, -3.734F, 0.0F),
                rotL(2.34F, -5.0F, -3.032F, 0.0F),
                rotL(2.38F, -5.0F, -1.611F, 0.0F),
                rotL(2.48F, -5.0F, 1.971F, 0.0F),
                rotL(2.5F, -5.0F, 2.682F, 0.0F),
                rotL(2.52F, -5.0F, 3.387F, 0.0F),
                rotL(2.54F, -5.0F, 4.085F, 0.0F),
                rotL(2.56F, -5.0F, 4.775F, 0.0F),
                rotL(2.58F, -5.0F, 5.455F, 0.0F),
                rotL(2.6F, -5.0F, 6.124F, 0.0F),
                rotL(2.62F, -5.0F, 6.781F, 0.0F),
                rotL(2.64F, -5.0F, 7.425F, 0.0F),
                rotL(2.66F, -5.0F, 8.053F, 0.0F),
                rotL(2.68F, -5.0F, 8.665F, 0.0F),
                rotL(2.7F, -5.0F, 9.26F, 0.0F),
                rotL(2.72F, -5.0F, 9.836F, 0.0F),
                rotL(2.74F, -5.0F, 10.392F, 0.0F),
                rotL(2.76F, -5.0F, 10.928F, 0.0F),
                rotL(2.78F, -5.0F, 11.441F, 0.0F),
                rotL(2.8F, -5.0F, 11.931F, 0.0F)
            ));
        }
        private static void ch_16(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(131);
            ch_16_p0(kfs);
            ch_16_p1(kfs);
            ch_16_p2(kfs);
            b.addAnimation("tail_5_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_17(AnimationDefinition.Builder b) {
            b.addAnimation("leg_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -8.0F, 10.0F, -6.0F),
                rotL(1.1F, -8.0F, 10.0F, -6.0F),
                rotL(1.12F, -8.094F, 10.0F, -6.0F),
                rotL(1.14F, -8.371F, 10.0F, -6.0F),
                rotL(1.16F, -8.818F, 10.0F, -6.0F),
                rotL(1.18F, -9.412F, 10.0F, -6.0F),
                rotL(1.2F, -10.123F, 10.0F, -6.0F),
                rotL(1.22F, -10.915F, 10.0F, -6.0F),
                rotL(1.26F, -12.585F, 10.0F, -6.0F),
                rotL(1.28F, -13.377F, 10.0F, -6.0F),
                rotL(1.3F, -14.088F, 10.0F, -6.0F),
                rotL(1.32F, -14.682F, 10.0F, -6.0F),
                rotL(1.34F, -15.129F, 10.0F, -6.0F),
                rotL(1.36F, -15.406F, 10.0F, -6.0F),
                rotL(1.38F, -15.5F, 10.0F, -6.0F),
                rotL(1.4F, -15.406F, 10.0F, -6.0F),
                rotL(1.42F, -15.129F, 10.0F, -6.0F),
                rotL(1.44F, -14.682F, 10.0F, -6.0F),
                rotL(1.46F, -14.088F, 10.0F, -6.0F),
                rotL(1.48F, -13.377F, 10.0F, -6.0F),
                rotL(1.5F, -12.585F, 10.0F, -6.0F),
                rotL(1.54F, -10.915F, 10.0F, -6.0F),
                rotL(1.56F, -10.123F, 10.0F, -6.0F),
                rotL(1.58F, -9.412F, 10.0F, -6.0F),
                rotL(1.6F, -8.818F, 10.0F, -6.0F),
                rotL(1.62F, -8.371F, 10.0F, -6.0F),
                rotL(1.64F, -8.094F, 10.0F, -6.0F),
                rotL(1.66F, -8.0F, 10.0F, -6.0F),
                rotL(2.8F, -8.0F, 10.0F, -6.0F)
            ));
        }
        private static void ch_18(AnimationDefinition.Builder b) {
            b.addAnimation("shin_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 4.0F, 0.0F, 0.0F),
                rotL(1.1F, 4.0F, 0.0F, 0.0F),
                rotL(1.12F, 3.825F, 0.0F, 0.0F),
                rotL(1.14F, 3.307F, 0.0F, 0.0F),
                rotL(1.16F, 2.473F, 0.0F, 0.0F),
                rotL(1.18F, 1.364F, 0.0F, 0.0F),
                rotL(1.2F, 0.037F, 0.0F, 0.0F),
                rotL(1.22F, -1.442F, 0.0F, 0.0F),
                rotL(1.26F, -4.558F, 0.0F, 0.0F),
                rotL(1.28F, -6.037F, 0.0F, 0.0F),
                rotL(1.3F, -7.364F, 0.0F, 0.0F),
                rotL(1.32F, -8.473F, 0.0F, 0.0F),
                rotL(1.34F, -9.307F, 0.0F, 0.0F),
                rotL(1.36F, -9.825F, 0.0F, 0.0F),
                rotL(1.38F, -10.0F, 0.0F, 0.0F),
                rotL(1.4F, -9.825F, 0.0F, 0.0F),
                rotL(1.42F, -9.307F, 0.0F, 0.0F),
                rotL(1.44F, -8.473F, 0.0F, 0.0F),
                rotL(1.46F, -7.364F, 0.0F, 0.0F),
                rotL(1.48F, -6.037F, 0.0F, 0.0F),
                rotL(1.5F, -4.558F, 0.0F, 0.0F),
                rotL(1.54F, -1.442F, 0.0F, 0.0F),
                rotL(1.56F, 0.037F, 0.0F, 0.0F),
                rotL(1.58F, 1.364F, 0.0F, 0.0F),
                rotL(1.6F, 2.473F, 0.0F, 0.0F),
                rotL(1.62F, 3.307F, 0.0F, 0.0F),
                rotL(1.64F, 3.825F, 0.0F, 0.0F),
                rotL(1.66F, 4.0F, 0.0F, 0.0F),
                rotL(2.8F, 4.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_19(AnimationDefinition.Builder b) {
            b.addAnimation("paw_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 4.0F, 0.0F, 6.0F),
                rotL(1.1F, 4.0F, 0.0F, 6.0F),
                rotL(1.12F, 4.125F, 0.0F, 6.0F),
                rotL(1.14F, 4.495F, 0.0F, 6.0F),
                rotL(1.16F, 5.091F, 0.0F, 6.0F),
                rotL(1.18F, 5.883F, 0.0F, 6.0F),
                rotL(1.2F, 6.831F, 0.0F, 6.0F),
                rotL(1.22F, 7.887F, 0.0F, 6.0F),
                rotL(1.26F, 10.113F, 0.0F, 6.0F),
                rotL(1.28F, 11.169F, 0.0F, 6.0F),
                rotL(1.3F, 12.117F, 0.0F, 6.0F),
                rotL(1.32F, 12.909F, 0.0F, 6.0F),
                rotL(1.34F, 13.505F, 0.0F, 6.0F),
                rotL(1.36F, 13.875F, 0.0F, 6.0F),
                rotL(1.38F, 14.0F, 0.0F, 6.0F),
                rotL(1.4F, 13.875F, 0.0F, 6.0F),
                rotL(1.42F, 13.505F, 0.0F, 6.0F),
                rotL(1.44F, 12.909F, 0.0F, 6.0F),
                rotL(1.46F, 12.117F, 0.0F, 6.0F),
                rotL(1.48F, 11.169F, 0.0F, 6.0F),
                rotL(1.5F, 10.113F, 0.0F, 6.0F),
                rotL(1.54F, 7.887F, 0.0F, 6.0F),
                rotL(1.56F, 6.831F, 0.0F, 6.0F),
                rotL(1.58F, 5.883F, 0.0F, 6.0F),
                rotL(1.6F, 5.091F, 0.0F, 6.0F),
                rotL(1.62F, 4.495F, 0.0F, 6.0F),
                rotL(1.64F, 4.125F, 0.0F, 6.0F),
                rotL(1.66F, 4.0F, 0.0F, 6.0F),
                rotL(2.8F, 4.0F, 0.0F, 6.0F)
            ));
        }
        private static void ch_20_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -8.0F, -10.0F, 6.0F),
                rotL(0.08F, -7.719F, -10.0F, 6.0F),
                rotL(0.12F, -7.59F, -10.0F, 6.0F),
                rotL(0.16F, -7.474F, -10.0F, 6.0F),
                rotL(0.18F, -7.422F, -10.0F, 6.0F),
                rotL(0.22F, -7.332F, -10.0F, 6.0F),
                rotL(0.24F, -7.295F, -10.0F, 6.0F),
                rotL(0.26F, -7.264F, -10.0F, 6.0F),
                rotL(0.28F, -7.239F, -10.0F, 6.0F),
                rotL(0.3F, -7.22F, -10.0F, 6.0F),
                rotL(0.32F, -7.207F, -10.0F, 6.0F),
                rotL(0.34F, -7.201F, -10.0F, 6.0F),
                rotL(0.36F, -7.201F, -10.0F, 6.0F),
                rotL(0.38F, -7.207F, -10.0F, 6.0F),
                rotL(0.4F, -7.22F, -10.0F, 6.0F),
                rotL(0.42F, -7.239F, -10.0F, 6.0F),
                rotL(0.44F, -7.264F, -10.0F, 6.0F),
                rotL(0.46F, -7.295F, -10.0F, 6.0F),
                rotL(0.48F, -7.332F, -10.0F, 6.0F),
                rotL(0.52F, -7.422F, -10.0F, 6.0F),
                rotL(0.56F, -7.53F, -10.0F, 6.0F),
                rotL(0.6F, -7.653F, -10.0F, 6.0F),
                rotL(0.68F, -7.928F, -10.0F, 6.0F),
                rotL(0.76F, -8.213F, -10.0F, 6.0F),
                rotL(0.8F, -8.347F, -10.0F, 6.0F),
                rotL(0.84F, -8.47F, -10.0F, 6.0F),
                rotL(0.88F, -8.578F, -10.0F, 6.0F),
                rotL(0.9F, -8.626F, -10.0F, 6.0F),
                rotL(0.92F, -8.668F, -10.0F, 6.0F),
                rotL(0.96F, -8.736F, -10.0F, 6.0F),
                rotL(0.98F, -8.761F, -10.0F, 6.0F),
                rotL(1.0F, -8.78F, -10.0F, 6.0F),
                rotL(1.02F, -8.793F, -10.0F, 6.0F),
                rotL(1.04F, -8.799F, -10.0F, 6.0F),
                rotL(1.06F, -8.799F, -10.0F, 6.0F),
                rotL(1.08F, -8.793F, -10.0F, 6.0F),
                rotL(1.1F, -8.78F, -10.0F, 6.0F),
                rotL(1.12F, -8.761F, -10.0F, 6.0F),
                rotL(1.14F, -8.736F, -10.0F, 6.0F),
                rotL(1.18F, -8.668F, -10.0F, 6.0F),
                rotL(1.2F, -8.626F, -10.0F, 6.0F),
                rotL(1.24F, -8.526F, -10.0F, 6.0F),
                rotL(1.28F, -8.41F, -10.0F, 6.0F),
                rotL(1.34F, -8.213F, -10.0F, 6.0F),
                rotL(1.46F, -7.787F, -10.0F, 6.0F),
                rotL(1.5F, -7.653F, -10.0F, 6.0F),
                rotL(1.54F, -7.53F, -10.0F, 6.0F),
                rotL(1.58F, -7.422F, -10.0F, 6.0F),
                rotL(1.62F, -7.332F, -10.0F, 6.0F),
                rotL(1.64F, -7.295F, -10.0F, 6.0F)
            ));
        }
        private static void ch_20_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.66F, -7.264F, -10.0F, 6.0F),
                rotL(1.68F, -7.239F, -10.0F, 6.0F),
                rotL(1.7F, -7.22F, -10.0F, 6.0F),
                rotL(1.72F, -7.207F, -10.0F, 6.0F),
                rotL(1.74F, -7.201F, -10.0F, 6.0F),
                rotL(1.76F, -7.201F, -10.0F, 6.0F),
                rotL(1.78F, -7.207F, -10.0F, 6.0F),
                rotL(1.8F, -7.22F, -10.0F, 6.0F),
                rotL(1.82F, -7.239F, -10.0F, 6.0F),
                rotL(1.84F, -7.264F, -10.0F, 6.0F),
                rotL(1.86F, -7.295F, -10.0F, 6.0F),
                rotL(1.88F, -7.332F, -10.0F, 6.0F),
                rotL(1.92F, -7.422F, -10.0F, 6.0F),
                rotL(1.96F, -7.53F, -10.0F, 6.0F),
                rotL(2.0F, -7.653F, -10.0F, 6.0F),
                rotL(2.08F, -7.928F, -10.0F, 6.0F),
                rotL(2.16F, -8.213F, -10.0F, 6.0F),
                rotL(2.2F, -8.347F, -10.0F, 6.0F),
                rotL(2.24F, -8.47F, -10.0F, 6.0F),
                rotL(2.28F, -8.578F, -10.0F, 6.0F),
                rotL(2.3F, -8.626F, -10.0F, 6.0F),
                rotL(2.32F, -8.668F, -10.0F, 6.0F),
                rotL(2.36F, -8.736F, -10.0F, 6.0F),
                rotL(2.38F, -8.761F, -10.0F, 6.0F),
                rotL(2.4F, -8.78F, -10.0F, 6.0F),
                rotL(2.42F, -8.793F, -10.0F, 6.0F),
                rotL(2.44F, -8.799F, -10.0F, 6.0F),
                rotL(2.46F, -8.799F, -10.0F, 6.0F),
                rotL(2.48F, -8.793F, -10.0F, 6.0F),
                rotL(2.5F, -8.78F, -10.0F, 6.0F),
                rotL(2.52F, -8.761F, -10.0F, 6.0F),
                rotL(2.54F, -8.736F, -10.0F, 6.0F),
                rotL(2.58F, -8.668F, -10.0F, 6.0F),
                rotL(2.6F, -8.626F, -10.0F, 6.0F),
                rotL(2.64F, -8.526F, -10.0F, 6.0F),
                rotL(2.68F, -8.41F, -10.0F, 6.0F),
                rotL(2.74F, -8.213F, -10.0F, 6.0F),
                rotL(2.8F, -8.0F, -10.0F, 6.0F)
            ));
        }
        private static void ch_20(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(88);
            ch_20_p0(kfs);
            ch_20_p1(kfs);
            b.addAnimation("leg_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_21(AnimationDefinition.Builder b) {
            b.addAnimation("shin_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 4.0F, 0.0F, 0.0F),
                rotL(2.8F, 4.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_22(AnimationDefinition.Builder b) {
            b.addAnimation("paw_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 4.0F, 0.0F, -6.0F),
                rotL(2.8F, 4.0F, 0.0F, -6.0F)
            ));
        }
        private static void ch_23_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 4.0F, -10.0F, -6.0F),
                rotL(0.08F, 3.789F, -10.0F, -6.0F),
                rotL(0.14F, 3.647F, -10.0F, -6.0F),
                rotL(0.18F, 3.566F, -10.0F, -6.0F),
                rotL(0.22F, 3.499F, -10.0F, -6.0F),
                rotL(0.26F, 3.448F, -10.0F, -6.0F),
                rotL(0.3F, 3.415F, -10.0F, -6.0F),
                rotL(0.32F, 3.405F, -10.0F, -6.0F),
                rotL(0.36F, 3.401F, -10.0F, -6.0F),
                rotL(0.38F, 3.405F, -10.0F, -6.0F),
                rotL(0.42F, 3.429F, -10.0F, -6.0F),
                rotL(0.46F, 3.472F, -10.0F, -6.0F),
                rotL(0.5F, 3.531F, -10.0F, -6.0F),
                rotL(0.54F, 3.605F, -10.0F, -6.0F),
                rotL(0.58F, 3.692F, -10.0F, -6.0F),
                rotL(0.64F, 3.84F, -10.0F, -6.0F),
                rotL(0.78F, 4.211F, -10.0F, -6.0F),
                rotL(0.84F, 4.353F, -10.0F, -6.0F),
                rotL(0.88F, 4.434F, -10.0F, -6.0F),
                rotL(0.92F, 4.501F, -10.0F, -6.0F),
                rotL(0.96F, 4.552F, -10.0F, -6.0F),
                rotL(1.0F, 4.585F, -10.0F, -6.0F),
                rotL(1.02F, 4.595F, -10.0F, -6.0F),
                rotL(1.06F, 4.599F, -10.0F, -6.0F),
                rotL(1.08F, 4.595F, -10.0F, -6.0F),
                rotL(1.12F, 4.571F, -10.0F, -6.0F),
                rotL(1.16F, 4.528F, -10.0F, -6.0F),
                rotL(1.18F, 4.501F, -10.0F, -6.0F),
                rotL(1.22F, 4.434F, -10.0F, -6.0F),
                rotL(1.26F, 4.353F, -10.0F, -6.0F),
                rotL(1.32F, 4.211F, -10.0F, -6.0F),
                rotL(1.48F, 3.789F, -10.0F, -6.0F),
                rotL(1.54F, 3.647F, -10.0F, -6.0F),
                rotL(1.58F, 3.566F, -10.0F, -6.0F),
                rotL(1.62F, 3.499F, -10.0F, -6.0F),
                rotL(1.66F, 3.448F, -10.0F, -6.0F),
                rotL(1.7F, 3.415F, -10.0F, -6.0F),
                rotL(1.72F, 3.405F, -10.0F, -6.0F),
                rotL(1.76F, 3.401F, -10.0F, -6.0F),
                rotL(1.78F, 3.405F, -10.0F, -6.0F),
                rotL(1.82F, 3.429F, -10.0F, -6.0F),
                rotL(1.86F, 3.472F, -10.0F, -6.0F),
                rotL(1.9F, 3.531F, -10.0F, -6.0F),
                rotL(1.94F, 3.605F, -10.0F, -6.0F),
                rotL(1.98F, 3.692F, -10.0F, -6.0F),
                rotL(2.04F, 3.84F, -10.0F, -6.0F),
                rotL(2.18F, 4.211F, -10.0F, -6.0F),
                rotL(2.24F, 4.353F, -10.0F, -6.0F),
                rotL(2.28F, 4.434F, -10.0F, -6.0F),
                rotL(2.32F, 4.501F, -10.0F, -6.0F)
            ));
        }
        private static void ch_23_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.36F, 4.552F, -10.0F, -6.0F),
                rotL(2.4F, 4.585F, -10.0F, -6.0F),
                rotL(2.42F, 4.595F, -10.0F, -6.0F),
                rotL(2.46F, 4.599F, -10.0F, -6.0F),
                rotL(2.48F, 4.595F, -10.0F, -6.0F),
                rotL(2.52F, 4.571F, -10.0F, -6.0F),
                rotL(2.56F, 4.528F, -10.0F, -6.0F),
                rotL(2.58F, 4.501F, -10.0F, -6.0F),
                rotL(2.62F, 4.434F, -10.0F, -6.0F),
                rotL(2.66F, 4.353F, -10.0F, -6.0F),
                rotL(2.72F, 4.211F, -10.0F, -6.0F),
                rotL(2.8F, 4.0F, -10.0F, -6.0F)
            ));
        }
        private static void ch_23(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(62);
            ch_23_p0(kfs);
            ch_23_p1(kfs);
            b.addAnimation("leg_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_24(AnimationDefinition.Builder b) {
            b.addAnimation("shin_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -6.0F, 0.0F, 0.0F),
                rotL(2.8F, -6.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_25(AnimationDefinition.Builder b) {
            b.addAnimation("paw_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -2.0F, 0.0F, 6.0F),
                rotL(2.8F, -2.0F, 0.0F, 6.0F)
            ));
        }
        private static void ch_26_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 4.0F, 10.0F, 6.0F),
                rotL(0.08F, 3.789F, 10.0F, 6.0F),
                rotL(0.14F, 3.647F, 10.0F, 6.0F),
                rotL(0.18F, 3.566F, 10.0F, 6.0F),
                rotL(0.22F, 3.499F, 10.0F, 6.0F),
                rotL(0.26F, 3.448F, 10.0F, 6.0F),
                rotL(0.3F, 3.415F, 10.0F, 6.0F),
                rotL(0.32F, 3.405F, 10.0F, 6.0F),
                rotL(0.36F, 3.401F, 10.0F, 6.0F),
                rotL(0.38F, 3.405F, 10.0F, 6.0F),
                rotL(0.42F, 3.429F, 10.0F, 6.0F),
                rotL(0.46F, 3.472F, 10.0F, 6.0F),
                rotL(0.5F, 3.531F, 10.0F, 6.0F),
                rotL(0.54F, 3.605F, 10.0F, 6.0F),
                rotL(0.58F, 3.692F, 10.0F, 6.0F),
                rotL(0.64F, 3.84F, 10.0F, 6.0F),
                rotL(0.78F, 4.211F, 10.0F, 6.0F),
                rotL(0.84F, 4.353F, 10.0F, 6.0F),
                rotL(0.88F, 4.434F, 10.0F, 6.0F),
                rotL(0.92F, 4.501F, 10.0F, 6.0F),
                rotL(0.96F, 4.552F, 10.0F, 6.0F),
                rotL(1.0F, 4.585F, 10.0F, 6.0F),
                rotL(1.02F, 4.595F, 10.0F, 6.0F),
                rotL(1.06F, 4.599F, 10.0F, 6.0F),
                rotL(1.08F, 4.595F, 10.0F, 6.0F),
                rotL(1.12F, 4.571F, 10.0F, 6.0F),
                rotL(1.16F, 4.528F, 10.0F, 6.0F),
                rotL(1.18F, 4.501F, 10.0F, 6.0F),
                rotL(1.22F, 4.434F, 10.0F, 6.0F),
                rotL(1.26F, 4.353F, 10.0F, 6.0F),
                rotL(1.32F, 4.211F, 10.0F, 6.0F),
                rotL(1.48F, 3.789F, 10.0F, 6.0F),
                rotL(1.54F, 3.647F, 10.0F, 6.0F),
                rotL(1.58F, 3.566F, 10.0F, 6.0F),
                rotL(1.62F, 3.499F, 10.0F, 6.0F),
                rotL(1.66F, 3.448F, 10.0F, 6.0F),
                rotL(1.7F, 3.415F, 10.0F, 6.0F),
                rotL(1.72F, 3.405F, 10.0F, 6.0F),
                rotL(1.76F, 3.401F, 10.0F, 6.0F),
                rotL(1.78F, 3.405F, 10.0F, 6.0F),
                rotL(1.82F, 3.429F, 10.0F, 6.0F),
                rotL(1.86F, 3.472F, 10.0F, 6.0F),
                rotL(1.9F, 3.531F, 10.0F, 6.0F),
                rotL(1.94F, 3.605F, 10.0F, 6.0F),
                rotL(1.98F, 3.692F, 10.0F, 6.0F),
                rotL(2.04F, 3.84F, 10.0F, 6.0F),
                rotL(2.18F, 4.211F, 10.0F, 6.0F),
                rotL(2.24F, 4.353F, 10.0F, 6.0F),
                rotL(2.28F, 4.434F, 10.0F, 6.0F),
                rotL(2.32F, 4.501F, 10.0F, 6.0F)
            ));
        }
        private static void ch_26_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(2.36F, 4.552F, 10.0F, 6.0F),
                rotL(2.4F, 4.585F, 10.0F, 6.0F),
                rotL(2.42F, 4.595F, 10.0F, 6.0F),
                rotL(2.46F, 4.599F, 10.0F, 6.0F),
                rotL(2.48F, 4.595F, 10.0F, 6.0F),
                rotL(2.52F, 4.571F, 10.0F, 6.0F),
                rotL(2.56F, 4.528F, 10.0F, 6.0F),
                rotL(2.58F, 4.501F, 10.0F, 6.0F),
                rotL(2.62F, 4.434F, 10.0F, 6.0F),
                rotL(2.66F, 4.353F, 10.0F, 6.0F),
                rotL(2.72F, 4.211F, 10.0F, 6.0F),
                rotL(2.8F, 4.0F, 10.0F, 6.0F)
            ));
        }
        private static void ch_26(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(62);
            ch_26_p0(kfs);
            ch_26_p1(kfs);
            b.addAnimation("leg_br", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_27(AnimationDefinition.Builder b) {
            b.addAnimation("shin_br", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -6.0F, 0.0F, 0.0F),
                rotL(2.8F, -6.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_28(AnimationDefinition.Builder b) {
            b.addAnimation("paw_br", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -2.0F, 0.0F, -6.0F),
                rotL(2.8F, -2.0F, 0.0F, -6.0F)
            ));
        }
        static AnimationDefinition create() {
            AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(2.8F).looping();
            ch_0(b);
            ch_1(b);
            ch_2(b);
            ch_3(b);
            ch_4(b);
            ch_5(b);
            ch_6(b);
            ch_7(b);
            ch_8(b);
            ch_9(b);
            ch_10(b);
            ch_11(b);
            ch_12(b);
            ch_13(b);
            ch_14(b);
            ch_15(b);
            ch_16(b);
            ch_17(b);
            ch_18(b);
            ch_19(b);
            ch_20(b);
            ch_21(b);
            ch_22(b);
            ch_23(b);
            ch_24(b);
            ch_25(b);
            ch_26(b);
            ch_27(b);
            ch_28(b);
            return b.build();
        }
    }

    private static final class ClimbAnimBuilder {
        private static void ch_0(AnimationDefinition.Builder b) {
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -87.5F, 0.0F, 0.0F),
                rotL(0.02F, -87.848F, -0.439F, -0.401F),
                rotL(0.04F, -88.174F, -0.87F, -0.796F),
                rotL(0.06F, -88.458F, -1.288F, -1.178F),
                rotL(0.08F, -88.682F, -1.686F, -1.542F),
                rotL(0.1F, -88.832F, -2.057F, -1.881F),
                rotL(0.12F, -88.897F, -2.396F, -2.191F),
                rotL(0.14F, -88.875F, -2.697F, -2.466F),
                rotL(0.16F, -88.767F, -2.955F, -2.702F),
                rotL(0.18F, -88.579F, -3.167F, -2.895F),
                rotL(0.2F, -88.323F, -3.329F, -3.043F),
                rotL(0.22F, -88.015F, -3.438F, -3.143F),
                rotL(0.24F, -87.675F, -3.493F, -3.194F),
                rotL(0.26F, -87.325F, -3.493F, -3.194F),
                rotL(0.28F, -86.985F, -3.438F, -3.143F),
                rotL(0.3F, -86.677F, -3.329F, -3.043F),
                rotL(0.32F, -86.421F, -3.167F, -2.895F),
                rotL(0.34F, -86.233F, -2.955F, -2.702F),
                rotL(0.36F, -86.125F, -2.697F, -2.466F),
                rotL(0.38F, -86.103F, -2.396F, -2.191F),
                rotL(0.4F, -86.168F, -2.057F, -1.881F),
                rotL(0.42F, -86.318F, -1.686F, -1.542F),
                rotL(0.44F, -86.542F, -1.288F, -1.178F),
                rotL(0.46F, -86.826F, -0.87F, -0.796F),
                rotL(0.48F, -87.152F, -0.439F, -0.401F),
                rotL(0.52F, -87.848F, 0.439F, 0.401F),
                rotL(0.54F, -88.174F, 0.87F, 0.796F),
                rotL(0.56F, -88.458F, 1.288F, 1.178F),
                rotL(0.58F, -88.682F, 1.686F, 1.542F),
                rotL(0.6F, -88.832F, 2.057F, 1.881F),
                rotL(0.62F, -88.897F, 2.396F, 2.191F),
                rotL(0.64F, -88.875F, 2.697F, 2.466F),
                rotL(0.66F, -88.767F, 2.955F, 2.702F),
                rotL(0.68F, -88.579F, 3.167F, 2.895F),
                rotL(0.7F, -88.323F, 3.329F, 3.043F),
                rotL(0.72F, -88.015F, 3.438F, 3.143F),
                rotL(0.74F, -87.675F, 3.493F, 3.194F),
                rotL(0.76F, -87.325F, 3.493F, 3.194F),
                rotL(0.78F, -86.985F, 3.438F, 3.143F),
                rotL(0.8F, -86.677F, 3.329F, 3.043F),
                rotL(0.82F, -86.421F, 3.167F, 2.895F),
                rotL(0.84F, -86.233F, 2.955F, 2.702F),
                rotL(0.86F, -86.125F, 2.697F, 2.466F),
                rotL(0.88F, -86.103F, 2.396F, 2.191F),
                rotL(0.9F, -86.168F, 2.057F, 1.881F),
                rotL(0.92F, -86.318F, 1.686F, 1.542F),
                rotL(0.94F, -86.542F, 1.288F, 1.178F),
                rotL(0.96F, -86.826F, 0.87F, 0.796F),
                rotL(0.98F, -87.152F, 0.439F, 0.401F),
                rotL(1.0F, -87.5F, 0.0F, 0.0F)
            ));
        }
        private static void ch_1_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                posL(0.0F, 0.0F, 1.5F, 2.15F),
                posL(0.02F, 0.053F, 1.585F, 2.167F),
                posL(0.04F, 0.104F, 1.664F, 2.185F),
                posL(0.06F, 0.155F, 1.733F, 2.201F),
                posL(0.08F, 0.202F, 1.787F, 2.217F),
                posL(0.1F, 0.247F, 1.823F, 2.232F),
                posL(0.12F, 0.287F, 1.839F, 2.246F),
                posL(0.14F, 0.324F, 1.834F, 2.258F),
                posL(0.16F, 0.355F, 1.808F, 2.268F),
                posL(0.18F, 0.38F, 1.762F, 2.277F),
                posL(0.2F, 0.399F, 1.7F, 2.283F),
                posL(0.22F, 0.413F, 1.625F, 2.288F),
                posL(0.24F, 0.419F, 1.543F, 2.29F),
                posL(0.26F, 0.419F, 1.457F, 2.29F),
                posL(0.28F, 0.413F, 1.375F, 2.288F),
                posL(0.3F, 0.399F, 1.3F, 2.283F),
                posL(0.32F, 0.38F, 1.238F, 2.277F),
                posL(0.34F, 0.355F, 1.192F, 2.268F),
                posL(0.36F, 0.324F, 1.166F, 2.258F),
                posL(0.38F, 0.287F, 1.161F, 2.246F),
                posL(0.4F, 0.247F, 1.177F, 2.232F),
                posL(0.42F, 0.202F, 1.213F, 2.217F),
                posL(0.44F, 0.155F, 1.267F, 2.201F),
                posL(0.46F, 0.104F, 1.336F, 2.185F),
                posL(0.48F, 0.053F, 1.415F, 2.167F),
                posL(0.5F, 0.0F, 1.5F, 2.15F),
                posL(0.52F, -0.053F, 1.585F, 2.167F),
                posL(0.54F, -0.104F, 1.664F, 2.185F),
                posL(0.56F, -0.155F, 1.733F, 2.201F),
                posL(0.58F, -0.202F, 1.787F, 2.217F),
                posL(0.6F, -0.247F, 1.823F, 2.232F),
                posL(0.62F, -0.287F, 1.839F, 2.246F),
                posL(0.64F, -0.324F, 1.834F, 2.258F),
                posL(0.66F, -0.355F, 1.808F, 2.268F),
                posL(0.68F, -0.38F, 1.762F, 2.277F),
                posL(0.7F, -0.399F, 1.7F, 2.283F),
                posL(0.72F, -0.413F, 1.625F, 2.288F),
                posL(0.74F, -0.419F, 1.543F, 2.29F),
                posL(0.76F, -0.419F, 1.457F, 2.29F),
                posL(0.78F, -0.413F, 1.375F, 2.288F),
                posL(0.8F, -0.399F, 1.3F, 2.283F),
                posL(0.82F, -0.38F, 1.238F, 2.277F),
                posL(0.84F, -0.355F, 1.192F, 2.268F),
                posL(0.86F, -0.324F, 1.166F, 2.258F),
                posL(0.88F, -0.287F, 1.161F, 2.246F),
                posL(0.9F, -0.247F, 1.177F, 2.232F),
                posL(0.92F, -0.202F, 1.213F, 2.217F),
                posL(0.94F, -0.155F, 1.267F, 2.201F),
                posL(0.96F, -0.104F, 1.336F, 2.185F),
                posL(0.98F, -0.053F, 1.415F, 2.167F)
            ));
        }
        private static void ch_1_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                posL(1.0F, 0.0F, 1.5F, 2.15F)
            ));
        }
        private static void ch_1(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(51);
            ch_1_p0(kfs);
            ch_1_p1(kfs);
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.POSITION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_2(AnimationDefinition.Builder b) {
            b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -2.0F, 0.0F, 0.0F),
                rotL(0.02F, -2.0F, -1.567F, 0.526F),
                rotL(0.04F, -2.0F, -3.109F, 1.044F),
                rotL(0.06F, -2.0F, -4.602F, 1.546F),
                rotL(0.08F, -2.0F, -6.022F, 2.023F),
                rotL(0.1F, -2.0F, -7.347F, 2.469F),
                rotL(0.12F, -2.0F, -8.557F, 2.875F),
                rotL(0.14F, -2.0F, -9.631F, 3.236F),
                rotL(0.16F, -2.0F, -10.554F, 3.546F),
                rotL(0.18F, -2.0F, -11.31F, 3.8F),
                rotL(0.2F, -2.0F, -11.888F, 3.994F),
                rotL(0.22F, -2.0F, -12.279F, 4.126F),
                rotL(0.24F, -2.0F, -12.475F, 4.192F),
                rotL(0.26F, -2.0F, -12.475F, 4.192F),
                rotL(0.28F, -2.0F, -12.279F, 4.126F),
                rotL(0.3F, -2.0F, -11.888F, 3.994F),
                rotL(0.32F, -2.0F, -11.31F, 3.8F),
                rotL(0.34F, -2.0F, -10.554F, 3.546F),
                rotL(0.36F, -2.0F, -9.631F, 3.236F),
                rotL(0.38F, -2.0F, -8.557F, 2.875F),
                rotL(0.4F, -2.0F, -7.347F, 2.469F),
                rotL(0.42F, -2.0F, -6.022F, 2.023F),
                rotL(0.44F, -2.0F, -4.602F, 1.546F),
                rotL(0.46F, -2.0F, -3.109F, 1.044F),
                rotL(0.48F, -2.0F, -1.567F, 0.526F),
                rotL(0.52F, -2.0F, 1.567F, -0.526F),
                rotL(0.54F, -2.0F, 3.109F, -1.044F),
                rotL(0.56F, -2.0F, 4.602F, -1.546F),
                rotL(0.58F, -2.0F, 6.022F, -2.023F),
                rotL(0.6F, -2.0F, 7.347F, -2.469F),
                rotL(0.62F, -2.0F, 8.557F, -2.875F),
                rotL(0.64F, -2.0F, 9.631F, -3.236F),
                rotL(0.66F, -2.0F, 10.554F, -3.546F),
                rotL(0.68F, -2.0F, 11.31F, -3.8F),
                rotL(0.7F, -2.0F, 11.888F, -3.994F),
                rotL(0.72F, -2.0F, 12.279F, -4.126F),
                rotL(0.74F, -2.0F, 12.475F, -4.192F),
                rotL(0.76F, -2.0F, 12.475F, -4.192F),
                rotL(0.78F, -2.0F, 12.279F, -4.126F),
                rotL(0.8F, -2.0F, 11.888F, -3.994F),
                rotL(0.82F, -2.0F, 11.31F, -3.8F),
                rotL(0.84F, -2.0F, 10.554F, -3.546F),
                rotL(0.86F, -2.0F, 9.631F, -3.236F),
                rotL(0.88F, -2.0F, 8.557F, -2.875F),
                rotL(0.9F, -2.0F, 7.347F, -2.469F),
                rotL(0.92F, -2.0F, 6.022F, -2.023F),
                rotL(0.94F, -2.0F, 4.602F, -1.546F),
                rotL(0.96F, -2.0F, 3.109F, -1.044F),
                rotL(0.98F, -2.0F, 1.567F, -0.526F),
                rotL(1.0F, -2.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_3(AnimationDefinition.Builder b) {
            b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.POSITION,
                posL(0.0F, 0.0F, 0.0F, 0.0F),
                posL(0.04F, 0.0F, 0.058F, 0.0F),
                posL(0.06F, 0.0F, 0.082F, 0.0F),
                posL(0.08F, 0.0F, 0.101F, 0.0F),
                posL(0.1F, 0.0F, 0.114F, 0.0F),
                posL(0.12F, 0.0F, 0.12F, 0.0F),
                posL(0.14F, 0.0F, 0.118F, 0.0F),
                posL(0.16F, 0.0F, 0.109F, 0.0F),
                posL(0.2F, 0.0F, 0.07F, 0.0F),
                posL(0.3F, 0.0F, -0.07F, 0.0F),
                posL(0.32F, 0.0F, -0.092F, 0.0F),
                posL(0.34F, 0.0F, -0.109F, 0.0F),
                posL(0.36F, 0.0F, -0.118F, 0.0F),
                posL(0.38F, 0.0F, -0.12F, 0.0F),
                posL(0.4F, 0.0F, -0.114F, 0.0F),
                posL(0.42F, 0.0F, -0.101F, 0.0F),
                posL(0.44F, 0.0F, -0.082F, 0.0F),
                posL(0.48F, 0.0F, -0.03F, 0.0F),
                posL(0.54F, 0.0F, 0.058F, 0.0F),
                posL(0.58F, 0.0F, 0.101F, 0.0F),
                posL(0.6F, 0.0F, 0.114F, 0.0F),
                posL(0.62F, 0.0F, 0.12F, 0.0F),
                posL(0.64F, 0.0F, 0.118F, 0.0F),
                posL(0.66F, 0.0F, 0.109F, 0.0F),
                posL(0.68F, 0.0F, 0.092F, 0.0F),
                posL(0.72F, 0.0F, 0.044F, 0.0F),
                posL(0.8F, 0.0F, -0.07F, 0.0F),
                posL(0.82F, 0.0F, -0.092F, 0.0F),
                posL(0.84F, 0.0F, -0.109F, 0.0F),
                posL(0.86F, 0.0F, -0.118F, 0.0F),
                posL(0.88F, 0.0F, -0.12F, 0.0F),
                posL(0.9F, 0.0F, -0.114F, 0.0F),
                posL(0.92F, 0.0F, -0.101F, 0.0F),
                posL(0.96F, 0.0F, -0.058F, 0.0F),
                posL(1.0F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_4_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 1.5F, -7.056F, 0.0F),
                rotL(0.02F, 1.5F, -5.558F, -0.251F),
                rotL(0.04F, 1.5F, -3.972F, -0.497F),
                rotL(0.06F, 1.5F, -2.324F, -0.736F),
                rotL(0.08F, 1.5F, -0.639F, -0.964F),
                rotL(0.1F, 1.5F, 1.056F, -1.176F),
                rotL(0.12F, 1.5F, 2.735F, -1.369F),
                rotL(0.14F, 1.5F, 4.37F, -1.541F),
                rotL(0.16F, 1.5F, 5.936F, -1.689F),
                rotL(0.18F, 1.5F, 7.409F, -1.81F),
                rotL(0.2F, 1.5F, 8.765F, -1.902F),
                rotL(0.22F, 1.5F, 9.983F, -1.965F),
                rotL(0.24F, 1.5F, 11.043F, -1.996F),
                rotL(0.26F, 1.5F, 11.929F, -1.996F),
                rotL(0.28F, 1.5F, 12.627F, -1.965F),
                rotL(0.3F, 1.5F, 13.126F, -1.902F),
                rotL(0.32F, 1.5F, 13.418F, -1.81F),
                rotL(0.34F, 1.5F, 13.498F, -1.689F),
                rotL(0.36F, 1.5F, 13.366F, -1.541F),
                rotL(0.38F, 1.5F, 13.022F, -1.369F),
                rotL(0.4F, 1.5F, 12.473F, -1.176F),
                rotL(0.42F, 1.5F, 11.728F, -0.964F),
                rotL(0.44F, 1.5F, 10.797F, -0.736F),
                rotL(0.46F, 1.5F, 9.697F, -0.497F),
                rotL(0.48F, 1.5F, 8.443F, -0.251F),
                rotL(0.5F, 1.5F, 7.056F, 0.0F),
                rotL(0.52F, 1.5F, 5.558F, 0.251F),
                rotL(0.54F, 1.5F, 3.972F, 0.497F),
                rotL(0.56F, 1.5F, 2.324F, 0.736F),
                rotL(0.58F, 1.5F, 0.639F, 0.964F),
                rotL(0.6F, 1.5F, -1.056F, 1.176F),
                rotL(0.62F, 1.5F, -2.735F, 1.369F),
                rotL(0.64F, 1.5F, -4.37F, 1.541F),
                rotL(0.66F, 1.5F, -5.936F, 1.689F),
                rotL(0.68F, 1.5F, -7.409F, 1.81F),
                rotL(0.7F, 1.5F, -8.765F, 1.902F),
                rotL(0.72F, 1.5F, -9.983F, 1.965F),
                rotL(0.74F, 1.5F, -11.043F, 1.996F),
                rotL(0.76F, 1.5F, -11.929F, 1.996F),
                rotL(0.78F, 1.5F, -12.627F, 1.965F),
                rotL(0.8F, 1.5F, -13.126F, 1.902F),
                rotL(0.82F, 1.5F, -13.418F, 1.81F),
                rotL(0.84F, 1.5F, -13.498F, 1.689F),
                rotL(0.86F, 1.5F, -13.366F, 1.541F),
                rotL(0.88F, 1.5F, -13.022F, 1.369F),
                rotL(0.9F, 1.5F, -12.473F, 1.176F),
                rotL(0.92F, 1.5F, -11.728F, 0.964F),
                rotL(0.94F, 1.5F, -10.797F, 0.736F),
                rotL(0.96F, 1.5F, -9.697F, 0.497F),
                rotL(0.98F, 1.5F, -8.443F, 0.251F)
            ));
        }
        private static void ch_4_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 1.5F, -7.056F, 0.0F)
            ));
        }
        private static void ch_4(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(51);
            ch_4_p0(kfs);
            ch_4_p1(kfs);
            b.addAnimation("mid_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_5_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 2.5F, -12.201F, 0.0F),
                rotL(0.02F, 2.5F, -11.011F, -0.401F),
                rotL(0.04F, 2.5F, -9.648F, -0.796F),
                rotL(0.06F, 2.5F, -8.132F, -1.178F),
                rotL(0.08F, 2.5F, -6.489F, -1.542F),
                rotL(0.1F, 2.5F, -4.742F, -1.881F),
                rotL(0.12F, 2.5F, -2.921F, -2.191F),
                rotL(0.14F, 2.5F, -1.054F, -2.466F),
                rotL(0.16F, 2.5F, 0.829F, -2.702F),
                rotL(0.18F, 2.5F, 2.7F, -2.895F),
                rotL(0.2F, 2.5F, 4.528F, -3.043F),
                rotL(0.22F, 2.5F, 6.284F, -3.143F),
                rotL(0.24F, 2.5F, 7.942F, -3.194F),
                rotL(0.26F, 2.5F, 9.474F, -3.194F),
                rotL(0.28F, 2.5F, 10.857F, -3.143F),
                rotL(0.3F, 2.5F, 12.069F, -3.043F),
                rotL(0.32F, 2.5F, 13.09F, -2.895F),
                rotL(0.34F, 2.5F, 13.905F, -2.702F),
                rotL(0.36F, 2.5F, 14.5F, -2.466F),
                rotL(0.38F, 2.5F, 14.867F, -2.191F),
                rotL(0.4F, 2.5F, 15.0F, -1.881F),
                rotL(0.42F, 2.5F, 14.895F, -1.542F),
                rotL(0.44F, 2.5F, 14.556F, -1.178F),
                rotL(0.46F, 2.5F, 13.988F, -0.796F),
                rotL(0.48F, 2.5F, 13.199F, -0.401F),
                rotL(0.5F, 2.5F, 12.201F, 0.0F),
                rotL(0.52F, 2.5F, 11.011F, 0.401F),
                rotL(0.54F, 2.5F, 9.648F, 0.796F),
                rotL(0.56F, 2.5F, 8.132F, 1.178F),
                rotL(0.58F, 2.5F, 6.489F, 1.542F),
                rotL(0.6F, 2.5F, 4.742F, 1.881F),
                rotL(0.62F, 2.5F, 2.921F, 2.191F),
                rotL(0.64F, 2.5F, 1.054F, 2.466F),
                rotL(0.66F, 2.5F, -0.829F, 2.702F),
                rotL(0.68F, 2.5F, -2.7F, 2.895F),
                rotL(0.7F, 2.5F, -4.528F, 3.043F),
                rotL(0.72F, 2.5F, -6.284F, 3.143F),
                rotL(0.74F, 2.5F, -7.942F, 3.194F),
                rotL(0.76F, 2.5F, -9.474F, 3.194F),
                rotL(0.78F, 2.5F, -10.857F, 3.143F),
                rotL(0.8F, 2.5F, -12.069F, 3.043F),
                rotL(0.82F, 2.5F, -13.09F, 2.895F),
                rotL(0.84F, 2.5F, -13.905F, 2.702F),
                rotL(0.86F, 2.5F, -14.5F, 2.466F),
                rotL(0.88F, 2.5F, -14.867F, 2.191F),
                rotL(0.9F, 2.5F, -15.0F, 1.881F),
                rotL(0.92F, 2.5F, -14.895F, 1.542F),
                rotL(0.94F, 2.5F, -14.556F, 1.178F),
                rotL(0.96F, 2.5F, -13.988F, 0.796F),
                rotL(0.98F, 2.5F, -13.199F, 0.401F)
            ));
        }
        private static void ch_5_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 2.5F, -12.201F, 0.0F)
            ));
        }
        private static void ch_5(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(51);
            ch_5_p0(kfs);
            ch_5_p1(kfs);
            b.addAnimation("pelvis_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_6(AnimationDefinition.Builder b) {
            b.addAnimation("neck_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 13.5F, 0.0F, 0.0F),
                rotL(0.02F, 13.127F, 0.94F, 0.0F),
                rotL(0.04F, 12.777F, 1.865F, 0.0F),
                rotL(0.06F, 12.473F, 2.761F, 0.0F),
                rotL(0.08F, 12.233F, 3.613F, 0.0F),
                rotL(0.1F, 12.073F, 4.408F, 0.0F),
                rotL(0.12F, 12.003F, 5.134F, 0.0F),
                rotL(0.14F, 12.027F, 5.779F, 0.0F),
                rotL(0.16F, 12.143F, 6.332F, 0.0F),
                rotL(0.18F, 12.344F, 6.786F, 0.0F),
                rotL(0.2F, 12.618F, 7.133F, 0.0F),
                rotL(0.22F, 12.948F, 7.367F, 0.0F),
                rotL(0.24F, 13.312F, 7.485F, 0.0F),
                rotL(0.26F, 13.688F, 7.485F, 0.0F),
                rotL(0.28F, 14.052F, 7.367F, 0.0F),
                rotL(0.3F, 14.382F, 7.133F, 0.0F),
                rotL(0.32F, 14.656F, 6.786F, 0.0F),
                rotL(0.34F, 14.857F, 6.332F, 0.0F),
                rotL(0.36F, 14.973F, 5.779F, 0.0F),
                rotL(0.38F, 14.997F, 5.134F, 0.0F),
                rotL(0.4F, 14.927F, 4.408F, 0.0F),
                rotL(0.42F, 14.767F, 3.613F, 0.0F),
                rotL(0.44F, 14.527F, 2.761F, 0.0F),
                rotL(0.46F, 14.223F, 1.865F, 0.0F),
                rotL(0.48F, 13.873F, 0.94F, 0.0F),
                rotL(0.52F, 13.127F, -0.94F, 0.0F),
                rotL(0.54F, 12.777F, -1.865F, 0.0F),
                rotL(0.56F, 12.473F, -2.761F, 0.0F),
                rotL(0.58F, 12.233F, -3.613F, 0.0F),
                rotL(0.6F, 12.073F, -4.408F, 0.0F),
                rotL(0.62F, 12.003F, -5.134F, 0.0F),
                rotL(0.64F, 12.027F, -5.779F, 0.0F),
                rotL(0.66F, 12.143F, -6.332F, 0.0F),
                rotL(0.68F, 12.344F, -6.786F, 0.0F),
                rotL(0.7F, 12.618F, -7.133F, 0.0F),
                rotL(0.72F, 12.948F, -7.367F, 0.0F),
                rotL(0.74F, 13.312F, -7.485F, 0.0F),
                rotL(0.76F, 13.688F, -7.485F, 0.0F),
                rotL(0.78F, 14.052F, -7.367F, 0.0F),
                rotL(0.8F, 14.382F, -7.133F, 0.0F),
                rotL(0.82F, 14.656F, -6.786F, 0.0F),
                rotL(0.84F, 14.857F, -6.332F, 0.0F),
                rotL(0.86F, 14.973F, -5.779F, 0.0F),
                rotL(0.88F, 14.997F, -5.134F, 0.0F),
                rotL(0.9F, 14.927F, -4.408F, 0.0F),
                rotL(0.92F, 14.767F, -3.613F, 0.0F),
                rotL(0.94F, 14.527F, -2.761F, 0.0F),
                rotL(0.96F, 14.223F, -1.865F, 0.0F),
                rotL(0.98F, 13.873F, -0.94F, 0.0F),
                rotL(1.0F, 13.5F, 0.0F, 0.0F)
            ));
        }
        private static void ch_7(AnimationDefinition.Builder b) {
            b.addAnimation("head_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 11.5F, 0.0F, 0.0F),
                rotL(0.02F, 11.873F, 0.815F, 0.313F),
                rotL(0.04F, 12.223F, 1.617F, 0.622F),
                rotL(0.06F, 12.527F, 2.393F, 0.92F),
                rotL(0.08F, 12.767F, 3.131F, 1.204F),
                rotL(0.1F, 12.927F, 3.821F, 1.47F),
                rotL(0.12F, 12.997F, 4.45F, 1.711F),
                rotL(0.14F, 12.973F, 5.008F, 1.926F),
                rotL(0.16F, 12.857F, 5.488F, 2.111F),
                rotL(0.18F, 12.656F, 5.881F, 2.262F),
                rotL(0.2F, 12.382F, 6.182F, 2.378F),
                rotL(0.22F, 12.052F, 6.385F, 2.456F),
                rotL(0.24F, 11.688F, 6.487F, 2.495F),
                rotL(0.26F, 11.312F, 6.487F, 2.495F),
                rotL(0.28F, 10.948F, 6.385F, 2.456F),
                rotL(0.3F, 10.618F, 6.182F, 2.378F),
                rotL(0.32F, 10.344F, 5.881F, 2.262F),
                rotL(0.34F, 10.143F, 5.488F, 2.111F),
                rotL(0.36F, 10.027F, 5.008F, 1.926F),
                rotL(0.38F, 10.003F, 4.45F, 1.711F),
                rotL(0.4F, 10.073F, 3.821F, 1.47F),
                rotL(0.42F, 10.233F, 3.131F, 1.204F),
                rotL(0.44F, 10.473F, 2.393F, 0.92F),
                rotL(0.46F, 10.777F, 1.617F, 0.622F),
                rotL(0.48F, 11.127F, 0.815F, 0.313F),
                rotL(0.52F, 11.873F, -0.815F, -0.313F),
                rotL(0.54F, 12.223F, -1.617F, -0.622F),
                rotL(0.56F, 12.527F, -2.393F, -0.92F),
                rotL(0.58F, 12.767F, -3.131F, -1.204F),
                rotL(0.6F, 12.927F, -3.821F, -1.47F),
                rotL(0.62F, 12.997F, -4.45F, -1.711F),
                rotL(0.64F, 12.973F, -5.008F, -1.926F),
                rotL(0.66F, 12.857F, -5.488F, -2.111F),
                rotL(0.68F, 12.656F, -5.881F, -2.262F),
                rotL(0.7F, 12.382F, -6.182F, -2.378F),
                rotL(0.72F, 12.052F, -6.385F, -2.456F),
                rotL(0.74F, 11.688F, -6.487F, -2.495F),
                rotL(0.76F, 11.312F, -6.487F, -2.495F),
                rotL(0.78F, 10.948F, -6.385F, -2.456F),
                rotL(0.8F, 10.618F, -6.182F, -2.378F),
                rotL(0.82F, 10.344F, -5.881F, -2.262F),
                rotL(0.84F, 10.143F, -5.488F, -2.111F),
                rotL(0.86F, 10.027F, -5.008F, -1.926F),
                rotL(0.88F, 10.003F, -4.45F, -1.711F),
                rotL(0.9F, 10.073F, -3.821F, -1.47F),
                rotL(0.92F, 10.233F, -3.131F, -1.204F),
                rotL(0.94F, 10.473F, -2.393F, -0.92F),
                rotL(0.96F, 10.777F, -1.617F, -0.622F),
                rotL(0.98F, 11.127F, -0.815F, -0.313F),
                rotL(1.0F, 11.5F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8(AnimationDefinition.Builder b) {
            b.addAnimation("jaw_ul_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -6.25F, 0.0F, 0.0F),
                rotL(0.02F, -6.81F, 0.0F, 0.0F),
                rotL(0.04F, -7.334F, 0.0F, 0.0F),
                rotL(0.06F, -7.79F, 0.0F, 0.0F),
                rotL(0.08F, -8.15F, 0.0F, 0.0F),
                rotL(0.1F, -8.39F, 0.0F, 0.0F),
                rotL(0.12F, -8.496F, 0.0F, 0.0F),
                rotL(0.14F, -8.46F, 0.0F, 0.0F),
                rotL(0.16F, -8.286F, 0.0F, 0.0F),
                rotL(0.18F, -7.984F, 0.0F, 0.0F),
                rotL(0.2F, -7.572F, 0.0F, 0.0F),
                rotL(0.22F, -7.078F, 0.0F, 0.0F),
                rotL(0.24F, -6.532F, 0.0F, 0.0F),
                rotL(0.26F, -5.968F, 0.0F, 0.0F),
                rotL(0.28F, -5.422F, 0.0F, 0.0F),
                rotL(0.3F, -4.928F, 0.0F, 0.0F),
                rotL(0.32F, -4.516F, 0.0F, 0.0F),
                rotL(0.34F, -4.214F, 0.0F, 0.0F),
                rotL(0.36F, -4.04F, 0.0F, 0.0F),
                rotL(0.38F, -4.004F, 0.0F, 0.0F),
                rotL(0.4F, -4.11F, 0.0F, 0.0F),
                rotL(0.42F, -4.35F, 0.0F, 0.0F),
                rotL(0.44F, -4.71F, 0.0F, 0.0F),
                rotL(0.46F, -5.166F, 0.0F, 0.0F),
                rotL(0.48F, -5.69F, 0.0F, 0.0F),
                rotL(0.52F, -6.81F, 0.0F, 0.0F),
                rotL(0.54F, -7.334F, 0.0F, 0.0F),
                rotL(0.56F, -7.79F, 0.0F, 0.0F),
                rotL(0.58F, -8.15F, 0.0F, 0.0F),
                rotL(0.6F, -8.39F, 0.0F, 0.0F),
                rotL(0.62F, -8.496F, 0.0F, 0.0F),
                rotL(0.64F, -8.46F, 0.0F, 0.0F),
                rotL(0.66F, -8.286F, 0.0F, 0.0F),
                rotL(0.68F, -7.984F, 0.0F, 0.0F),
                rotL(0.7F, -7.572F, 0.0F, 0.0F),
                rotL(0.72F, -7.078F, 0.0F, 0.0F),
                rotL(0.74F, -6.532F, 0.0F, 0.0F),
                rotL(0.76F, -5.968F, 0.0F, 0.0F),
                rotL(0.78F, -5.422F, 0.0F, 0.0F),
                rotL(0.8F, -4.928F, 0.0F, 0.0F),
                rotL(0.82F, -4.516F, 0.0F, 0.0F),
                rotL(0.84F, -4.214F, 0.0F, 0.0F),
                rotL(0.86F, -4.04F, 0.0F, 0.0F),
                rotL(0.88F, -4.004F, 0.0F, 0.0F),
                rotL(0.9F, -4.11F, 0.0F, 0.0F),
                rotL(0.92F, -4.35F, 0.0F, 0.0F),
                rotL(0.94F, -4.71F, 0.0F, 0.0F),
                rotL(0.96F, -5.166F, 0.0F, 0.0F),
                rotL(0.98F, -5.69F, 0.0F, 0.0F),
                rotL(1.0F, -6.25F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9(AnimationDefinition.Builder b) {
            b.addAnimation("jaw_ur_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -6.25F, 0.0F, 0.0F),
                rotL(0.02F, -6.81F, 0.0F, 0.0F),
                rotL(0.04F, -7.334F, 0.0F, 0.0F),
                rotL(0.06F, -7.79F, 0.0F, 0.0F),
                rotL(0.08F, -8.15F, 0.0F, 0.0F),
                rotL(0.1F, -8.39F, 0.0F, 0.0F),
                rotL(0.12F, -8.496F, 0.0F, 0.0F),
                rotL(0.14F, -8.46F, 0.0F, 0.0F),
                rotL(0.16F, -8.286F, 0.0F, 0.0F),
                rotL(0.18F, -7.984F, 0.0F, 0.0F),
                rotL(0.2F, -7.572F, 0.0F, 0.0F),
                rotL(0.22F, -7.078F, 0.0F, 0.0F),
                rotL(0.24F, -6.532F, 0.0F, 0.0F),
                rotL(0.26F, -5.968F, 0.0F, 0.0F),
                rotL(0.28F, -5.422F, 0.0F, 0.0F),
                rotL(0.3F, -4.928F, 0.0F, 0.0F),
                rotL(0.32F, -4.516F, 0.0F, 0.0F),
                rotL(0.34F, -4.214F, 0.0F, 0.0F),
                rotL(0.36F, -4.04F, 0.0F, 0.0F),
                rotL(0.38F, -4.004F, 0.0F, 0.0F),
                rotL(0.4F, -4.11F, 0.0F, 0.0F),
                rotL(0.42F, -4.35F, 0.0F, 0.0F),
                rotL(0.44F, -4.71F, 0.0F, 0.0F),
                rotL(0.46F, -5.166F, 0.0F, 0.0F),
                rotL(0.48F, -5.69F, 0.0F, 0.0F),
                rotL(0.52F, -6.81F, 0.0F, 0.0F),
                rotL(0.54F, -7.334F, 0.0F, 0.0F),
                rotL(0.56F, -7.79F, 0.0F, 0.0F),
                rotL(0.58F, -8.15F, 0.0F, 0.0F),
                rotL(0.6F, -8.39F, 0.0F, 0.0F),
                rotL(0.62F, -8.496F, 0.0F, 0.0F),
                rotL(0.64F, -8.46F, 0.0F, 0.0F),
                rotL(0.66F, -8.286F, 0.0F, 0.0F),
                rotL(0.68F, -7.984F, 0.0F, 0.0F),
                rotL(0.7F, -7.572F, 0.0F, 0.0F),
                rotL(0.72F, -7.078F, 0.0F, 0.0F),
                rotL(0.74F, -6.532F, 0.0F, 0.0F),
                rotL(0.76F, -5.968F, 0.0F, 0.0F),
                rotL(0.78F, -5.422F, 0.0F, 0.0F),
                rotL(0.8F, -4.928F, 0.0F, 0.0F),
                rotL(0.82F, -4.516F, 0.0F, 0.0F),
                rotL(0.84F, -4.214F, 0.0F, 0.0F),
                rotL(0.86F, -4.04F, 0.0F, 0.0F),
                rotL(0.88F, -4.004F, 0.0F, 0.0F),
                rotL(0.9F, -4.11F, 0.0F, 0.0F),
                rotL(0.92F, -4.35F, 0.0F, 0.0F),
                rotL(0.94F, -4.71F, 0.0F, 0.0F),
                rotL(0.96F, -5.166F, 0.0F, 0.0F),
                rotL(0.98F, -5.69F, 0.0F, 0.0F),
                rotL(1.0F, -6.25F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10(AnimationDefinition.Builder b) {
            b.addAnimation("jaw_dl_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -6.25F, 0.0F, 0.0F),
                rotL(0.02F, -6.81F, 0.0F, 0.0F),
                rotL(0.04F, -7.334F, 0.0F, 0.0F),
                rotL(0.06F, -7.79F, 0.0F, 0.0F),
                rotL(0.08F, -8.15F, 0.0F, 0.0F),
                rotL(0.1F, -8.39F, 0.0F, 0.0F),
                rotL(0.12F, -8.496F, 0.0F, 0.0F),
                rotL(0.14F, -8.46F, 0.0F, 0.0F),
                rotL(0.16F, -8.286F, 0.0F, 0.0F),
                rotL(0.18F, -7.984F, 0.0F, 0.0F),
                rotL(0.2F, -7.572F, 0.0F, 0.0F),
                rotL(0.22F, -7.078F, 0.0F, 0.0F),
                rotL(0.24F, -6.532F, 0.0F, 0.0F),
                rotL(0.26F, -5.968F, 0.0F, 0.0F),
                rotL(0.28F, -5.422F, 0.0F, 0.0F),
                rotL(0.3F, -4.928F, 0.0F, 0.0F),
                rotL(0.32F, -4.516F, 0.0F, 0.0F),
                rotL(0.34F, -4.214F, 0.0F, 0.0F),
                rotL(0.36F, -4.04F, 0.0F, 0.0F),
                rotL(0.38F, -4.004F, 0.0F, 0.0F),
                rotL(0.4F, -4.11F, 0.0F, 0.0F),
                rotL(0.42F, -4.35F, 0.0F, 0.0F),
                rotL(0.44F, -4.71F, 0.0F, 0.0F),
                rotL(0.46F, -5.166F, 0.0F, 0.0F),
                rotL(0.48F, -5.69F, 0.0F, 0.0F),
                rotL(0.52F, -6.81F, 0.0F, 0.0F),
                rotL(0.54F, -7.334F, 0.0F, 0.0F),
                rotL(0.56F, -7.79F, 0.0F, 0.0F),
                rotL(0.58F, -8.15F, 0.0F, 0.0F),
                rotL(0.6F, -8.39F, 0.0F, 0.0F),
                rotL(0.62F, -8.496F, 0.0F, 0.0F),
                rotL(0.64F, -8.46F, 0.0F, 0.0F),
                rotL(0.66F, -8.286F, 0.0F, 0.0F),
                rotL(0.68F, -7.984F, 0.0F, 0.0F),
                rotL(0.7F, -7.572F, 0.0F, 0.0F),
                rotL(0.72F, -7.078F, 0.0F, 0.0F),
                rotL(0.74F, -6.532F, 0.0F, 0.0F),
                rotL(0.76F, -5.968F, 0.0F, 0.0F),
                rotL(0.78F, -5.422F, 0.0F, 0.0F),
                rotL(0.8F, -4.928F, 0.0F, 0.0F),
                rotL(0.82F, -4.516F, 0.0F, 0.0F),
                rotL(0.84F, -4.214F, 0.0F, 0.0F),
                rotL(0.86F, -4.04F, 0.0F, 0.0F),
                rotL(0.88F, -4.004F, 0.0F, 0.0F),
                rotL(0.9F, -4.11F, 0.0F, 0.0F),
                rotL(0.92F, -4.35F, 0.0F, 0.0F),
                rotL(0.94F, -4.71F, 0.0F, 0.0F),
                rotL(0.96F, -5.166F, 0.0F, 0.0F),
                rotL(0.98F, -5.69F, 0.0F, 0.0F),
                rotL(1.0F, -6.25F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11(AnimationDefinition.Builder b) {
            b.addAnimation("jaw_dr_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -6.25F, 0.0F, 0.0F),
                rotL(0.02F, -6.81F, 0.0F, 0.0F),
                rotL(0.04F, -7.334F, 0.0F, 0.0F),
                rotL(0.06F, -7.79F, 0.0F, 0.0F),
                rotL(0.08F, -8.15F, 0.0F, 0.0F),
                rotL(0.1F, -8.39F, 0.0F, 0.0F),
                rotL(0.12F, -8.496F, 0.0F, 0.0F),
                rotL(0.14F, -8.46F, 0.0F, 0.0F),
                rotL(0.16F, -8.286F, 0.0F, 0.0F),
                rotL(0.18F, -7.984F, 0.0F, 0.0F),
                rotL(0.2F, -7.572F, 0.0F, 0.0F),
                rotL(0.22F, -7.078F, 0.0F, 0.0F),
                rotL(0.24F, -6.532F, 0.0F, 0.0F),
                rotL(0.26F, -5.968F, 0.0F, 0.0F),
                rotL(0.28F, -5.422F, 0.0F, 0.0F),
                rotL(0.3F, -4.928F, 0.0F, 0.0F),
                rotL(0.32F, -4.516F, 0.0F, 0.0F),
                rotL(0.34F, -4.214F, 0.0F, 0.0F),
                rotL(0.36F, -4.04F, 0.0F, 0.0F),
                rotL(0.38F, -4.004F, 0.0F, 0.0F),
                rotL(0.4F, -4.11F, 0.0F, 0.0F),
                rotL(0.42F, -4.35F, 0.0F, 0.0F),
                rotL(0.44F, -4.71F, 0.0F, 0.0F),
                rotL(0.46F, -5.166F, 0.0F, 0.0F),
                rotL(0.48F, -5.69F, 0.0F, 0.0F),
                rotL(0.52F, -6.81F, 0.0F, 0.0F),
                rotL(0.54F, -7.334F, 0.0F, 0.0F),
                rotL(0.56F, -7.79F, 0.0F, 0.0F),
                rotL(0.58F, -8.15F, 0.0F, 0.0F),
                rotL(0.6F, -8.39F, 0.0F, 0.0F),
                rotL(0.62F, -8.496F, 0.0F, 0.0F),
                rotL(0.64F, -8.46F, 0.0F, 0.0F),
                rotL(0.66F, -8.286F, 0.0F, 0.0F),
                rotL(0.68F, -7.984F, 0.0F, 0.0F),
                rotL(0.7F, -7.572F, 0.0F, 0.0F),
                rotL(0.72F, -7.078F, 0.0F, 0.0F),
                rotL(0.74F, -6.532F, 0.0F, 0.0F),
                rotL(0.76F, -5.968F, 0.0F, 0.0F),
                rotL(0.78F, -5.422F, 0.0F, 0.0F),
                rotL(0.8F, -4.928F, 0.0F, 0.0F),
                rotL(0.82F, -4.516F, 0.0F, 0.0F),
                rotL(0.84F, -4.214F, 0.0F, 0.0F),
                rotL(0.86F, -4.04F, 0.0F, 0.0F),
                rotL(0.88F, -4.004F, 0.0F, 0.0F),
                rotL(0.9F, -4.11F, 0.0F, 0.0F),
                rotL(0.92F, -4.35F, 0.0F, 0.0F),
                rotL(0.94F, -4.71F, 0.0F, 0.0F),
                rotL(0.96F, -5.166F, 0.0F, 0.0F),
                rotL(0.98F, -5.69F, 0.0F, 0.0F),
                rotL(1.0F, -6.25F, 0.0F, 0.0F)
            ));
        }
        private static void ch_12_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -4.0F, 13.049F, 0.0F),
                rotL(0.02F, -4.0F, 12.31F, 0.0F),
                rotL(0.04F, -4.0F, 11.377F, 0.0F),
                rotL(0.06F, -4.0F, 10.265F, 0.0F),
                rotL(0.08F, -4.0F, 8.991F, 0.0F),
                rotL(0.1F, -4.0F, 7.575F, 0.0F),
                rotL(0.12F, -4.0F, 6.039F, 0.0F),
                rotL(0.14F, -4.0F, 4.409F, 0.0F),
                rotL(0.16F, -4.0F, 2.708F, 0.0F),
                rotL(0.18F, -4.0F, 0.966F, 0.0F),
                rotL(0.2F, -4.0F, -0.792F, 0.0F),
                rotL(0.22F, -4.0F, -2.538F, 0.0F),
                rotL(0.24F, -4.0F, -4.244F, 0.0F),
                rotL(0.26F, -4.0F, -5.882F, 0.0F),
                rotL(0.28F, -4.0F, -7.428F, 0.0F),
                rotL(0.3F, -4.0F, -8.857F, 0.0F),
                rotL(0.32F, -4.0F, -10.146F, 0.0F),
                rotL(0.34F, -4.0F, -11.275F, 0.0F),
                rotL(0.36F, -4.0F, -12.226F, 0.0F),
                rotL(0.38F, -4.0F, -12.985F, 0.0F),
                rotL(0.4F, -4.0F, -13.538F, 0.0F),
                rotL(0.42F, -4.0F, -13.879F, 0.0F),
                rotL(0.44F, -4.0F, -14.0F, 0.0F),
                rotL(0.46F, -4.0F, -13.9F, 0.0F),
                rotL(0.48F, -4.0F, -13.582F, 0.0F),
                rotL(0.5F, -4.0F, -13.049F, 0.0F),
                rotL(0.52F, -4.0F, -12.31F, 0.0F),
                rotL(0.54F, -4.0F, -11.377F, 0.0F),
                rotL(0.56F, -4.0F, -10.265F, 0.0F),
                rotL(0.58F, -4.0F, -8.991F, 0.0F),
                rotL(0.6F, -4.0F, -7.575F, 0.0F),
                rotL(0.62F, -4.0F, -6.039F, 0.0F),
                rotL(0.64F, -4.0F, -4.409F, 0.0F),
                rotL(0.66F, -4.0F, -2.708F, 0.0F),
                rotL(0.68F, -4.0F, -0.966F, 0.0F),
                rotL(0.7F, -4.0F, 0.792F, 0.0F),
                rotL(0.72F, -4.0F, 2.538F, 0.0F),
                rotL(0.74F, -4.0F, 4.244F, 0.0F),
                rotL(0.76F, -4.0F, 5.882F, 0.0F),
                rotL(0.78F, -4.0F, 7.428F, 0.0F),
                rotL(0.8F, -4.0F, 8.857F, 0.0F),
                rotL(0.82F, -4.0F, 10.146F, 0.0F),
                rotL(0.84F, -4.0F, 11.275F, 0.0F),
                rotL(0.86F, -4.0F, 12.226F, 0.0F),
                rotL(0.88F, -4.0F, 12.985F, 0.0F),
                rotL(0.9F, -4.0F, 13.538F, 0.0F),
                rotL(0.92F, -4.0F, 13.879F, 0.0F),
                rotL(0.94F, -4.0F, 14.0F, 0.0F),
                rotL(0.96F, -4.0F, 13.9F, 0.0F),
                rotL(0.98F, -4.0F, 13.582F, 0.0F)
            ));
        }
        private static void ch_12_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -4.0F, 13.049F, 0.0F)
            ));
        }
        private static void ch_12(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(51);
            ch_12_p0(kfs);
            ch_12_p1(kfs);
            b.addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_13_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -5.0F, 16.858F, 0.0F),
                rotL(0.02F, -5.0F, 17.0F, 0.0F),
                rotL(0.04F, -5.0F, 16.873F, 0.0F),
                rotL(0.06F, -5.0F, 16.481F, 0.0F),
                rotL(0.08F, -5.0F, 15.828F, 0.0F),
                rotL(0.1F, -5.0F, 14.926F, 0.0F),
                rotL(0.12F, -5.0F, 13.789F, 0.0F),
                rotL(0.14F, -5.0F, 12.434F, 0.0F),
                rotL(0.16F, -5.0F, 10.883F, 0.0F),
                rotL(0.18F, -5.0F, 9.16F, 0.0F),
                rotL(0.2F, -5.0F, 7.293F, 0.0F),
                rotL(0.22F, -5.0F, 5.311F, 0.0F),
                rotL(0.24F, -5.0F, 3.245F, 0.0F),
                rotL(0.26F, -5.0F, 1.127F, 0.0F),
                rotL(0.28F, -5.0F, -1.007F, 0.0F),
                rotL(0.3F, -5.0F, -3.126F, 0.0F),
                rotL(0.32F, -5.0F, -5.196F, 0.0F),
                rotL(0.34F, -5.0F, -7.184F, 0.0F),
                rotL(0.36F, -5.0F, -9.058F, 0.0F),
                rotL(0.38F, -5.0F, -10.79F, 0.0F),
                rotL(0.4F, -5.0F, -12.351F, 0.0F),
                rotL(0.42F, -5.0F, -13.718F, 0.0F),
                rotL(0.44F, -5.0F, -14.868F, 0.0F),
                rotL(0.46F, -5.0F, -15.784F, 0.0F),
                rotL(0.48F, -5.0F, -16.451F, 0.0F),
                rotL(0.5F, -5.0F, -16.858F, 0.0F),
                rotL(0.52F, -5.0F, -17.0F, 0.0F),
                rotL(0.54F, -5.0F, -16.873F, 0.0F),
                rotL(0.56F, -5.0F, -16.481F, 0.0F),
                rotL(0.58F, -5.0F, -15.828F, 0.0F),
                rotL(0.6F, -5.0F, -14.926F, 0.0F),
                rotL(0.62F, -5.0F, -13.789F, 0.0F),
                rotL(0.64F, -5.0F, -12.434F, 0.0F),
                rotL(0.66F, -5.0F, -10.883F, 0.0F),
                rotL(0.68F, -5.0F, -9.16F, 0.0F),
                rotL(0.7F, -5.0F, -7.293F, 0.0F),
                rotL(0.72F, -5.0F, -5.311F, 0.0F),
                rotL(0.74F, -5.0F, -3.245F, 0.0F),
                rotL(0.76F, -5.0F, -1.127F, 0.0F),
                rotL(0.78F, -5.0F, 1.007F, 0.0F),
                rotL(0.8F, -5.0F, 3.126F, 0.0F),
                rotL(0.82F, -5.0F, 5.196F, 0.0F),
                rotL(0.84F, -5.0F, 7.184F, 0.0F),
                rotL(0.86F, -5.0F, 9.058F, 0.0F),
                rotL(0.88F, -5.0F, 10.79F, 0.0F),
                rotL(0.9F, -5.0F, 12.351F, 0.0F),
                rotL(0.92F, -5.0F, 13.718F, 0.0F),
                rotL(0.94F, -5.0F, 14.868F, 0.0F),
                rotL(0.96F, -5.0F, 15.784F, 0.0F),
                rotL(0.98F, -5.0F, 16.451F, 0.0F)
            ));
        }
        private static void ch_13_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -5.0F, 16.858F, 0.0F)
            ));
        }
        private static void ch_13(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(51);
            ch_13_p0(kfs);
            ch_13_p1(kfs);
            b.addAnimation("tail_2_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_14_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -6.0F, 16.17F, 0.0F),
                rotL(0.02F, -6.0F, 17.518F, 0.0F),
                rotL(0.04F, -6.0F, 18.589F, 0.0F),
                rotL(0.06F, -6.0F, 19.367F, 0.0F),
                rotL(0.08F, -6.0F, 19.84F, 0.0F),
                rotL(0.1F, -6.0F, 20.0F, 0.0F),
                rotL(0.12F, -6.0F, 19.845F, 0.0F),
                rotL(0.14F, -6.0F, 19.376F, 0.0F),
                rotL(0.16F, -6.0F, 18.602F, 0.0F),
                rotL(0.18F, -6.0F, 17.535F, 0.0F),
                rotL(0.2F, -6.0F, 16.191F, 0.0F),
                rotL(0.22F, -6.0F, 14.591F, 0.0F),
                rotL(0.24F, -6.0F, 12.762F, 0.0F),
                rotL(0.26F, -6.0F, 10.732F, 0.0F),
                rotL(0.28F, -6.0F, 8.532F, 0.0F),
                rotL(0.3F, -6.0F, 6.197F, 0.0F),
                rotL(0.32F, -6.0F, 3.765F, 0.0F),
                rotL(0.34F, -6.0F, 1.274F, 0.0F),
                rotL(0.36F, -6.0F, -1.238F, 0.0F),
                rotL(0.38F, -6.0F, -3.73F, 0.0F),
                rotL(0.4F, -6.0F, -6.163F, 0.0F),
                rotL(0.42F, -6.0F, -8.5F, 0.0F),
                rotL(0.44F, -6.0F, -10.702F, 0.0F),
                rotL(0.46F, -6.0F, -12.735F, 0.0F),
                rotL(0.48F, -6.0F, -14.567F, 0.0F),
                rotL(0.5F, -6.0F, -16.17F, 0.0F),
                rotL(0.52F, -6.0F, -17.518F, 0.0F),
                rotL(0.54F, -6.0F, -18.589F, 0.0F),
                rotL(0.56F, -6.0F, -19.367F, 0.0F),
                rotL(0.58F, -6.0F, -19.84F, 0.0F),
                rotL(0.6F, -6.0F, -20.0F, 0.0F),
                rotL(0.62F, -6.0F, -19.845F, 0.0F),
                rotL(0.64F, -6.0F, -19.376F, 0.0F),
                rotL(0.66F, -6.0F, -18.602F, 0.0F),
                rotL(0.68F, -6.0F, -17.535F, 0.0F),
                rotL(0.7F, -6.0F, -16.191F, 0.0F),
                rotL(0.72F, -6.0F, -14.591F, 0.0F),
                rotL(0.74F, -6.0F, -12.762F, 0.0F),
                rotL(0.76F, -6.0F, -10.732F, 0.0F),
                rotL(0.78F, -6.0F, -8.532F, 0.0F),
                rotL(0.8F, -6.0F, -6.197F, 0.0F),
                rotL(0.82F, -6.0F, -3.765F, 0.0F),
                rotL(0.84F, -6.0F, -1.274F, 0.0F),
                rotL(0.86F, -6.0F, 1.238F, 0.0F),
                rotL(0.88F, -6.0F, 3.73F, 0.0F),
                rotL(0.9F, -6.0F, 6.163F, 0.0F),
                rotL(0.92F, -6.0F, 8.5F, 0.0F),
                rotL(0.94F, -6.0F, 10.702F, 0.0F),
                rotL(0.96F, -6.0F, 12.735F, 0.0F),
                rotL(0.98F, -6.0F, 14.567F, 0.0F)
            ));
        }
        private static void ch_14_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -6.0F, 16.17F, 0.0F)
            ));
        }
        private static void ch_14(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(51);
            ch_14_p0(kfs);
            ch_14_p1(kfs);
            b.addAnimation("tail_3_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_15_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -7.0F, 9.83F, 0.0F),
                rotL(0.02F, -7.0F, 12.358F, 0.0F),
                rotL(0.04F, -7.0F, 14.692F, 0.0F),
                rotL(0.06F, -7.0F, 16.794F, 0.0F),
                rotL(0.08F, -7.0F, 18.631F, 0.0F),
                rotL(0.1F, -7.0F, 20.175F, 0.0F),
                rotL(0.12F, -7.0F, 21.4F, 0.0F),
                rotL(0.14F, -7.0F, 22.288F, 0.0F),
                rotL(0.16F, -7.0F, 22.824F, 0.0F),
                rotL(0.18F, -7.0F, 23.0F, 0.0F),
                rotL(0.2F, -7.0F, 22.814F, 0.0F),
                rotL(0.22F, -7.0F, 22.267F, 0.0F),
                rotL(0.24F, -7.0F, 21.37F, 0.0F),
                rotL(0.26F, -7.0F, 20.135F, 0.0F),
                rotL(0.28F, -7.0F, 18.583F, 0.0F),
                rotL(0.3F, -7.0F, 16.738F, 0.0F),
                rotL(0.32F, -7.0F, 14.629F, 0.0F),
                rotL(0.34F, -7.0F, 12.29F, 0.0F),
                rotL(0.36F, -7.0F, 9.756F, 0.0F),
                rotL(0.38F, -7.0F, 7.069F, 0.0F),
                rotL(0.4F, -7.0F, 4.27F, 0.0F),
                rotL(0.42F, -7.0F, 1.404F, 0.0F),
                rotL(0.44F, -7.0F, -1.485F, 0.0F),
                rotL(0.46F, -7.0F, -4.35F, 0.0F),
                rotL(0.48F, -7.0F, -7.146F, 0.0F),
                rotL(0.5F, -7.0F, -9.83F, 0.0F),
                rotL(0.52F, -7.0F, -12.358F, 0.0F),
                rotL(0.54F, -7.0F, -14.692F, 0.0F),
                rotL(0.56F, -7.0F, -16.794F, 0.0F),
                rotL(0.58F, -7.0F, -18.631F, 0.0F),
                rotL(0.6F, -7.0F, -20.175F, 0.0F),
                rotL(0.62F, -7.0F, -21.4F, 0.0F),
                rotL(0.64F, -7.0F, -22.288F, 0.0F),
                rotL(0.66F, -7.0F, -22.824F, 0.0F),
                rotL(0.68F, -7.0F, -23.0F, 0.0F),
                rotL(0.7F, -7.0F, -22.814F, 0.0F),
                rotL(0.72F, -7.0F, -22.267F, 0.0F),
                rotL(0.74F, -7.0F, -21.37F, 0.0F),
                rotL(0.76F, -7.0F, -20.135F, 0.0F),
                rotL(0.78F, -7.0F, -18.583F, 0.0F),
                rotL(0.8F, -7.0F, -16.738F, 0.0F),
                rotL(0.82F, -7.0F, -14.629F, 0.0F),
                rotL(0.84F, -7.0F, -12.29F, 0.0F),
                rotL(0.86F, -7.0F, -9.756F, 0.0F),
                rotL(0.88F, -7.0F, -7.069F, 0.0F),
                rotL(0.9F, -7.0F, -4.27F, 0.0F),
                rotL(0.92F, -7.0F, -1.404F, 0.0F),
                rotL(0.94F, -7.0F, 1.485F, 0.0F),
                rotL(0.96F, -7.0F, 4.35F, 0.0F),
                rotL(0.98F, -7.0F, 7.146F, 0.0F)
            ));
        }
        private static void ch_15_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -7.0F, 9.83F, 0.0F)
            ));
        }
        private static void ch_15(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(51);
            ch_15_p0(kfs);
            ch_15_p1(kfs);
            b.addAnimation("tail_4_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_16_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -5.0F, -1.518F, 0.0F),
                rotL(0.02F, -5.0F, 1.747F, 0.0F),
                rotL(0.04F, -5.0F, 4.985F, 0.0F),
                rotL(0.06F, -5.0F, 8.144F, 0.0F),
                rotL(0.08F, -5.0F, 11.174F, 0.0F),
                rotL(0.1F, -5.0F, 14.028F, 0.0F),
                rotL(0.12F, -5.0F, 16.662F, 0.0F),
                rotL(0.14F, -5.0F, 19.032F, 0.0F),
                rotL(0.16F, -5.0F, 21.102F, 0.0F),
                rotL(0.18F, -5.0F, 22.839F, 0.0F),
                rotL(0.2F, -5.0F, 24.216F, 0.0F),
                rotL(0.22F, -5.0F, 25.212F, 0.0F),
                rotL(0.24F, -5.0F, 25.809F, 0.0F),
                rotL(0.26F, -5.0F, 26.0F, 0.0F),
                rotL(0.28F, -5.0F, 25.78F, 0.0F),
                rotL(0.3F, -5.0F, 25.154F, 0.0F),
                rotL(0.32F, -5.0F, 24.132F, 0.0F),
                rotL(0.34F, -5.0F, 22.728F, 0.0F),
                rotL(0.36F, -5.0F, 20.967F, 0.0F),
                rotL(0.38F, -5.0F, 18.874F, 0.0F),
                rotL(0.4F, -5.0F, 16.484F, 0.0F),
                rotL(0.42F, -5.0F, 13.834F, 0.0F),
                rotL(0.44F, -5.0F, 10.966F, 0.0F),
                rotL(0.46F, -5.0F, 7.925F, 0.0F),
                rotL(0.48F, -5.0F, 4.759F, 0.0F),
                rotL(0.5F, -5.0F, 1.518F, 0.0F),
                rotL(0.52F, -5.0F, -1.747F, 0.0F),
                rotL(0.54F, -5.0F, -4.985F, 0.0F),
                rotL(0.56F, -5.0F, -8.144F, 0.0F),
                rotL(0.58F, -5.0F, -11.174F, 0.0F),
                rotL(0.6F, -5.0F, -14.028F, 0.0F),
                rotL(0.62F, -5.0F, -16.662F, 0.0F),
                rotL(0.64F, -5.0F, -19.032F, 0.0F),
                rotL(0.66F, -5.0F, -21.102F, 0.0F),
                rotL(0.68F, -5.0F, -22.839F, 0.0F),
                rotL(0.7F, -5.0F, -24.216F, 0.0F),
                rotL(0.72F, -5.0F, -25.212F, 0.0F),
                rotL(0.74F, -5.0F, -25.809F, 0.0F),
                rotL(0.76F, -5.0F, -26.0F, 0.0F),
                rotL(0.78F, -5.0F, -25.78F, 0.0F),
                rotL(0.8F, -5.0F, -25.154F, 0.0F),
                rotL(0.82F, -5.0F, -24.132F, 0.0F),
                rotL(0.84F, -5.0F, -22.728F, 0.0F),
                rotL(0.86F, -5.0F, -20.967F, 0.0F),
                rotL(0.88F, -5.0F, -18.874F, 0.0F),
                rotL(0.9F, -5.0F, -16.484F, 0.0F),
                rotL(0.92F, -5.0F, -13.834F, 0.0F),
                rotL(0.94F, -5.0F, -10.966F, 0.0F),
                rotL(0.96F, -5.0F, -7.925F, 0.0F),
                rotL(0.98F, -5.0F, -4.759F, 0.0F)
            ));
        }
        private static void ch_16_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -5.0F, -1.518F, 0.0F)
            ));
        }
        private static void ch_16(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(51);
            ch_16_p0(kfs);
            ch_16_p1(kfs);
            b.addAnimation("tail_5_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_17_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 20.0F, 2.0F, -5.0F),
                rotL(0.02F, 19.803F, 2.055F, -5.373F),
                rotL(0.04F, 19.215F, 2.22F, -5.878F),
                rotL(0.06F, 18.244F, 2.492F, -6.434F),
                rotL(0.08F, 16.908F, 2.866F, -7.007F),
                rotL(0.1F, 15.225F, 3.337F, -7.573F),
                rotL(0.12F, 13.224F, 3.897F, -8.113F),
                rotL(0.14F, 10.936F, 4.538F, -8.61F),
                rotL(0.16F, 8.396F, 5.249F, -9.047F),
                rotL(0.18F, 5.644F, 6.019F, -9.412F),
                rotL(0.2F, 2.725F, 6.837F, -9.696F),
                rotL(0.22F, -0.316F, 7.688F, -9.889F),
                rotL(0.24F, -3.43F, 8.56F, -9.988F),
                rotL(0.26F, -6.57F, 9.44F, -9.988F),
                rotL(0.28F, -9.684F, 10.312F, -9.889F),
                rotL(0.3F, -12.725F, 11.163F, -9.696F),
                rotL(0.32F, -15.645F, 11.98F, -9.412F),
                rotL(0.34F, -18.396F, 12.751F, -9.047F),
                rotL(0.36F, -20.936F, 13.462F, -8.61F),
                rotL(0.38F, -23.224F, 14.103F, -8.113F),
                rotL(0.4F, -25.225F, 14.663F, -7.573F),
                rotL(0.42F, -26.908F, 15.134F, -7.007F),
                rotL(0.44F, -28.244F, 15.508F, -6.434F),
                rotL(0.46F, -29.215F, 15.78F, -5.878F),
                rotL(0.48F, -29.803F, 15.945F, -5.373F),
                rotL(0.5F, -30.0F, 16.0F, -5.0F),
                rotL(0.52F, -29.803F, 15.945F, -5.0F),
                rotL(0.54F, -29.215F, 15.78F, -5.0F),
                rotL(0.56F, -28.244F, 15.508F, -5.0F),
                rotL(0.58F, -26.908F, 15.134F, -5.0F),
                rotL(0.6F, -25.225F, 14.663F, -5.0F),
                rotL(0.62F, -23.224F, 14.103F, -5.0F),
                rotL(0.64F, -20.936F, 13.462F, -5.0F),
                rotL(0.66F, -18.396F, 12.751F, -5.0F),
                rotL(0.68F, -15.645F, 11.98F, -5.0F),
                rotL(0.7F, -12.725F, 11.163F, -5.0F),
                rotL(0.72F, -9.684F, 10.312F, -5.0F),
                rotL(0.74F, -6.57F, 9.44F, -5.0F),
                rotL(0.76F, -3.43F, 8.56F, -5.0F),
                rotL(0.78F, -0.316F, 7.688F, -5.0F),
                rotL(0.8F, 2.725F, 6.837F, -5.0F),
                rotL(0.82F, 5.644F, 6.019F, -5.0F),
                rotL(0.84F, 8.396F, 5.249F, -5.0F),
                rotL(0.86F, 10.936F, 4.538F, -5.0F),
                rotL(0.88F, 13.224F, 3.897F, -5.0F),
                rotL(0.9F, 15.225F, 3.337F, -5.0F),
                rotL(0.92F, 16.908F, 2.866F, -5.0F),
                rotL(0.94F, 18.244F, 2.492F, -5.0F),
                rotL(0.96F, 19.215F, 2.22F, -5.0F),
                rotL(0.98F, 19.803F, 2.055F, -5.0F)
            ));
        }
        private static void ch_17_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 20.0F, 2.0F, -5.0F)
            ));
        }
        private static void ch_17(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(51);
            ch_17_p0(kfs);
            ch_17_p1(kfs);
            b.addAnimation("leg_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_18(AnimationDefinition.Builder b) {
            b.addAnimation("shin_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 4.0F, 0.0F, 0.0F),
                rotL(0.02F, 2.359F, 0.0F, 0.0F),
                rotL(0.04F, 0.136F, 0.0F, 0.0F),
                rotL(0.06F, -2.308F, 0.0F, 0.0F),
                rotL(0.08F, -4.83F, 0.0F, 0.0F),
                rotL(0.1F, -7.323F, 0.0F, 0.0F),
                rotL(0.12F, -9.699F, 0.0F, 0.0F),
                rotL(0.14F, -11.882F, 0.0F, 0.0F),
                rotL(0.16F, -13.806F, 0.0F, 0.0F),
                rotL(0.18F, -15.415F, 0.0F, 0.0F),
                rotL(0.2F, -16.662F, 0.0F, 0.0F),
                rotL(0.22F, -17.514F, 0.0F, 0.0F),
                rotL(0.24F, -17.946F, 0.0F, 0.0F),
                rotL(0.26F, -17.946F, 0.0F, 0.0F),
                rotL(0.28F, -17.514F, 0.0F, 0.0F),
                rotL(0.3F, -16.662F, 0.0F, 0.0F),
                rotL(0.32F, -15.415F, 0.0F, 0.0F),
                rotL(0.34F, -13.806F, 0.0F, 0.0F),
                rotL(0.36F, -11.882F, 0.0F, 0.0F),
                rotL(0.38F, -9.699F, 0.0F, 0.0F),
                rotL(0.4F, -7.323F, 0.0F, 0.0F),
                rotL(0.42F, -4.83F, 0.0F, 0.0F),
                rotL(0.44F, -2.308F, 0.0F, 0.0F),
                rotL(0.46F, 0.136F, 0.0F, 0.0F),
                rotL(0.48F, 2.359F, 0.0F, 0.0F),
                rotL(0.5F, 4.0F, 0.0F, 0.0F),
                rotL(1.0F, 4.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_19(AnimationDefinition.Builder b) {
            b.addAnimation("paw_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -16.0F, 0.0F, 5.0F),
                rotL(0.02F, -16.439F, 0.0F, 5.0F),
                rotL(0.04F, -16.777F, 0.0F, 5.0F),
                rotL(0.06F, -16.89F, 0.0F, 5.0F),
                rotL(0.08F, -16.737F, 0.0F, 5.0F),
                rotL(0.1F, -16.298F, 0.0F, 5.0F),
                rotL(0.12F, -15.561F, 0.0F, 5.0F),
                rotL(0.14F, -14.524F, 0.0F, 5.0F),
                rotL(0.16F, -13.191F, 0.0F, 5.0F),
                rotL(0.18F, -11.575F, 0.0F, 5.0F),
                rotL(0.2F, -9.694F, 0.0F, 5.0F),
                rotL(0.22F, -7.571F, 0.0F, 5.0F),
                rotL(0.24F, -5.236F, 0.0F, 5.0F),
                rotL(0.26F, -2.724F, 0.0F, 5.0F),
                rotL(0.28F, -0.076F, 0.0F, 5.0F),
                rotL(0.3F, 2.667F, 0.0F, 5.0F),
                rotL(0.34F, 8.242F, 0.0F, 5.0F),
                rotL(0.36F, 10.973F, 0.0F, 5.0F),
                rotL(0.38F, 13.598F, 0.0F, 5.0F),
                rotL(0.4F, 16.063F, 0.0F, 5.0F),
                rotL(0.42F, 18.315F, 0.0F, 5.0F),
                rotL(0.44F, 20.302F, 0.0F, 5.0F),
                rotL(0.46F, 21.967F, 0.0F, 5.0F),
                rotL(0.48F, 23.246F, 0.0F, 5.0F),
                rotL(0.5F, 24.0F, 0.0F, 5.0F),
                rotL(0.52F, 23.842F, 0.0F, 5.0F),
                rotL(0.54F, 23.372F, 0.0F, 5.0F),
                rotL(0.56F, 22.596F, 0.0F, 5.0F),
                rotL(0.58F, 21.526F, 0.0F, 5.0F),
                rotL(0.6F, 20.18F, 0.0F, 5.0F),
                rotL(0.62F, 18.579F, 0.0F, 5.0F),
                rotL(0.64F, 16.748F, 0.0F, 5.0F),
                rotL(0.66F, 14.716F, 0.0F, 5.0F),
                rotL(0.68F, 12.516F, 0.0F, 5.0F),
                rotL(0.7F, 10.18F, 0.0F, 5.0F),
                rotL(0.72F, 7.748F, 0.0F, 5.0F),
                rotL(0.74F, 5.256F, 0.0F, 5.0F),
                rotL(0.76F, 2.744F, 0.0F, 5.0F),
                rotL(0.78F, 0.252F, 0.0F, 5.0F),
                rotL(0.8F, -2.18F, 0.0F, 5.0F),
                rotL(0.82F, -4.516F, 0.0F, 5.0F),
                rotL(0.84F, -6.716F, 0.0F, 5.0F),
                rotL(0.86F, -8.748F, 0.0F, 5.0F),
                rotL(0.88F, -10.579F, 0.0F, 5.0F),
                rotL(0.9F, -12.18F, 0.0F, 5.0F),
                rotL(0.92F, -13.526F, 0.0F, 5.0F),
                rotL(0.94F, -14.595F, 0.0F, 5.0F),
                rotL(0.96F, -15.372F, 0.0F, 5.0F),
                rotL(0.98F, -15.842F, 0.0F, 5.0F),
                rotL(1.0F, -16.0F, 0.0F, 5.0F)
            ));
        }
        private static void ch_20_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -30.0F, -16.0F, 5.0F),
                rotL(0.02F, -29.803F, -15.945F, 5.0F),
                rotL(0.04F, -29.215F, -15.78F, 5.0F),
                rotL(0.06F, -28.244F, -15.508F, 5.0F),
                rotL(0.08F, -26.908F, -15.134F, 5.0F),
                rotL(0.1F, -25.225F, -14.663F, 5.0F),
                rotL(0.12F, -23.224F, -14.103F, 5.0F),
                rotL(0.14F, -20.936F, -13.462F, 5.0F),
                rotL(0.16F, -18.396F, -12.751F, 5.0F),
                rotL(0.18F, -15.645F, -11.98F, 5.0F),
                rotL(0.2F, -12.725F, -11.163F, 5.0F),
                rotL(0.22F, -9.684F, -10.312F, 5.0F),
                rotL(0.24F, -6.57F, -9.44F, 5.0F),
                rotL(0.26F, -3.43F, -8.56F, 5.0F),
                rotL(0.28F, -0.316F, -7.688F, 5.0F),
                rotL(0.3F, 2.725F, -6.837F, 5.0F),
                rotL(0.32F, 5.644F, -6.019F, 5.0F),
                rotL(0.34F, 8.396F, -5.249F, 5.0F),
                rotL(0.36F, 10.936F, -4.538F, 5.0F),
                rotL(0.38F, 13.224F, -3.897F, 5.0F),
                rotL(0.4F, 15.225F, -3.337F, 5.0F),
                rotL(0.42F, 16.908F, -2.866F, 5.0F),
                rotL(0.44F, 18.244F, -2.492F, 5.0F),
                rotL(0.46F, 19.215F, -2.22F, 5.0F),
                rotL(0.48F, 19.803F, -2.055F, 5.0F),
                rotL(0.5F, 20.0F, -2.0F, 5.0F),
                rotL(0.52F, 19.803F, -2.055F, 5.373F),
                rotL(0.54F, 19.215F, -2.22F, 5.878F),
                rotL(0.56F, 18.244F, -2.492F, 6.434F),
                rotL(0.58F, 16.908F, -2.866F, 7.007F),
                rotL(0.6F, 15.225F, -3.337F, 7.573F),
                rotL(0.62F, 13.224F, -3.897F, 8.113F),
                rotL(0.64F, 10.936F, -4.538F, 8.61F),
                rotL(0.66F, 8.396F, -5.249F, 9.047F),
                rotL(0.68F, 5.644F, -6.019F, 9.412F),
                rotL(0.7F, 2.725F, -6.837F, 9.696F),
                rotL(0.72F, -0.316F, -7.688F, 9.889F),
                rotL(0.74F, -3.43F, -8.56F, 9.988F),
                rotL(0.76F, -6.57F, -9.44F, 9.988F),
                rotL(0.78F, -9.684F, -10.312F, 9.889F),
                rotL(0.8F, -12.725F, -11.163F, 9.696F),
                rotL(0.82F, -15.645F, -11.98F, 9.412F),
                rotL(0.84F, -18.396F, -12.751F, 9.047F),
                rotL(0.86F, -20.936F, -13.462F, 8.61F),
                rotL(0.88F, -23.224F, -14.103F, 8.113F),
                rotL(0.9F, -25.225F, -14.663F, 7.573F),
                rotL(0.92F, -26.908F, -15.134F, 7.007F),
                rotL(0.94F, -28.244F, -15.508F, 6.434F),
                rotL(0.96F, -29.215F, -15.78F, 5.878F),
                rotL(0.98F, -29.803F, -15.945F, 5.373F)
            ));
        }
        private static void ch_20_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -30.0F, -16.0F, 5.0F)
            ));
        }
        private static void ch_20(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(51);
            ch_20_p0(kfs);
            ch_20_p1(kfs);
            b.addAnimation("leg_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_21(AnimationDefinition.Builder b) {
            b.addAnimation("shin_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 4.0F, 0.0F, 0.0F),
                rotL(0.5F, 4.0F, 0.0F, 0.0F),
                rotL(0.52F, 2.359F, 0.0F, 0.0F),
                rotL(0.54F, 0.136F, 0.0F, 0.0F),
                rotL(0.56F, -2.308F, 0.0F, 0.0F),
                rotL(0.58F, -4.83F, 0.0F, 0.0F),
                rotL(0.6F, -7.323F, 0.0F, 0.0F),
                rotL(0.62F, -9.699F, 0.0F, 0.0F),
                rotL(0.64F, -11.882F, 0.0F, 0.0F),
                rotL(0.66F, -13.806F, 0.0F, 0.0F),
                rotL(0.68F, -15.415F, 0.0F, 0.0F),
                rotL(0.7F, -16.662F, 0.0F, 0.0F),
                rotL(0.72F, -17.514F, 0.0F, 0.0F),
                rotL(0.74F, -17.946F, 0.0F, 0.0F),
                rotL(0.76F, -17.946F, 0.0F, 0.0F),
                rotL(0.78F, -17.514F, 0.0F, 0.0F),
                rotL(0.8F, -16.662F, 0.0F, 0.0F),
                rotL(0.82F, -15.415F, 0.0F, 0.0F),
                rotL(0.84F, -13.806F, 0.0F, 0.0F),
                rotL(0.86F, -11.882F, 0.0F, 0.0F),
                rotL(0.88F, -9.699F, 0.0F, 0.0F),
                rotL(0.9F, -7.323F, 0.0F, 0.0F),
                rotL(0.92F, -4.83F, 0.0F, 0.0F),
                rotL(0.94F, -2.308F, 0.0F, 0.0F),
                rotL(0.96F, 0.136F, 0.0F, 0.0F),
                rotL(0.98F, 2.359F, 0.0F, 0.0F),
                rotL(1.0F, 4.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_22(AnimationDefinition.Builder b) {
            b.addAnimation("paw_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 24.0F, 0.0F, -5.0F),
                rotL(0.02F, 23.842F, 0.0F, -5.0F),
                rotL(0.04F, 23.372F, 0.0F, -5.0F),
                rotL(0.06F, 22.596F, 0.0F, -5.0F),
                rotL(0.08F, 21.526F, 0.0F, -5.0F),
                rotL(0.1F, 20.18F, 0.0F, -5.0F),
                rotL(0.12F, 18.579F, 0.0F, -5.0F),
                rotL(0.14F, 16.748F, 0.0F, -5.0F),
                rotL(0.16F, 14.716F, 0.0F, -5.0F),
                rotL(0.18F, 12.516F, 0.0F, -5.0F),
                rotL(0.2F, 10.18F, 0.0F, -5.0F),
                rotL(0.22F, 7.748F, 0.0F, -5.0F),
                rotL(0.24F, 5.256F, 0.0F, -5.0F),
                rotL(0.26F, 2.744F, 0.0F, -5.0F),
                rotL(0.28F, 0.252F, 0.0F, -5.0F),
                rotL(0.3F, -2.18F, 0.0F, -5.0F),
                rotL(0.32F, -4.516F, 0.0F, -5.0F),
                rotL(0.34F, -6.716F, 0.0F, -5.0F),
                rotL(0.36F, -8.748F, 0.0F, -5.0F),
                rotL(0.38F, -10.579F, 0.0F, -5.0F),
                rotL(0.4F, -12.18F, 0.0F, -5.0F),
                rotL(0.42F, -13.526F, 0.0F, -5.0F),
                rotL(0.44F, -14.595F, 0.0F, -5.0F),
                rotL(0.46F, -15.372F, 0.0F, -5.0F),
                rotL(0.48F, -15.842F, 0.0F, -5.0F),
                rotL(0.5F, -16.0F, 0.0F, -5.0F),
                rotL(0.52F, -16.439F, 0.0F, -5.0F),
                rotL(0.54F, -16.777F, 0.0F, -5.0F),
                rotL(0.56F, -16.89F, 0.0F, -5.0F),
                rotL(0.58F, -16.737F, 0.0F, -5.0F),
                rotL(0.6F, -16.298F, 0.0F, -5.0F),
                rotL(0.62F, -15.561F, 0.0F, -5.0F),
                rotL(0.64F, -14.524F, 0.0F, -5.0F),
                rotL(0.66F, -13.191F, 0.0F, -5.0F),
                rotL(0.68F, -11.575F, 0.0F, -5.0F),
                rotL(0.7F, -9.694F, 0.0F, -5.0F),
                rotL(0.72F, -7.571F, 0.0F, -5.0F),
                rotL(0.74F, -5.236F, 0.0F, -5.0F),
                rotL(0.76F, -2.724F, 0.0F, -5.0F),
                rotL(0.78F, -0.076F, 0.0F, -5.0F),
                rotL(0.8F, 2.667F, 0.0F, -5.0F),
                rotL(0.84F, 8.242F, 0.0F, -5.0F),
                rotL(0.86F, 10.973F, 0.0F, -5.0F),
                rotL(0.88F, 13.598F, 0.0F, -5.0F),
                rotL(0.9F, 16.063F, 0.0F, -5.0F),
                rotL(0.92F, 18.315F, 0.0F, -5.0F),
                rotL(0.94F, 20.302F, 0.0F, -5.0F),
                rotL(0.96F, 21.967F, 0.0F, -5.0F),
                rotL(0.98F, 23.246F, 0.0F, -5.0F),
                rotL(1.0F, 24.0F, 0.0F, -5.0F)
            ));
        }
        private static void ch_23_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -21.0F, -3.0F, -5.0F),
                rotL(0.02F, -20.819F, -3.047F, -5.0F),
                rotL(0.04F, -20.277F, -3.188F, -5.0F),
                rotL(0.06F, -19.385F, -3.421F, -5.0F),
                rotL(0.08F, -18.155F, -3.742F, -5.0F),
                rotL(0.1F, -16.607F, -4.146F, -5.0F),
                rotL(0.12F, -14.766F, -4.626F, -5.0F),
                rotL(0.14F, -12.661F, -5.176F, -5.0F),
                rotL(0.16F, -10.324F, -5.785F, -5.0F),
                rotL(0.18F, -7.793F, -6.445F, -5.0F),
                rotL(0.2F, -5.107F, -7.146F, -5.0F),
                rotL(0.22F, -2.31F, -7.876F, -5.0F),
                rotL(0.24F, 0.556F, -8.623F, -5.0F),
                rotL(0.26F, 3.444F, -9.377F, -5.0F),
                rotL(0.28F, 6.31F, -10.124F, -5.0F),
                rotL(0.3F, 9.107F, -10.854F, -5.0F),
                rotL(0.32F, 11.793F, -11.555F, -5.0F),
                rotL(0.34F, 14.324F, -12.215F, -5.0F),
                rotL(0.36F, 16.661F, -12.825F, -5.0F),
                rotL(0.38F, 18.766F, -13.374F, -5.0F),
                rotL(0.4F, 20.607F, -13.854F, -5.0F),
                rotL(0.42F, 22.155F, -14.258F, -5.0F),
                rotL(0.44F, 23.385F, -14.579F, -5.0F),
                rotL(0.46F, 24.277F, -14.812F, -5.0F),
                rotL(0.48F, 24.819F, -14.953F, -5.0F),
                rotL(0.5F, 25.0F, -15.0F, -5.0F),
                rotL(0.52F, 24.819F, -14.953F, -5.298F),
                rotL(0.54F, 24.277F, -14.812F, -5.702F),
                rotL(0.56F, 23.385F, -14.579F, -6.147F),
                rotL(0.58F, 22.155F, -14.258F, -6.605F),
                rotL(0.6F, 20.607F, -13.854F, -7.059F),
                rotL(0.62F, 18.766F, -13.374F, -7.491F),
                rotL(0.64F, 16.661F, -12.825F, -7.888F),
                rotL(0.66F, 14.324F, -12.215F, -8.237F),
                rotL(0.68F, 11.793F, -11.555F, -8.53F),
                rotL(0.7F, 9.107F, -10.854F, -8.757F),
                rotL(0.72F, 6.31F, -10.124F, -8.912F),
                rotL(0.74F, 3.444F, -9.377F, -8.99F),
                rotL(0.76F, 0.556F, -8.623F, -8.99F),
                rotL(0.78F, -2.31F, -7.876F, -8.912F),
                rotL(0.8F, -5.107F, -7.146F, -8.757F),
                rotL(0.82F, -7.793F, -6.445F, -8.53F),
                rotL(0.84F, -10.324F, -5.785F, -8.237F),
                rotL(0.86F, -12.661F, -5.176F, -7.888F),
                rotL(0.88F, -14.766F, -4.626F, -7.491F),
                rotL(0.9F, -16.607F, -4.146F, -7.059F),
                rotL(0.92F, -18.155F, -3.742F, -6.605F),
                rotL(0.94F, -19.385F, -3.421F, -6.147F),
                rotL(0.96F, -20.277F, -3.188F, -5.702F),
                rotL(0.98F, -20.819F, -3.047F, -5.298F)
            ));
        }
        private static void ch_23_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -21.0F, -3.0F, -5.0F)
            ));
        }
        private static void ch_23(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(51);
            ch_23_p0(kfs);
            ch_23_p1(kfs);
            b.addAnimation("leg_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_24(AnimationDefinition.Builder b) {
            b.addAnimation("shin_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -6.0F, 0.0F, 0.0F),
                rotL(0.5F, -6.0F, 0.0F, 0.0F),
                rotL(0.52F, -4.359F, 0.0F, 0.0F),
                rotL(0.54F, -2.136F, 0.0F, 0.0F),
                rotL(0.56F, 0.308F, 0.0F, 0.0F),
                rotL(0.58F, 2.83F, 0.0F, 0.0F),
                rotL(0.6F, 5.323F, 0.0F, 0.0F),
                rotL(0.62F, 7.699F, 0.0F, 0.0F),
                rotL(0.64F, 9.882F, 0.0F, 0.0F),
                rotL(0.66F, 11.806F, 0.0F, 0.0F),
                rotL(0.68F, 13.415F, 0.0F, 0.0F),
                rotL(0.7F, 14.662F, 0.0F, 0.0F),
                rotL(0.72F, 15.514F, 0.0F, 0.0F),
                rotL(0.74F, 15.946F, 0.0F, 0.0F),
                rotL(0.76F, 15.946F, 0.0F, 0.0F),
                rotL(0.78F, 15.514F, 0.0F, 0.0F),
                rotL(0.8F, 14.662F, 0.0F, 0.0F),
                rotL(0.82F, 13.415F, 0.0F, 0.0F),
                rotL(0.84F, 11.806F, 0.0F, 0.0F),
                rotL(0.86F, 9.882F, 0.0F, 0.0F),
                rotL(0.88F, 7.699F, 0.0F, 0.0F),
                rotL(0.9F, 5.323F, 0.0F, 0.0F),
                rotL(0.92F, 2.83F, 0.0F, 0.0F),
                rotL(0.94F, 0.308F, 0.0F, 0.0F),
                rotL(0.96F, -2.136F, 0.0F, 0.0F),
                rotL(0.98F, -4.359F, 0.0F, 0.0F),
                rotL(1.0F, -6.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_25_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 16.0F, 0.0F, 5.0F),
                rotL(0.02F, 15.858F, 0.0F, 5.0F),
                rotL(0.04F, 15.434F, 0.0F, 5.0F),
                rotL(0.06F, 14.736F, 0.0F, 5.0F),
                rotL(0.08F, 13.774F, 0.0F, 5.0F),
                rotL(0.1F, 12.562F, 0.0F, 5.0F),
                rotL(0.12F, 11.121F, 0.0F, 5.0F),
                rotL(0.14F, 9.474F, 0.0F, 5.0F),
                rotL(0.16F, 7.645F, 0.0F, 5.0F),
                rotL(0.18F, 5.664F, 0.0F, 5.0F),
                rotL(0.2F, 3.562F, 0.0F, 5.0F),
                rotL(0.22F, 1.373F, 0.0F, 5.0F),
                rotL(0.24F, -0.87F, 0.0F, 5.0F),
                rotL(0.26F, -3.13F, 0.0F, 5.0F),
                rotL(0.28F, -5.373F, 0.0F, 5.0F),
                rotL(0.3F, -7.562F, 0.0F, 5.0F),
                rotL(0.32F, -9.664F, 0.0F, 5.0F),
                rotL(0.34F, -11.645F, 0.0F, 5.0F),
                rotL(0.36F, -13.474F, 0.0F, 5.0F),
                rotL(0.38F, -15.121F, 0.0F, 5.0F),
                rotL(0.4F, -16.562F, 0.0F, 5.0F),
                rotL(0.42F, -17.773F, 0.0F, 5.0F),
                rotL(0.44F, -18.736F, 0.0F, 5.0F),
                rotL(0.46F, -19.434F, 0.0F, 5.0F),
                rotL(0.48F, -19.858F, 0.0F, 5.0F),
                rotL(0.5F, -20.0F, 0.0F, 5.0F),
                rotL(0.52F, -19.262F, 0.0F, 5.0F),
                rotL(0.54F, -18.029F, 0.0F, 5.0F),
                rotL(0.56F, -16.442F, 0.0F, 5.0F),
                rotL(0.58F, -14.563F, 0.0F, 5.0F),
                rotL(0.6F, -12.445F, 0.0F, 5.0F),
                rotL(0.62F, -10.14F, 0.0F, 5.0F),
                rotL(0.64F, -7.699F, 0.0F, 5.0F),
                rotL(0.66F, -5.17F, 0.0F, 5.0F),
                rotL(0.68F, -2.604F, 0.0F, 5.0F),
                rotL(0.7F, -0.049F, 0.0F, 5.0F),
                rotL(0.72F, 2.45F, 0.0F, 5.0F),
                rotL(0.74F, 4.85F, 0.0F, 5.0F),
                rotL(0.76F, 7.111F, 0.0F, 5.0F),
                rotL(0.78F, 9.196F, 0.0F, 5.0F),
                rotL(0.8F, 11.076F, 0.0F, 5.0F),
                rotL(0.82F, 12.724F, 0.0F, 5.0F),
                rotL(0.84F, 14.12F, 0.0F, 5.0F),
                rotL(0.86F, 15.249F, 0.0F, 5.0F),
                rotL(0.88F, 16.103F, 0.0F, 5.0F),
                rotL(0.9F, 16.68F, 0.0F, 5.0F),
                rotL(0.92F, 16.984F, 0.0F, 5.0F),
                rotL(0.94F, 17.03F, 0.0F, 5.0F),
                rotL(0.96F, 16.84F, 0.0F, 5.0F),
                rotL(0.98F, 16.455F, 0.0F, 5.0F)
            ));
        }
        private static void ch_25_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 16.0F, 0.0F, 5.0F)
            ));
        }
        private static void ch_25(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(51);
            ch_25_p0(kfs);
            ch_25_p1(kfs);
            b.addAnimation("paw_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_26_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 25.0F, 15.0F, 5.0F),
                rotL(0.02F, 24.819F, 14.953F, 5.298F),
                rotL(0.04F, 24.277F, 14.812F, 5.702F),
                rotL(0.06F, 23.385F, 14.579F, 6.147F),
                rotL(0.08F, 22.155F, 14.258F, 6.605F),
                rotL(0.1F, 20.607F, 13.854F, 7.059F),
                rotL(0.12F, 18.766F, 13.374F, 7.491F),
                rotL(0.14F, 16.661F, 12.825F, 7.888F),
                rotL(0.16F, 14.324F, 12.215F, 8.237F),
                rotL(0.18F, 11.793F, 11.555F, 8.53F),
                rotL(0.2F, 9.107F, 10.854F, 8.757F),
                rotL(0.22F, 6.31F, 10.124F, 8.912F),
                rotL(0.24F, 3.444F, 9.377F, 8.99F),
                rotL(0.26F, 0.556F, 8.623F, 8.99F),
                rotL(0.28F, -2.31F, 7.876F, 8.912F),
                rotL(0.3F, -5.107F, 7.146F, 8.757F),
                rotL(0.32F, -7.793F, 6.445F, 8.53F),
                rotL(0.34F, -10.324F, 5.785F, 8.237F),
                rotL(0.36F, -12.661F, 5.176F, 7.888F),
                rotL(0.38F, -14.766F, 4.626F, 7.491F),
                rotL(0.4F, -16.607F, 4.146F, 7.059F),
                rotL(0.42F, -18.155F, 3.742F, 6.605F),
                rotL(0.44F, -19.385F, 3.421F, 6.147F),
                rotL(0.46F, -20.277F, 3.188F, 5.702F),
                rotL(0.48F, -20.819F, 3.047F, 5.298F),
                rotL(0.5F, -21.0F, 3.0F, 5.0F),
                rotL(0.52F, -20.819F, 3.047F, 5.0F),
                rotL(0.54F, -20.277F, 3.188F, 5.0F),
                rotL(0.56F, -19.385F, 3.421F, 5.0F),
                rotL(0.58F, -18.155F, 3.742F, 5.0F),
                rotL(0.6F, -16.607F, 4.146F, 5.0F),
                rotL(0.62F, -14.766F, 4.626F, 5.0F),
                rotL(0.64F, -12.661F, 5.176F, 5.0F),
                rotL(0.66F, -10.324F, 5.785F, 5.0F),
                rotL(0.68F, -7.793F, 6.445F, 5.0F),
                rotL(0.7F, -5.107F, 7.146F, 5.0F),
                rotL(0.72F, -2.31F, 7.876F, 5.0F),
                rotL(0.74F, 0.556F, 8.623F, 5.0F),
                rotL(0.76F, 3.444F, 9.377F, 5.0F),
                rotL(0.78F, 6.31F, 10.124F, 5.0F),
                rotL(0.8F, 9.107F, 10.854F, 5.0F),
                rotL(0.82F, 11.793F, 11.555F, 5.0F),
                rotL(0.84F, 14.324F, 12.215F, 5.0F),
                rotL(0.86F, 16.661F, 12.825F, 5.0F),
                rotL(0.88F, 18.766F, 13.374F, 5.0F),
                rotL(0.9F, 20.607F, 13.854F, 5.0F),
                rotL(0.92F, 22.155F, 14.258F, 5.0F),
                rotL(0.94F, 23.385F, 14.579F, 5.0F),
                rotL(0.96F, 24.277F, 14.812F, 5.0F),
                rotL(0.98F, 24.819F, 14.953F, 5.0F)
            ));
        }
        private static void ch_26_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 25.0F, 15.0F, 5.0F)
            ));
        }
        private static void ch_26(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(51);
            ch_26_p0(kfs);
            ch_26_p1(kfs);
            b.addAnimation("leg_br", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_27(AnimationDefinition.Builder b) {
            b.addAnimation("shin_br", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -6.0F, 0.0F, 0.0F),
                rotL(0.02F, -4.359F, 0.0F, 0.0F),
                rotL(0.04F, -2.136F, 0.0F, 0.0F),
                rotL(0.06F, 0.308F, 0.0F, 0.0F),
                rotL(0.08F, 2.83F, 0.0F, 0.0F),
                rotL(0.1F, 5.323F, 0.0F, 0.0F),
                rotL(0.12F, 7.699F, 0.0F, 0.0F),
                rotL(0.14F, 9.882F, 0.0F, 0.0F),
                rotL(0.16F, 11.806F, 0.0F, 0.0F),
                rotL(0.18F, 13.415F, 0.0F, 0.0F),
                rotL(0.2F, 14.662F, 0.0F, 0.0F),
                rotL(0.22F, 15.514F, 0.0F, 0.0F),
                rotL(0.24F, 15.946F, 0.0F, 0.0F),
                rotL(0.26F, 15.946F, 0.0F, 0.0F),
                rotL(0.28F, 15.514F, 0.0F, 0.0F),
                rotL(0.3F, 14.662F, 0.0F, 0.0F),
                rotL(0.32F, 13.415F, 0.0F, 0.0F),
                rotL(0.34F, 11.806F, 0.0F, 0.0F),
                rotL(0.36F, 9.882F, 0.0F, 0.0F),
                rotL(0.38F, 7.699F, 0.0F, 0.0F),
                rotL(0.4F, 5.323F, 0.0F, 0.0F),
                rotL(0.42F, 2.83F, 0.0F, 0.0F),
                rotL(0.44F, 0.308F, 0.0F, 0.0F),
                rotL(0.46F, -2.136F, 0.0F, 0.0F),
                rotL(0.48F, -4.359F, 0.0F, 0.0F),
                rotL(0.5F, -6.0F, 0.0F, 0.0F),
                rotL(1.0F, -6.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_28_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -20.0F, 0.0F, -5.0F),
                rotL(0.02F, -19.262F, 0.0F, -5.0F),
                rotL(0.04F, -18.029F, 0.0F, -5.0F),
                rotL(0.06F, -16.442F, 0.0F, -5.0F),
                rotL(0.08F, -14.563F, 0.0F, -5.0F),
                rotL(0.1F, -12.445F, 0.0F, -5.0F),
                rotL(0.12F, -10.14F, 0.0F, -5.0F),
                rotL(0.14F, -7.699F, 0.0F, -5.0F),
                rotL(0.16F, -5.17F, 0.0F, -5.0F),
                rotL(0.18F, -2.604F, 0.0F, -5.0F),
                rotL(0.2F, -0.049F, 0.0F, -5.0F),
                rotL(0.22F, 2.45F, 0.0F, -5.0F),
                rotL(0.24F, 4.85F, 0.0F, -5.0F),
                rotL(0.26F, 7.111F, 0.0F, -5.0F),
                rotL(0.28F, 9.196F, 0.0F, -5.0F),
                rotL(0.3F, 11.076F, 0.0F, -5.0F),
                rotL(0.32F, 12.724F, 0.0F, -5.0F),
                rotL(0.34F, 14.12F, 0.0F, -5.0F),
                rotL(0.36F, 15.249F, 0.0F, -5.0F),
                rotL(0.38F, 16.103F, 0.0F, -5.0F),
                rotL(0.4F, 16.68F, 0.0F, -5.0F),
                rotL(0.42F, 16.984F, 0.0F, -5.0F),
                rotL(0.44F, 17.03F, 0.0F, -5.0F),
                rotL(0.46F, 16.84F, 0.0F, -5.0F),
                rotL(0.48F, 16.455F, 0.0F, -5.0F),
                rotL(0.5F, 16.0F, 0.0F, -5.0F),
                rotL(0.52F, 15.858F, 0.0F, -5.0F),
                rotL(0.54F, 15.434F, 0.0F, -5.0F),
                rotL(0.56F, 14.736F, 0.0F, -5.0F),
                rotL(0.58F, 13.774F, 0.0F, -5.0F),
                rotL(0.6F, 12.562F, 0.0F, -5.0F),
                rotL(0.62F, 11.121F, 0.0F, -5.0F),
                rotL(0.64F, 9.474F, 0.0F, -5.0F),
                rotL(0.66F, 7.645F, 0.0F, -5.0F),
                rotL(0.68F, 5.664F, 0.0F, -5.0F),
                rotL(0.7F, 3.562F, 0.0F, -5.0F),
                rotL(0.72F, 1.373F, 0.0F, -5.0F),
                rotL(0.74F, -0.87F, 0.0F, -5.0F),
                rotL(0.76F, -3.13F, 0.0F, -5.0F),
                rotL(0.78F, -5.373F, 0.0F, -5.0F),
                rotL(0.8F, -7.562F, 0.0F, -5.0F),
                rotL(0.82F, -9.664F, 0.0F, -5.0F),
                rotL(0.84F, -11.645F, 0.0F, -5.0F),
                rotL(0.86F, -13.474F, 0.0F, -5.0F),
                rotL(0.88F, -15.121F, 0.0F, -5.0F),
                rotL(0.9F, -16.562F, 0.0F, -5.0F),
                rotL(0.92F, -17.773F, 0.0F, -5.0F),
                rotL(0.94F, -18.736F, 0.0F, -5.0F),
                rotL(0.96F, -19.434F, 0.0F, -5.0F),
                rotL(0.98F, -19.858F, 0.0F, -5.0F)
            ));
        }
        private static void ch_28_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -20.0F, 0.0F, -5.0F)
            ));
        }
        private static void ch_28(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(51);
            ch_28_p0(kfs);
            ch_28_p1(kfs);
            b.addAnimation("paw_br", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        static AnimationDefinition create() {
            AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(1.0F).looping();
            ch_0(b);
            ch_1(b);
            ch_2(b);
            ch_3(b);
            ch_4(b);
            ch_5(b);
            ch_6(b);
            ch_7(b);
            ch_8(b);
            ch_9(b);
            ch_10(b);
            ch_11(b);
            ch_12(b);
            ch_13(b);
            ch_14(b);
            ch_15(b);
            ch_16(b);
            ch_17(b);
            ch_18(b);
            ch_19(b);
            ch_20(b);
            ch_21(b);
            ch_22(b);
            ch_23(b);
            ch_24(b);
            ch_25(b);
            ch_26(b);
            ch_27(b);
            ch_28(b);
            return b.build();
        }
    }

    private static final class ClimbDownAnimBuilder {
        private static void ch_0_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -82.5F, 0.0F, 0.0F),
                rotL(0.02F, -82.228F, 0.342F, 0.296F),
                rotL(0.04F, -81.971F, 0.679F, 0.589F),
                rotL(0.06F, -81.74F, 1.008F, 0.874F),
                rotL(0.08F, -81.55F, 1.324F, 1.147F),
                rotL(0.1F, -81.408F, 1.622F, 1.406F),
                rotL(0.12F, -81.324F, 1.899F, 1.646F),
                rotL(0.14F, -81.3F, 2.151F, 1.865F),
                rotL(0.16F, -81.339F, 2.376F, 2.059F),
                rotL(0.18F, -81.439F, 2.569F, 2.227F),
                rotL(0.2F, -81.593F, 2.729F, 2.365F),
                rotL(0.22F, -81.795F, 2.853F, 2.473F),
                rotL(0.24F, -82.033F, 2.94F, 2.548F),
                rotL(0.26F, -82.295F, 2.989F, 2.591F),
                rotL(0.28F, -82.569F, 2.999F, 2.599F),
                rotL(0.3F, -82.838F, 2.97F, 2.574F),
                rotL(0.32F, -83.09F, 2.901F, 2.515F),
                rotL(0.34F, -83.311F, 2.796F, 2.423F),
                rotL(0.36F, -83.491F, 2.653F, 2.3F),
                rotL(0.38F, -83.618F, 2.476F, 2.146F),
                rotL(0.4F, -83.688F, 2.267F, 1.965F),
                rotL(0.42F, -83.696F, 2.029F, 1.758F),
                rotL(0.44F, -83.641F, 1.763F, 1.528F),
                rotL(0.46F, -83.528F, 1.475F, 1.278F),
                rotL(0.48F, -83.361F, 1.168F, 1.012F),
                rotL(0.5F, -83.149F, 0.845F, 0.733F),
                rotL(0.52F, -82.903F, 0.512F, 0.443F),
                rotL(0.54F, -82.637F, 0.171F, 0.148F),
                rotL(0.56F, -82.363F, -0.171F, -0.148F),
                rotL(0.58F, -82.097F, -0.512F, -0.443F),
                rotL(0.6F, -81.851F, -0.845F, -0.733F),
                rotL(0.62F, -81.639F, -1.168F, -1.012F),
                rotL(0.64F, -81.472F, -1.475F, -1.278F),
                rotL(0.66F, -81.359F, -1.763F, -1.528F),
                rotL(0.68F, -81.304F, -2.029F, -1.758F),
                rotL(0.7F, -81.312F, -2.267F, -1.965F),
                rotL(0.72F, -81.382F, -2.476F, -2.146F),
                rotL(0.74F, -81.509F, -2.653F, -2.3F),
                rotL(0.76F, -81.689F, -2.796F, -2.423F),
                rotL(0.78F, -81.91F, -2.901F, -2.515F),
                rotL(0.8F, -82.162F, -2.97F, -2.574F),
                rotL(0.82F, -82.431F, -2.999F, -2.599F),
                rotL(0.84F, -82.705F, -2.989F, -2.591F),
                rotL(0.86F, -82.967F, -2.94F, -2.548F),
                rotL(0.88F, -83.205F, -2.853F, -2.473F),
                rotL(0.9F, -83.407F, -2.729F, -2.365F),
                rotL(0.92F, -83.561F, -2.569F, -2.227F),
                rotL(0.94F, -83.661F, -2.376F, -2.059F),
                rotL(0.96F, -83.7F, -2.151F, -1.865F),
                rotL(0.98F, -83.676F, -1.899F, -1.646F)
            ));
        }
        private static void ch_0_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -83.592F, -1.622F, -1.406F),
                rotL(1.02F, -83.45F, -1.324F, -1.147F),
                rotL(1.04F, -83.26F, -1.008F, -0.874F),
                rotL(1.06F, -83.029F, -0.679F, -0.589F),
                rotL(1.08F, -82.772F, -0.342F, -0.296F),
                rotL(1.1F, -82.5F, 0.0F, 0.0F)
            ));
        }
        private static void ch_0(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(56);
            ch_0_p0(kfs);
            ch_0_p1(kfs);
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_1(AnimationDefinition.Builder b) {
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                posL(0.0F, 0.0F, 1.35F, 2.25F),
                posL(0.04F, -0.079F, 1.24F, 2.277F),
                posL(0.06F, -0.118F, 1.192F, 2.29F),
                posL(0.08F, -0.154F, 1.152F, 2.303F),
                posL(0.1F, -0.189F, 1.123F, 2.315F),
                posL(0.12F, -0.222F, 1.105F, 2.326F),
                posL(0.14F, -0.251F, 1.1F, 2.336F),
                posL(0.16F, -0.277F, 1.108F, 2.345F),
                posL(0.18F, -0.3F, 1.129F, 2.353F),
                posL(0.2F, -0.318F, 1.161F, 2.359F),
                posL(0.22F, -0.333F, 1.203F, 2.364F),
                posL(0.26F, -0.349F, 1.307F, 2.37F),
                posL(0.28F, -0.35F, 1.364F, 2.37F),
                posL(0.32F, -0.339F, 1.473F, 2.366F),
                posL(0.34F, -0.326F, 1.519F, 2.362F),
                posL(0.36F, -0.31F, 1.556F, 2.356F),
                posL(0.38F, -0.289F, 1.583F, 2.349F),
                posL(0.4F, -0.265F, 1.597F, 2.341F),
                posL(0.42F, -0.237F, 1.599F, 2.331F),
                posL(0.44F, -0.206F, 1.588F, 2.321F),
                posL(0.46F, -0.172F, 1.564F, 2.309F),
                posL(0.48F, -0.136F, 1.529F, 2.297F),
                posL(0.5F, -0.099F, 1.485F, 2.284F),
                posL(0.54F, -0.02F, 1.379F, 2.257F),
                posL(0.56F, 0.02F, 1.321F, 2.257F),
                posL(0.6F, 0.099F, 1.215F, 2.284F),
                posL(0.62F, 0.136F, 1.171F, 2.297F),
                posL(0.64F, 0.172F, 1.136F, 2.309F),
                posL(0.66F, 0.206F, 1.112F, 2.321F),
                posL(0.68F, 0.237F, 1.101F, 2.331F),
                posL(0.7F, 0.265F, 1.103F, 2.341F),
                posL(0.72F, 0.289F, 1.117F, 2.349F),
                posL(0.74F, 0.31F, 1.144F, 2.356F),
                posL(0.76F, 0.326F, 1.181F, 2.362F),
                posL(0.78F, 0.339F, 1.227F, 2.366F),
                posL(0.82F, 0.35F, 1.336F, 2.37F),
                posL(0.86F, 0.343F, 1.447F, 2.368F),
                posL(0.88F, 0.333F, 1.497F, 2.364F),
                posL(0.9F, 0.318F, 1.539F, 2.359F),
                posL(0.92F, 0.3F, 1.571F, 2.353F),
                posL(0.94F, 0.277F, 1.592F, 2.345F),
                posL(0.96F, 0.251F, 1.6F, 2.336F),
                posL(0.98F, 0.222F, 1.595F, 2.326F),
                posL(1.0F, 0.189F, 1.577F, 2.315F),
                posL(1.02F, 0.154F, 1.548F, 2.303F),
                posL(1.04F, 0.118F, 1.508F, 2.29F),
                posL(1.08F, 0.04F, 1.407F, 2.264F),
                posL(1.1F, 0.0F, 1.35F, 2.25F)
            ));
        }
        private static void ch_2_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -3.5F, 0.0F, 0.0F),
                rotL(0.02F, -3.5F, 1.14F, -0.365F),
                rotL(0.04F, -3.5F, 2.265F, -0.725F),
                rotL(0.06F, -3.5F, 3.361F, -1.075F),
                rotL(0.08F, -3.5F, 4.412F, -1.412F),
                rotL(0.1F, -3.5F, 5.406F, -1.73F),
                rotL(0.12F, -3.5F, 6.33F, -2.026F),
                rotL(0.14F, -3.5F, 7.171F, -2.295F),
                rotL(0.16F, -3.5F, 7.919F, -2.534F),
                rotL(0.18F, -3.5F, 8.563F, -2.74F),
                rotL(0.2F, -3.5F, 9.096F, -2.911F),
                rotL(0.22F, -3.5F, 9.511F, -3.043F),
                rotL(0.24F, -3.5F, 9.801F, -3.136F),
                rotL(0.26F, -3.5F, 9.963F, -3.188F),
                rotL(0.28F, -3.5F, 9.996F, -3.199F),
                rotL(0.3F, -3.5F, 9.898F, -3.167F),
                rotL(0.32F, -3.5F, 9.671F, -3.095F),
                rotL(0.34F, -3.5F, 9.319F, -2.982F),
                rotL(0.36F, -3.5F, 8.844F, -2.83F),
                rotL(0.38F, -3.5F, 8.255F, -2.642F),
                rotL(0.4F, -3.5F, 7.558F, -2.418F),
                rotL(0.42F, -3.5F, 6.762F, -2.164F),
                rotL(0.44F, -3.5F, 5.878F, -1.881F),
                rotL(0.46F, -3.5F, 4.917F, -1.573F),
                rotL(0.48F, -3.5F, 3.893F, -1.246F),
                rotL(0.5F, -3.5F, 2.817F, -0.901F),
                rotL(0.52F, -3.5F, 1.705F, -0.546F),
                rotL(0.54F, -3.5F, 0.571F, -0.183F),
                rotL(0.56F, -3.5F, -0.571F, 0.183F),
                rotL(0.58F, -3.5F, -1.705F, 0.546F),
                rotL(0.6F, -3.5F, -2.817F, 0.901F),
                rotL(0.62F, -3.5F, -3.893F, 1.246F),
                rotL(0.64F, -3.5F, -4.917F, 1.573F),
                rotL(0.66F, -3.5F, -5.878F, 1.881F),
                rotL(0.68F, -3.5F, -6.762F, 2.164F),
                rotL(0.7F, -3.5F, -7.558F, 2.418F),
                rotL(0.72F, -3.5F, -8.255F, 2.642F),
                rotL(0.74F, -3.5F, -8.844F, 2.83F),
                rotL(0.76F, -3.5F, -9.319F, 2.982F),
                rotL(0.78F, -3.5F, -9.671F, 3.095F),
                rotL(0.8F, -3.5F, -9.898F, 3.167F),
                rotL(0.82F, -3.5F, -9.996F, 3.199F),
                rotL(0.84F, -3.5F, -9.963F, 3.188F),
                rotL(0.86F, -3.5F, -9.801F, 3.136F),
                rotL(0.88F, -3.5F, -9.511F, 3.043F),
                rotL(0.9F, -3.5F, -9.096F, 2.911F),
                rotL(0.92F, -3.5F, -8.563F, 2.74F),
                rotL(0.94F, -3.5F, -7.919F, 2.534F),
                rotL(0.96F, -3.5F, -7.171F, 2.295F),
                rotL(0.98F, -3.5F, -6.33F, 2.026F)
            ));
        }
        private static void ch_2_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -3.5F, -5.406F, 1.73F),
                rotL(1.02F, -3.5F, -4.412F, 1.412F),
                rotL(1.04F, -3.5F, -3.361F, 1.075F),
                rotL(1.06F, -3.5F, -2.265F, 0.725F),
                rotL(1.08F, -3.5F, -1.14F, 0.365F),
                rotL(1.1F, -3.5F, 0.0F, 0.0F)
            ));
        }
        private static void ch_2(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(56);
            ch_2_p0(kfs);
            ch_2_p1(kfs);
            b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_3_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 2.0F, 5.513F, 0.0F),
                rotL(0.02F, 2.0F, 4.327F, 0.205F),
                rotL(0.04F, 2.0F, 3.084F, 0.408F),
                rotL(0.06F, 2.0F, 1.801F, 0.605F),
                rotL(0.08F, 2.0F, 0.495F, 0.794F),
                rotL(0.1F, 2.0F, -0.818F, 0.973F),
                rotL(0.12F, 2.0F, -2.12F, 1.139F),
                rotL(0.14F, 2.0F, -3.395F, 1.291F),
                rotL(0.16F, 2.0F, -4.625F, 1.425F),
                rotL(0.18F, 2.0F, -5.795F, 1.541F),
                rotL(0.2F, 2.0F, -6.89F, 1.637F),
                rotL(0.22F, 2.0F, -7.894F, 1.712F),
                rotL(0.24F, 2.0F, -8.796F, 1.764F),
                rotL(0.26F, 2.0F, -9.583F, 1.793F),
                rotL(0.28F, 2.0F, -10.245F, 1.799F),
                rotL(0.3F, 2.0F, -10.774F, 1.782F),
                rotL(0.32F, 2.0F, -11.162F, 1.741F),
                rotL(0.34F, 2.0F, -11.405F, 1.677F),
                rotL(0.36F, 2.0F, -11.499F, 1.592F),
                rotL(0.38F, 2.0F, -11.443F, 1.486F),
                rotL(0.4F, 2.0F, -11.238F, 1.36F),
                rotL(0.42F, 2.0F, -10.886F, 1.217F),
                rotL(0.44F, 2.0F, -10.393F, 1.058F),
                rotL(0.46F, 2.0F, -9.763F, 0.885F),
                rotL(0.48F, 2.0F, -9.007F, 0.701F),
                rotL(0.5F, 2.0F, -8.133F, 0.507F),
                rotL(0.52F, 2.0F, -7.154F, 0.307F),
                rotL(0.54F, 2.0F, -6.081F, 0.103F),
                rotL(0.56F, 2.0F, -4.928F, -0.103F),
                rotL(0.58F, 2.0F, -3.712F, -0.307F),
                rotL(0.6F, 2.0F, -2.447F, -0.507F),
                rotL(0.62F, 2.0F, -1.15F, -0.701F),
                rotL(0.64F, 2.0F, 0.162F, -0.885F),
                rotL(0.66F, 2.0F, 1.472F, -1.058F),
                rotL(0.68F, 2.0F, 2.762F, -1.217F),
                rotL(0.7F, 2.0F, 4.017F, -1.36F),
                rotL(0.72F, 2.0F, 5.219F, -1.486F),
                rotL(0.74F, 2.0F, 6.353F, -1.592F),
                rotL(0.76F, 2.0F, 7.404F, -1.677F),
                rotL(0.78F, 2.0F, 8.359F, -1.741F),
                rotL(0.8F, 2.0F, 9.205F, -1.782F),
                rotL(0.82F, 2.0F, 9.931F, -1.799F),
                rotL(0.84F, 2.0F, 10.527F, -1.793F),
                rotL(0.86F, 2.0F, 10.986F, -1.764F),
                rotL(0.88F, 2.0F, 11.302F, -1.712F),
                rotL(0.9F, 2.0F, 11.47F, -1.637F),
                rotL(0.92F, 2.0F, 11.489F, -1.541F),
                rotL(0.94F, 2.0F, 11.359F, -1.425F),
                rotL(0.96F, 2.0F, 11.08F, -1.291F),
                rotL(0.98F, 2.0F, 10.657F, -1.139F)
            ));
        }
        private static void ch_3_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 2.0F, 10.094F, -0.973F),
                rotL(1.02F, 2.0F, 9.401F, -0.794F),
                rotL(1.04F, 2.0F, 8.584F, -0.605F),
                rotL(1.06F, 2.0F, 7.656F, -0.408F),
                rotL(1.08F, 2.0F, 6.628F, -0.205F),
                rotL(1.1F, 2.0F, 5.513F, 0.0F)
            ));
        }
        private static void ch_3(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(56);
            ch_3_p0(kfs);
            ch_3_p1(kfs);
            b.addAnimation("mid_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_4_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 3.5F, 10.575F, 0.0F),
                rotL(0.02F, 3.5F, 9.549F, 0.319F),
                rotL(0.04F, 3.5F, 8.399F, 0.634F),
                rotL(0.06F, 3.5F, 7.14F, 0.941F),
                rotL(0.08F, 3.5F, 5.787F, 1.235F),
                rotL(0.1F, 3.5F, 4.359F, 1.514F),
                rotL(0.12F, 3.5F, 2.874F, 1.772F),
                rotL(0.14F, 3.5F, 1.352F, 2.008F),
                rotL(0.16F, 3.5F, -0.188F, 2.217F),
                rotL(0.18F, 3.5F, -1.725F, 2.398F),
                rotL(0.2F, 3.5F, -3.24F, 2.547F),
                rotL(0.22F, 3.5F, -4.713F, 2.663F),
                rotL(0.24F, 3.5F, -6.125F, 2.744F),
                rotL(0.26F, 3.5F, -7.456F, 2.79F),
                rotL(0.28F, 3.5F, -8.69F, 2.799F),
                rotL(0.3F, 3.5F, -9.811F, 2.772F),
                rotL(0.32F, 3.5F, -10.804F, 2.708F),
                rotL(0.34F, 3.5F, -11.657F, 2.609F),
                rotL(0.36F, 3.5F, -12.357F, 2.476F),
                rotL(0.38F, 3.5F, -12.896F, 2.311F),
                rotL(0.4F, 3.5F, -13.267F, 2.116F),
                rotL(0.42F, 3.5F, -13.465F, 1.893F),
                rotL(0.44F, 3.5F, -13.488F, 1.646F),
                rotL(0.46F, 3.5F, -13.335F, 1.377F),
                rotL(0.48F, 3.5F, -13.008F, 1.09F),
                rotL(0.5F, 3.5F, -12.511F, 0.789F),
                rotL(0.52F, 3.5F, -11.851F, 0.477F),
                rotL(0.54F, 3.5F, -11.037F, 0.16F),
                rotL(0.56F, 3.5F, -10.079F, -0.16F),
                rotL(0.58F, 3.5F, -8.989F, -0.477F),
                rotL(0.6F, 3.5F, -7.782F, -0.789F),
                rotL(0.62F, 3.5F, -6.474F, -1.09F),
                rotL(0.64F, 3.5F, -5.082F, -1.377F),
                rotL(0.66F, 3.5F, -3.623F, -1.646F),
                rotL(0.68F, 3.5F, -2.117F, -1.893F),
                rotL(0.7F, 3.5F, -0.583F, -2.116F),
                rotL(0.72F, 3.5F, 0.958F, -2.311F),
                rotL(0.74F, 3.5F, 2.487F, -2.476F),
                rotL(0.76F, 3.5F, 3.983F, -2.609F),
                rotL(0.78F, 3.5F, 5.428F, -2.708F),
                rotL(0.8F, 3.5F, 6.801F, -2.772F),
                rotL(0.82F, 3.5F, 8.086F, -2.799F),
                rotL(0.84F, 3.5F, 9.266F, -2.79F),
                rotL(0.86F, 3.5F, 10.325F, -2.744F),
                rotL(0.88F, 3.5F, 11.249F, -2.663F),
                rotL(0.9F, 3.5F, 12.026F, -2.547F),
                rotL(0.92F, 3.5F, 12.647F, -2.398F),
                rotL(0.94F, 3.5F, 13.103F, -2.217F),
                rotL(0.96F, 3.5F, 13.388F, -2.008F),
                rotL(0.98F, 3.5F, 13.499F, -1.772F)
            ));
        }
        private static void ch_4_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 3.5F, 13.433F, -1.514F),
                rotL(1.02F, 3.5F, 13.193F, -1.235F),
                rotL(1.04F, 3.5F, 12.78F, -0.941F),
                rotL(1.06F, 3.5F, 12.201F, -0.634F),
                rotL(1.08F, 3.5F, 11.463F, -0.319F),
                rotL(1.1F, 3.5F, 10.575F, 0.0F)
            ));
        }
        private static void ch_4(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(56);
            ch_4_p0(kfs);
            ch_4_p1(kfs);
            b.addAnimation("pelvis_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_5_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 22.0F, 0.0F, 0.0F),
                rotL(0.02F, 21.547F, -0.741F, 0.0F),
                rotL(0.04F, 21.118F, -1.472F, 0.0F),
                rotL(0.06F, 20.734F, -2.184F, 0.0F),
                rotL(0.08F, 20.416F, -2.868F, 0.0F),
                rotL(0.1F, 20.181F, -3.514F, 0.0F),
                rotL(0.12F, 20.04F, -4.115F, 0.0F),
                rotL(0.14F, 20.001F, -4.661F, 0.0F),
                rotL(0.16F, 20.066F, -5.147F, 0.0F),
                rotL(0.18F, 20.231F, -5.566F, 0.0F),
                rotL(0.2F, 20.488F, -5.913F, 0.0F),
                rotL(0.22F, 20.824F, -6.182F, 0.0F),
                rotL(0.24F, 21.221F, -6.37F, 0.0F),
                rotL(0.26F, 21.659F, -6.476F, 0.0F),
                rotL(0.28F, 22.114F, -6.497F, 0.0F),
                rotL(0.3F, 22.564F, -6.434F, 0.0F),
                rotL(0.32F, 22.983F, -6.287F, 0.0F),
                rotL(0.34F, 23.352F, -6.057F, 0.0F),
                rotL(0.36F, 23.651F, -5.749F, 0.0F),
                rotL(0.38F, 23.864F, -5.366F, 0.0F),
                rotL(0.4F, 23.98F, -4.912F, 0.0F),
                rotL(0.42F, 23.993F, -4.395F, 0.0F),
                rotL(0.44F, 23.902F, -3.821F, 0.0F),
                rotL(0.46F, 23.713F, -3.196F, 0.0F),
                rotL(0.48F, 23.434F, -2.53F, 0.0F),
                rotL(0.5F, 23.081F, -1.831F, 0.0F),
                rotL(0.52F, 22.672F, -1.108F, 0.0F),
                rotL(0.54F, 22.228F, -0.371F, 0.0F),
                rotL(0.56F, 21.772F, 0.371F, 0.0F),
                rotL(0.58F, 21.328F, 1.108F, 0.0F),
                rotL(0.6F, 20.919F, 1.831F, 0.0F),
                rotL(0.62F, 20.566F, 2.53F, 0.0F),
                rotL(0.64F, 20.287F, 3.196F, 0.0F),
                rotL(0.66F, 20.098F, 3.821F, 0.0F),
                rotL(0.68F, 20.007F, 4.395F, 0.0F),
                rotL(0.7F, 20.02F, 4.912F, 0.0F),
                rotL(0.72F, 20.136F, 5.366F, 0.0F),
                rotL(0.74F, 20.349F, 5.749F, 0.0F),
                rotL(0.76F, 20.648F, 6.057F, 0.0F),
                rotL(0.78F, 21.017F, 6.287F, 0.0F),
                rotL(0.8F, 21.436F, 6.434F, 0.0F),
                rotL(0.82F, 21.886F, 6.497F, 0.0F),
                rotL(0.84F, 22.341F, 6.476F, 0.0F),
                rotL(0.86F, 22.779F, 6.37F, 0.0F),
                rotL(0.88F, 23.176F, 6.182F, 0.0F),
                rotL(0.9F, 23.512F, 5.913F, 0.0F),
                rotL(0.92F, 23.769F, 5.566F, 0.0F),
                rotL(0.94F, 23.934F, 5.147F, 0.0F),
                rotL(0.96F, 23.999F, 4.661F, 0.0F),
                rotL(0.98F, 23.96F, 4.115F, 0.0F)
            ));
        }
        private static void ch_5_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 23.819F, 3.514F, 0.0F),
                rotL(1.02F, 23.584F, 2.868F, 0.0F),
                rotL(1.04F, 23.266F, 2.184F, 0.0F),
                rotL(1.06F, 22.882F, 1.472F, 0.0F),
                rotL(1.08F, 22.453F, 0.741F, 0.0F),
                rotL(1.1F, 22.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_5(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(56);
            ch_5_p0(kfs);
            ch_5_p1(kfs);
            b.addAnimation("neck_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_6_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 20.0F, 0.0F, 0.0F),
                rotL(0.02F, 19.66F, -0.627F, -0.285F),
                rotL(0.04F, 19.338F, -1.246F, -0.566F),
                rotL(0.06F, 19.05F, -1.848F, -0.84F),
                rotL(0.08F, 18.812F, -2.427F, -1.103F),
                rotL(0.1F, 18.636F, -2.974F, -1.352F),
                rotL(0.12F, 18.53F, -3.482F, -1.583F),
                rotL(0.14F, 18.501F, -3.944F, -1.793F),
                rotL(0.16F, 18.549F, -4.356F, -1.98F),
                rotL(0.18F, 18.673F, -4.71F, -2.141F),
                rotL(0.2F, 18.866F, -5.003F, -2.274F),
                rotL(0.22F, 19.118F, -5.231F, -2.378F),
                rotL(0.24F, 19.416F, -5.391F, -2.45F),
                rotL(0.26F, 19.744F, -5.48F, -2.491F),
                rotL(0.28F, 20.086F, -5.498F, -2.499F),
                rotL(0.3F, 20.423F, -5.444F, -2.475F),
                rotL(0.32F, 20.738F, -5.319F, -2.418F),
                rotL(0.34F, 21.014F, -5.125F, -2.33F),
                rotL(0.36F, 21.238F, -4.864F, -2.211F),
                rotL(0.38F, 21.398F, -4.54F, -2.064F),
                rotL(0.4F, 21.485F, -4.157F, -1.889F),
                rotL(0.42F, 21.494F, -3.719F, -1.69F),
                rotL(0.44F, 21.427F, -3.233F, -1.47F),
                rotL(0.46F, 21.285F, -2.704F, -1.229F),
                rotL(0.48F, 21.076F, -2.141F, -0.973F),
                rotL(0.5F, 20.811F, -1.55F, -0.704F),
                rotL(0.52F, 20.504F, -0.938F, -0.426F),
                rotL(0.54F, 20.171F, -0.314F, -0.143F),
                rotL(0.56F, 19.829F, 0.314F, 0.143F),
                rotL(0.58F, 19.496F, 0.938F, 0.426F),
                rotL(0.6F, 19.189F, 1.55F, 0.704F),
                rotL(0.62F, 18.924F, 2.141F, 0.973F),
                rotL(0.64F, 18.715F, 2.704F, 1.229F),
                rotL(0.66F, 18.573F, 3.233F, 1.47F),
                rotL(0.68F, 18.506F, 3.719F, 1.69F),
                rotL(0.7F, 18.515F, 4.157F, 1.889F),
                rotL(0.72F, 18.602F, 4.54F, 2.064F),
                rotL(0.74F, 18.762F, 4.864F, 2.211F),
                rotL(0.76F, 18.986F, 5.125F, 2.33F),
                rotL(0.78F, 19.262F, 5.319F, 2.418F),
                rotL(0.8F, 19.577F, 5.444F, 2.475F),
                rotL(0.82F, 19.914F, 5.498F, 2.499F),
                rotL(0.84F, 20.256F, 5.48F, 2.491F),
                rotL(0.86F, 20.584F, 5.391F, 2.45F),
                rotL(0.88F, 20.882F, 5.231F, 2.378F),
                rotL(0.9F, 21.134F, 5.003F, 2.274F),
                rotL(0.92F, 21.327F, 4.71F, 2.141F),
                rotL(0.94F, 21.451F, 4.356F, 1.98F),
                rotL(0.96F, 21.499F, 3.944F, 1.793F),
                rotL(0.98F, 21.47F, 3.482F, 1.583F)
            ));
        }
        private static void ch_6_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 21.364F, 2.974F, 1.352F),
                rotL(1.02F, 21.188F, 2.427F, 1.103F),
                rotL(1.04F, 20.95F, 1.848F, 0.84F),
                rotL(1.06F, 20.662F, 1.246F, 0.566F),
                rotL(1.08F, 20.34F, 0.627F, 0.285F),
                rotL(1.1F, 20.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_6(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(56);
            ch_6_p0(kfs);
            ch_6_p1(kfs);
            b.addAnimation("head_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_7_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -4.75F, 0.0F, 0.0F),
                rotL(0.02F, -5.146F, 0.0F, 0.0F),
                rotL(0.04F, -5.522F, 0.0F, 0.0F),
                rotL(0.06F, -5.858F, 0.0F, 0.0F),
                rotL(0.08F, -6.136F, 0.0F, 0.0F),
                rotL(0.1F, -6.342F, 0.0F, 0.0F),
                rotL(0.12F, -6.465F, 0.0F, 0.0F),
                rotL(0.14F, -6.499F, 0.0F, 0.0F),
                rotL(0.16F, -6.442F, 0.0F, 0.0F),
                rotL(0.18F, -6.298F, 0.0F, 0.0F),
                rotL(0.2F, -6.073F, 0.0F, 0.0F),
                rotL(0.22F, -5.779F, 0.0F, 0.0F),
                rotL(0.24F, -5.431F, 0.0F, 0.0F),
                rotL(0.26F, -5.048F, 0.0F, 0.0F),
                rotL(0.3F, -4.257F, 0.0F, 0.0F),
                rotL(0.32F, -3.889F, 0.0F, 0.0F),
                rotL(0.34F, -3.567F, 0.0F, 0.0F),
                rotL(0.36F, -3.305F, 0.0F, 0.0F),
                rotL(0.38F, -3.119F, 0.0F, 0.0F),
                rotL(0.4F, -3.018F, 0.0F, 0.0F),
                rotL(0.42F, -3.006F, 0.0F, 0.0F),
                rotL(0.44F, -3.086F, 0.0F, 0.0F),
                rotL(0.46F, -3.251F, 0.0F, 0.0F),
                rotL(0.48F, -3.495F, 0.0F, 0.0F),
                rotL(0.5F, -3.804F, 0.0F, 0.0F),
                rotL(0.52F, -4.162F, 0.0F, 0.0F),
                rotL(0.54F, -4.551F, 0.0F, 0.0F),
                rotL(0.56F, -4.949F, 0.0F, 0.0F),
                rotL(0.58F, -5.338F, 0.0F, 0.0F),
                rotL(0.6F, -5.696F, 0.0F, 0.0F),
                rotL(0.62F, -6.005F, 0.0F, 0.0F),
                rotL(0.64F, -6.249F, 0.0F, 0.0F),
                rotL(0.66F, -6.414F, 0.0F, 0.0F),
                rotL(0.68F, -6.494F, 0.0F, 0.0F),
                rotL(0.7F, -6.482F, 0.0F, 0.0F),
                rotL(0.72F, -6.381F, 0.0F, 0.0F),
                rotL(0.74F, -6.195F, 0.0F, 0.0F),
                rotL(0.76F, -5.933F, 0.0F, 0.0F),
                rotL(0.78F, -5.611F, 0.0F, 0.0F),
                rotL(0.8F, -5.243F, 0.0F, 0.0F),
                rotL(0.84F, -4.452F, 0.0F, 0.0F),
                rotL(0.86F, -4.069F, 0.0F, 0.0F),
                rotL(0.88F, -3.721F, 0.0F, 0.0F),
                rotL(0.9F, -3.427F, 0.0F, 0.0F),
                rotL(0.92F, -3.202F, 0.0F, 0.0F),
                rotL(0.94F, -3.058F, 0.0F, 0.0F),
                rotL(0.96F, -3.001F, 0.0F, 0.0F),
                rotL(0.98F, -3.035F, 0.0F, 0.0F),
                rotL(1.0F, -3.158F, 0.0F, 0.0F),
                rotL(1.02F, -3.364F, 0.0F, 0.0F)
            ));
        }
        private static void ch_7_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.04F, -3.642F, 0.0F, 0.0F),
                rotL(1.06F, -3.978F, 0.0F, 0.0F),
                rotL(1.08F, -4.354F, 0.0F, 0.0F),
                rotL(1.1F, -4.75F, 0.0F, 0.0F)
            ));
        }
        private static void ch_7(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(54);
            ch_7_p0(kfs);
            ch_7_p1(kfs);
            b.addAnimation("jaw_ul_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_8_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -4.75F, 0.0F, 0.0F),
                rotL(0.02F, -5.146F, 0.0F, 0.0F),
                rotL(0.04F, -5.522F, 0.0F, 0.0F),
                rotL(0.06F, -5.858F, 0.0F, 0.0F),
                rotL(0.08F, -6.136F, 0.0F, 0.0F),
                rotL(0.1F, -6.342F, 0.0F, 0.0F),
                rotL(0.12F, -6.465F, 0.0F, 0.0F),
                rotL(0.14F, -6.499F, 0.0F, 0.0F),
                rotL(0.16F, -6.442F, 0.0F, 0.0F),
                rotL(0.18F, -6.298F, 0.0F, 0.0F),
                rotL(0.2F, -6.073F, 0.0F, 0.0F),
                rotL(0.22F, -5.779F, 0.0F, 0.0F),
                rotL(0.24F, -5.431F, 0.0F, 0.0F),
                rotL(0.26F, -5.048F, 0.0F, 0.0F),
                rotL(0.3F, -4.257F, 0.0F, 0.0F),
                rotL(0.32F, -3.889F, 0.0F, 0.0F),
                rotL(0.34F, -3.567F, 0.0F, 0.0F),
                rotL(0.36F, -3.305F, 0.0F, 0.0F),
                rotL(0.38F, -3.119F, 0.0F, 0.0F),
                rotL(0.4F, -3.018F, 0.0F, 0.0F),
                rotL(0.42F, -3.006F, 0.0F, 0.0F),
                rotL(0.44F, -3.086F, 0.0F, 0.0F),
                rotL(0.46F, -3.251F, 0.0F, 0.0F),
                rotL(0.48F, -3.495F, 0.0F, 0.0F),
                rotL(0.5F, -3.804F, 0.0F, 0.0F),
                rotL(0.52F, -4.162F, 0.0F, 0.0F),
                rotL(0.54F, -4.551F, 0.0F, 0.0F),
                rotL(0.56F, -4.949F, 0.0F, 0.0F),
                rotL(0.58F, -5.338F, 0.0F, 0.0F),
                rotL(0.6F, -5.696F, 0.0F, 0.0F),
                rotL(0.62F, -6.005F, 0.0F, 0.0F),
                rotL(0.64F, -6.249F, 0.0F, 0.0F),
                rotL(0.66F, -6.414F, 0.0F, 0.0F),
                rotL(0.68F, -6.494F, 0.0F, 0.0F),
                rotL(0.7F, -6.482F, 0.0F, 0.0F),
                rotL(0.72F, -6.381F, 0.0F, 0.0F),
                rotL(0.74F, -6.195F, 0.0F, 0.0F),
                rotL(0.76F, -5.933F, 0.0F, 0.0F),
                rotL(0.78F, -5.611F, 0.0F, 0.0F),
                rotL(0.8F, -5.243F, 0.0F, 0.0F),
                rotL(0.84F, -4.452F, 0.0F, 0.0F),
                rotL(0.86F, -4.069F, 0.0F, 0.0F),
                rotL(0.88F, -3.721F, 0.0F, 0.0F),
                rotL(0.9F, -3.427F, 0.0F, 0.0F),
                rotL(0.92F, -3.202F, 0.0F, 0.0F),
                rotL(0.94F, -3.058F, 0.0F, 0.0F),
                rotL(0.96F, -3.001F, 0.0F, 0.0F),
                rotL(0.98F, -3.035F, 0.0F, 0.0F),
                rotL(1.0F, -3.158F, 0.0F, 0.0F),
                rotL(1.02F, -3.364F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.04F, -3.642F, 0.0F, 0.0F),
                rotL(1.06F, -3.978F, 0.0F, 0.0F),
                rotL(1.08F, -4.354F, 0.0F, 0.0F),
                rotL(1.1F, -4.75F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(54);
            ch_8_p0(kfs);
            ch_8_p1(kfs);
            b.addAnimation("jaw_ur_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_9_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -4.75F, 0.0F, 0.0F),
                rotL(0.02F, -5.146F, 0.0F, 0.0F),
                rotL(0.04F, -5.522F, 0.0F, 0.0F),
                rotL(0.06F, -5.858F, 0.0F, 0.0F),
                rotL(0.08F, -6.136F, 0.0F, 0.0F),
                rotL(0.1F, -6.342F, 0.0F, 0.0F),
                rotL(0.12F, -6.465F, 0.0F, 0.0F),
                rotL(0.14F, -6.499F, 0.0F, 0.0F),
                rotL(0.16F, -6.442F, 0.0F, 0.0F),
                rotL(0.18F, -6.298F, 0.0F, 0.0F),
                rotL(0.2F, -6.073F, 0.0F, 0.0F),
                rotL(0.22F, -5.779F, 0.0F, 0.0F),
                rotL(0.24F, -5.431F, 0.0F, 0.0F),
                rotL(0.26F, -5.048F, 0.0F, 0.0F),
                rotL(0.3F, -4.257F, 0.0F, 0.0F),
                rotL(0.32F, -3.889F, 0.0F, 0.0F),
                rotL(0.34F, -3.567F, 0.0F, 0.0F),
                rotL(0.36F, -3.305F, 0.0F, 0.0F),
                rotL(0.38F, -3.119F, 0.0F, 0.0F),
                rotL(0.4F, -3.018F, 0.0F, 0.0F),
                rotL(0.42F, -3.006F, 0.0F, 0.0F),
                rotL(0.44F, -3.086F, 0.0F, 0.0F),
                rotL(0.46F, -3.251F, 0.0F, 0.0F),
                rotL(0.48F, -3.495F, 0.0F, 0.0F),
                rotL(0.5F, -3.804F, 0.0F, 0.0F),
                rotL(0.52F, -4.162F, 0.0F, 0.0F),
                rotL(0.54F, -4.551F, 0.0F, 0.0F),
                rotL(0.56F, -4.949F, 0.0F, 0.0F),
                rotL(0.58F, -5.338F, 0.0F, 0.0F),
                rotL(0.6F, -5.696F, 0.0F, 0.0F),
                rotL(0.62F, -6.005F, 0.0F, 0.0F),
                rotL(0.64F, -6.249F, 0.0F, 0.0F),
                rotL(0.66F, -6.414F, 0.0F, 0.0F),
                rotL(0.68F, -6.494F, 0.0F, 0.0F),
                rotL(0.7F, -6.482F, 0.0F, 0.0F),
                rotL(0.72F, -6.381F, 0.0F, 0.0F),
                rotL(0.74F, -6.195F, 0.0F, 0.0F),
                rotL(0.76F, -5.933F, 0.0F, 0.0F),
                rotL(0.78F, -5.611F, 0.0F, 0.0F),
                rotL(0.8F, -5.243F, 0.0F, 0.0F),
                rotL(0.84F, -4.452F, 0.0F, 0.0F),
                rotL(0.86F, -4.069F, 0.0F, 0.0F),
                rotL(0.88F, -3.721F, 0.0F, 0.0F),
                rotL(0.9F, -3.427F, 0.0F, 0.0F),
                rotL(0.92F, -3.202F, 0.0F, 0.0F),
                rotL(0.94F, -3.058F, 0.0F, 0.0F),
                rotL(0.96F, -3.001F, 0.0F, 0.0F),
                rotL(0.98F, -3.035F, 0.0F, 0.0F),
                rotL(1.0F, -3.158F, 0.0F, 0.0F),
                rotL(1.02F, -3.364F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.04F, -3.642F, 0.0F, 0.0F),
                rotL(1.06F, -3.978F, 0.0F, 0.0F),
                rotL(1.08F, -4.354F, 0.0F, 0.0F),
                rotL(1.1F, -4.75F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(54);
            ch_9_p0(kfs);
            ch_9_p1(kfs);
            b.addAnimation("jaw_dl_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_10_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -4.75F, 0.0F, 0.0F),
                rotL(0.02F, -5.146F, 0.0F, 0.0F),
                rotL(0.04F, -5.522F, 0.0F, 0.0F),
                rotL(0.06F, -5.858F, 0.0F, 0.0F),
                rotL(0.08F, -6.136F, 0.0F, 0.0F),
                rotL(0.1F, -6.342F, 0.0F, 0.0F),
                rotL(0.12F, -6.465F, 0.0F, 0.0F),
                rotL(0.14F, -6.499F, 0.0F, 0.0F),
                rotL(0.16F, -6.442F, 0.0F, 0.0F),
                rotL(0.18F, -6.298F, 0.0F, 0.0F),
                rotL(0.2F, -6.073F, 0.0F, 0.0F),
                rotL(0.22F, -5.779F, 0.0F, 0.0F),
                rotL(0.24F, -5.431F, 0.0F, 0.0F),
                rotL(0.26F, -5.048F, 0.0F, 0.0F),
                rotL(0.3F, -4.257F, 0.0F, 0.0F),
                rotL(0.32F, -3.889F, 0.0F, 0.0F),
                rotL(0.34F, -3.567F, 0.0F, 0.0F),
                rotL(0.36F, -3.305F, 0.0F, 0.0F),
                rotL(0.38F, -3.119F, 0.0F, 0.0F),
                rotL(0.4F, -3.018F, 0.0F, 0.0F),
                rotL(0.42F, -3.006F, 0.0F, 0.0F),
                rotL(0.44F, -3.086F, 0.0F, 0.0F),
                rotL(0.46F, -3.251F, 0.0F, 0.0F),
                rotL(0.48F, -3.495F, 0.0F, 0.0F),
                rotL(0.5F, -3.804F, 0.0F, 0.0F),
                rotL(0.52F, -4.162F, 0.0F, 0.0F),
                rotL(0.54F, -4.551F, 0.0F, 0.0F),
                rotL(0.56F, -4.949F, 0.0F, 0.0F),
                rotL(0.58F, -5.338F, 0.0F, 0.0F),
                rotL(0.6F, -5.696F, 0.0F, 0.0F),
                rotL(0.62F, -6.005F, 0.0F, 0.0F),
                rotL(0.64F, -6.249F, 0.0F, 0.0F),
                rotL(0.66F, -6.414F, 0.0F, 0.0F),
                rotL(0.68F, -6.494F, 0.0F, 0.0F),
                rotL(0.7F, -6.482F, 0.0F, 0.0F),
                rotL(0.72F, -6.381F, 0.0F, 0.0F),
                rotL(0.74F, -6.195F, 0.0F, 0.0F),
                rotL(0.76F, -5.933F, 0.0F, 0.0F),
                rotL(0.78F, -5.611F, 0.0F, 0.0F),
                rotL(0.8F, -5.243F, 0.0F, 0.0F),
                rotL(0.84F, -4.452F, 0.0F, 0.0F),
                rotL(0.86F, -4.069F, 0.0F, 0.0F),
                rotL(0.88F, -3.721F, 0.0F, 0.0F),
                rotL(0.9F, -3.427F, 0.0F, 0.0F),
                rotL(0.92F, -3.202F, 0.0F, 0.0F),
                rotL(0.94F, -3.058F, 0.0F, 0.0F),
                rotL(0.96F, -3.001F, 0.0F, 0.0F),
                rotL(0.98F, -3.035F, 0.0F, 0.0F),
                rotL(1.0F, -3.158F, 0.0F, 0.0F),
                rotL(1.02F, -3.364F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.04F, -3.642F, 0.0F, 0.0F),
                rotL(1.06F, -3.978F, 0.0F, 0.0F),
                rotL(1.08F, -4.354F, 0.0F, 0.0F),
                rotL(1.1F, -4.75F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(54);
            ch_10_p0(kfs);
            ch_10_p1(kfs);
            b.addAnimation("jaw_dr_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_11_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -6.0F, -9.256F, 0.0F),
                rotL(0.02F, -6.0F, -8.518F, 0.0F),
                rotL(0.04F, -6.0F, -7.67F, 0.0F),
                rotL(0.06F, -6.0F, -6.721F, 0.0F),
                rotL(0.08F, -6.0F, -5.684F, 0.0F),
                rotL(0.1F, -6.0F, -4.574F, 0.0F),
                rotL(0.12F, -6.0F, -3.403F, 0.0F),
                rotL(0.14F, -6.0F, -2.189F, 0.0F),
                rotL(0.16F, -6.0F, -0.946F, 0.0F),
                rotL(0.18F, -6.0F, 0.31F, 0.0F),
                rotL(0.2F, -6.0F, 1.561F, 0.0F),
                rotL(0.22F, -6.0F, 2.792F, 0.0F),
                rotL(0.24F, -6.0F, 3.987F, 0.0F),
                rotL(0.26F, -6.0F, 5.129F, 0.0F),
                rotL(0.28F, -6.0F, 6.205F, 0.0F),
                rotL(0.3F, -6.0F, 7.2F, 0.0F),
                rotL(0.32F, -6.0F, 8.101F, 0.0F),
                rotL(0.34F, -6.0F, 8.897F, 0.0F),
                rotL(0.36F, -6.0F, 9.576F, 0.0F),
                rotL(0.38F, -6.0F, 10.131F, 0.0F),
                rotL(0.4F, -6.0F, 10.553F, 0.0F),
                rotL(0.42F, -6.0F, 10.838F, 0.0F),
                rotL(0.44F, -6.0F, 10.982F, 0.0F),
                rotL(0.46F, -6.0F, 10.982F, 0.0F),
                rotL(0.48F, -6.0F, 10.84F, 0.0F),
                rotL(0.5F, -6.0F, 10.556F, 0.0F),
                rotL(0.52F, -6.0F, 10.134F, 0.0F),
                rotL(0.54F, -6.0F, 9.58F, 0.0F),
                rotL(0.56F, -6.0F, 8.902F, 0.0F),
                rotL(0.58F, -6.0F, 8.107F, 0.0F),
                rotL(0.6F, -6.0F, 7.207F, 0.0F),
                rotL(0.62F, -6.0F, 6.213F, 0.0F),
                rotL(0.64F, -6.0F, 5.137F, 0.0F),
                rotL(0.66F, -6.0F, 3.995F, 0.0F),
                rotL(0.68F, -6.0F, 2.801F, 0.0F),
                rotL(0.7F, -6.0F, 1.57F, 0.0F),
                rotL(0.72F, -6.0F, 0.319F, 0.0F),
                rotL(0.74F, -6.0F, -0.937F, 0.0F),
                rotL(0.76F, -6.0F, -2.18F, 0.0F),
                rotL(0.78F, -6.0F, -3.395F, 0.0F),
                rotL(0.8F, -6.0F, -4.566F, 0.0F),
                rotL(0.82F, -6.0F, -5.677F, 0.0F),
                rotL(0.84F, -6.0F, -6.714F, 0.0F),
                rotL(0.86F, -6.0F, -7.663F, 0.0F),
                rotL(0.88F, -6.0F, -8.513F, 0.0F),
                rotL(0.9F, -6.0F, -9.251F, 0.0F),
                rotL(0.92F, -6.0F, -9.869F, 0.0F),
                rotL(0.94F, -6.0F, -10.359F, 0.0F),
                rotL(0.96F, -6.0F, -10.713F, 0.0F),
                rotL(0.98F, -6.0F, -10.928F, 0.0F)
            ));
        }
        private static void ch_11_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -6.0F, -11.0F, 0.0F),
                rotL(1.02F, -6.0F, -10.929F, 0.0F),
                rotL(1.04F, -6.0F, -10.715F, 0.0F),
                rotL(1.06F, -6.0F, -10.362F, 0.0F),
                rotL(1.08F, -6.0F, -9.873F, 0.0F),
                rotL(1.1F, -6.0F, -9.256F, 0.0F)
            ));
        }
        private static void ch_11(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(56);
            ch_11_p0(kfs);
            ch_11_p1(kfs);
            b.addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_12_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -7.0F, -13.965F, 0.0F),
                rotL(0.02F, -7.0F, -13.761F, 0.0F),
                rotL(0.04F, -7.0F, -13.378F, 0.0F),
                rotL(0.06F, -7.0F, -12.82F, 0.0F),
                rotL(0.08F, -7.0F, -12.095F, 0.0F),
                rotL(0.1F, -7.0F, -11.213F, 0.0F),
                rotL(0.12F, -7.0F, -10.184F, 0.0F),
                rotL(0.14F, -7.0F, -9.023F, 0.0F),
                rotL(0.16F, -7.0F, -7.743F, 0.0F),
                rotL(0.18F, -7.0F, -6.363F, 0.0F),
                rotL(0.2F, -7.0F, -4.9F, 0.0F),
                rotL(0.22F, -7.0F, -3.373F, 0.0F),
                rotL(0.24F, -7.0F, -1.803F, 0.0F),
                rotL(0.28F, -7.0F, 1.389F, 0.0F),
                rotL(0.3F, -7.0F, 2.968F, 0.0F),
                rotL(0.32F, -7.0F, 4.508F, 0.0F),
                rotL(0.34F, -7.0F, 5.989F, 0.0F),
                rotL(0.36F, -7.0F, 7.393F, 0.0F),
                rotL(0.38F, -7.0F, 8.7F, 0.0F),
                rotL(0.4F, -7.0F, 9.893F, 0.0F),
                rotL(0.42F, -7.0F, 10.958F, 0.0F),
                rotL(0.44F, -7.0F, 11.88F, 0.0F),
                rotL(0.46F, -7.0F, 12.647F, 0.0F),
                rotL(0.48F, -7.0F, 13.249F, 0.0F),
                rotL(0.5F, -7.0F, 13.678F, 0.0F),
                rotL(0.52F, -7.0F, 13.929F, 0.0F),
                rotL(0.54F, -7.0F, 13.999F, 0.0F),
                rotL(0.56F, -7.0F, 13.886F, 0.0F),
                rotL(0.58F, -7.0F, 13.591F, 0.0F),
                rotL(0.6F, -7.0F, 13.12F, 0.0F),
                rotL(0.62F, -7.0F, 12.478F, 0.0F),
                rotL(0.64F, -7.0F, 11.673F, 0.0F),
                rotL(0.66F, -7.0F, 10.716F, 0.0F),
                rotL(0.68F, -7.0F, 9.619F, 0.0F),
                rotL(0.7F, -7.0F, 8.397F, 0.0F),
                rotL(0.72F, -7.0F, 7.065F, 0.0F),
                rotL(0.74F, -7.0F, 5.641F, 0.0F),
                rotL(0.76F, -7.0F, 4.144F, 0.0F),
                rotL(0.78F, -7.0F, 2.592F, 0.0F),
                rotL(0.8F, -7.0F, 1.007F, 0.0F),
                rotL(0.82F, -7.0F, -0.591F, 0.0F),
                rotL(0.84F, -7.0F, -2.182F, 0.0F),
                rotL(0.86F, -7.0F, -3.744F, 0.0F),
                rotL(0.88F, -7.0F, -5.257F, 0.0F),
                rotL(0.9F, -7.0F, -6.702F, 0.0F),
                rotL(0.92F, -7.0F, -8.059F, 0.0F),
                rotL(0.94F, -7.0F, -9.312F, 0.0F),
                rotL(0.96F, -7.0F, -10.443F, 0.0F),
                rotL(0.98F, -7.0F, -11.438F, 0.0F),
                rotL(1.0F, -7.0F, -12.284F, 0.0F)
            ));
        }
        private static void ch_12_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.02F, -7.0F, -12.969F, 0.0F),
                rotL(1.04F, -7.0F, -13.486F, 0.0F),
                rotL(1.06F, -7.0F, -13.826F, 0.0F),
                rotL(1.08F, -7.0F, -13.987F, 0.0F),
                rotL(1.1F, -7.0F, -13.965F, 0.0F)
            ));
        }
        private static void ch_12(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(55);
            ch_12_p0(kfs);
            ch_12_p1(kfs);
            b.addAnimation("tail_2_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_13_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -8.0F, -15.458F, 0.0F),
                rotL(0.02F, -8.0F, -16.164F, 0.0F),
                rotL(0.04F, -8.0F, -16.659F, 0.0F),
                rotL(0.06F, -8.0F, -16.936F, 0.0F),
                rotL(0.08F, -8.0F, -16.994F, 0.0F),
                rotL(0.1F, -8.0F, -16.829F, 0.0F),
                rotL(0.12F, -8.0F, -16.445F, 0.0F),
                rotL(0.14F, -8.0F, -15.847F, 0.0F),
                rotL(0.16F, -8.0F, -15.042F, 0.0F),
                rotL(0.18F, -8.0F, -14.041F, 0.0F),
                rotL(0.2F, -8.0F, -12.857F, 0.0F),
                rotL(0.22F, -8.0F, -11.505F, 0.0F),
                rotL(0.24F, -8.0F, -10.003F, 0.0F),
                rotL(0.26F, -8.0F, -8.371F, 0.0F),
                rotL(0.28F, -8.0F, -6.63F, 0.0F),
                rotL(0.3F, -8.0F, -4.803F, 0.0F),
                rotL(0.32F, -8.0F, -2.912F, 0.0F),
                rotL(0.34F, -8.0F, -0.984F, 0.0F),
                rotL(0.36F, -8.0F, 0.957F, 0.0F),
                rotL(0.38F, -8.0F, 2.885F, 0.0F),
                rotL(0.4F, -8.0F, 4.776F, 0.0F),
                rotL(0.42F, -8.0F, 6.605F, 0.0F),
                rotL(0.44F, -8.0F, 8.348F, 0.0F),
                rotL(0.46F, -8.0F, 9.981F, 0.0F),
                rotL(0.48F, -8.0F, 11.485F, 0.0F),
                rotL(0.5F, -8.0F, 12.839F, 0.0F),
                rotL(0.52F, -8.0F, 14.025F, 0.0F),
                rotL(0.54F, -8.0F, 15.029F, 0.0F),
                rotL(0.56F, -8.0F, 15.837F, 0.0F),
                rotL(0.58F, -8.0F, 16.438F, 0.0F),
                rotL(0.6F, -8.0F, 16.825F, 0.0F),
                rotL(0.62F, -8.0F, 16.993F, 0.0F),
                rotL(0.64F, -8.0F, 16.939F, 0.0F),
                rotL(0.66F, -8.0F, 16.664F, 0.0F),
                rotL(0.68F, -8.0F, 16.172F, 0.0F),
                rotL(0.7F, -8.0F, 15.469F, 0.0F),
                rotL(0.72F, -8.0F, 14.565F, 0.0F),
                rotL(0.74F, -8.0F, 13.471F, 0.0F),
                rotL(0.76F, -8.0F, 12.201F, 0.0F),
                rotL(0.78F, -8.0F, 10.772F, 0.0F),
                rotL(0.8F, -8.0F, 9.202F, 0.0F),
                rotL(0.82F, -8.0F, 7.513F, 0.0F),
                rotL(0.84F, -8.0F, 5.726F, 0.0F),
                rotL(0.86F, -8.0F, 3.864F, 0.0F),
                rotL(0.88F, -8.0F, 1.951F, 0.0F),
                rotL(0.92F, -8.0F, -1.924F, 0.0F),
                rotL(0.94F, -8.0F, -3.837F, 0.0F),
                rotL(0.96F, -8.0F, -5.7F, 0.0F),
                rotL(0.98F, -8.0F, -7.489F, 0.0F),
                rotL(1.0F, -8.0F, -9.179F, 0.0F)
            ));
        }
        private static void ch_13_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.02F, -8.0F, -10.751F, 0.0F),
                rotL(1.04F, -8.0F, -12.182F, 0.0F),
                rotL(1.06F, -8.0F, -13.454F, 0.0F),
                rotL(1.08F, -8.0F, -14.551F, 0.0F),
                rotL(1.1F, -8.0F, -15.458F, 0.0F)
            ));
        }
        private static void ch_13(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(55);
            ch_13_p0(kfs);
            ch_13_p1(kfs);
            b.addAnimation("tail_3_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_14_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -9.0F, -11.371F, 0.0F),
                rotL(0.02F, -9.0F, -13.032F, 0.0F),
                rotL(0.04F, -9.0F, -14.523F, 0.0F),
                rotL(0.06F, -9.0F, -15.825F, 0.0F),
                rotL(0.08F, -9.0F, -16.92F, 0.0F),
                rotL(0.1F, -9.0F, -17.795F, 0.0F),
                rotL(0.12F, -9.0F, -18.438F, 0.0F),
                rotL(0.14F, -9.0F, -18.841F, 0.0F),
                rotL(0.16F, -9.0F, -18.998F, 0.0F),
                rotL(0.18F, -9.0F, -18.907F, 0.0F),
                rotL(0.2F, -9.0F, -18.57F, 0.0F),
                rotL(0.22F, -9.0F, -17.991F, 0.0F),
                rotL(0.24F, -9.0F, -17.177F, 0.0F),
                rotL(0.26F, -9.0F, -16.139F, 0.0F),
                rotL(0.28F, -9.0F, -14.891F, 0.0F),
                rotL(0.3F, -9.0F, -13.448F, 0.0F),
                rotL(0.32F, -9.0F, -11.831F, 0.0F),
                rotL(0.34F, -9.0F, -10.059F, 0.0F),
                rotL(0.36F, -9.0F, -8.156F, 0.0F),
                rotL(0.38F, -9.0F, -6.147F, 0.0F),
                rotL(0.4F, -9.0F, -4.057F, 0.0F),
                rotL(0.42F, -9.0F, -1.915F, 0.0F),
                rotL(0.46F, -9.0F, 2.416F, 0.0F),
                rotL(0.48F, -9.0F, 4.549F, 0.0F),
                rotL(0.5F, -9.0F, 6.622F, 0.0F),
                rotL(0.52F, -9.0F, 8.609F, 0.0F),
                rotL(0.54F, -9.0F, 10.483F, 0.0F),
                rotL(0.56F, -9.0F, 12.221F, 0.0F),
                rotL(0.58F, -9.0F, 13.8F, 0.0F),
                rotL(0.6F, -9.0F, 15.199F, 0.0F),
                rotL(0.62F, -9.0F, 16.399F, 0.0F),
                rotL(0.64F, -9.0F, 17.386F, 0.0F),
                rotL(0.66F, -9.0F, 18.146F, 0.0F),
                rotL(0.68F, -9.0F, 18.67F, 0.0F),
                rotL(0.7F, -9.0F, 18.95F, 0.0F),
                rotL(0.72F, -9.0F, 18.983F, 0.0F),
                rotL(0.74F, -9.0F, 18.769F, 0.0F),
                rotL(0.76F, -9.0F, 18.31F, 0.0F),
                rotL(0.78F, -9.0F, 17.612F, 0.0F),
                rotL(0.8F, -9.0F, 16.685F, 0.0F),
                rotL(0.82F, -9.0F, 15.54F, 0.0F),
                rotL(0.84F, -9.0F, 14.193F, 0.0F),
                rotL(0.86F, -9.0F, 12.66F, 0.0F),
                rotL(0.88F, -9.0F, 10.963F, 0.0F),
                rotL(0.9F, -9.0F, 9.123F, 0.0F),
                rotL(0.92F, -9.0F, 7.163F, 0.0F),
                rotL(0.94F, -9.0F, 5.111F, 0.0F),
                rotL(0.96F, -9.0F, 2.991F, 0.0F),
                rotL(0.98F, -9.0F, 0.833F, 0.0F),
                rotL(1.0F, -9.0F, -1.336F, 0.0F)
            ));
        }
        private static void ch_14_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.02F, -9.0F, -3.488F, 0.0F),
                rotL(1.04F, -9.0F, -5.594F, 0.0F),
                rotL(1.06F, -9.0F, -7.628F, 0.0F),
                rotL(1.08F, -9.0F, -9.562F, 0.0F),
                rotL(1.1F, -9.0F, -11.371F, 0.0F)
            ));
        }
        private static void ch_14(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(55);
            ch_14_p0(kfs);
            ch_14_p1(kfs);
            b.addAnimation("tail_4_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_15_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -7.0F, -3.105F, 0.0F),
                rotL(0.02F, -7.0F, -5.567F, 0.0F),
                rotL(0.04F, -7.0F, -7.957F, 0.0F),
                rotL(0.06F, -7.0F, -10.243F, 0.0F),
                rotL(0.08F, -7.0F, -12.396F, 0.0F),
                rotL(0.1F, -7.0F, -14.387F, 0.0F),
                rotL(0.12F, -7.0F, -16.19F, 0.0F),
                rotL(0.14F, -7.0F, -17.783F, 0.0F),
                rotL(0.16F, -7.0F, -19.143F, 0.0F),
                rotL(0.18F, -7.0F, -20.254F, 0.0F),
                rotL(0.2F, -7.0F, -21.101F, 0.0F),
                rotL(0.22F, -7.0F, -21.673F, 0.0F),
                rotL(0.24F, -7.0F, -21.963F, 0.0F),
                rotL(0.26F, -7.0F, -21.966F, 0.0F),
                rotL(0.28F, -7.0F, -21.682F, 0.0F),
                rotL(0.3F, -7.0F, -21.116F, 0.0F),
                rotL(0.32F, -7.0F, -20.275F, 0.0F),
                rotL(0.34F, -7.0F, -19.169F, 0.0F),
                rotL(0.36F, -7.0F, -17.814F, 0.0F),
                rotL(0.38F, -7.0F, -16.226F, 0.0F),
                rotL(0.4F, -7.0F, -14.427F, 0.0F),
                rotL(0.42F, -7.0F, -12.44F, 0.0F),
                rotL(0.44F, -7.0F, -10.29F, 0.0F),
                rotL(0.46F, -7.0F, -8.007F, 0.0F),
                rotL(0.48F, -7.0F, -5.619F, 0.0F),
                rotL(0.5F, -7.0F, -3.157F, 0.0F),
                rotL(0.52F, -7.0F, -0.655F, 0.0F),
                rotL(0.54F, -7.0F, 1.856F, 0.0F),
                rotL(0.56F, -7.0F, 4.343F, 0.0F),
                rotL(0.58F, -7.0F, 6.773F, 0.0F),
                rotL(0.6F, -7.0F, 9.115F, 0.0F),
                rotL(0.62F, -7.0F, 11.338F, 0.0F),
                rotL(0.64F, -7.0F, 13.413F, 0.0F),
                rotL(0.66F, -7.0F, 15.314F, 0.0F),
                rotL(0.68F, -7.0F, 17.014F, 0.0F),
                rotL(0.7F, -7.0F, 18.493F, 0.0F),
                rotL(0.72F, -7.0F, 19.731F, 0.0F),
                rotL(0.74F, -7.0F, 20.712F, 0.0F),
                rotL(0.76F, -7.0F, 21.422F, 0.0F),
                rotL(0.78F, -7.0F, 21.854F, 0.0F),
                rotL(0.8F, -7.0F, 22.0F, 0.0F),
                rotL(0.82F, -7.0F, 21.86F, 0.0F),
                rotL(0.84F, -7.0F, 21.434F, 0.0F),
                rotL(0.86F, -7.0F, 20.73F, 0.0F),
                rotL(0.88F, -7.0F, 19.755F, 0.0F),
                rotL(0.9F, -7.0F, 18.522F, 0.0F),
                rotL(0.92F, -7.0F, 17.048F, 0.0F),
                rotL(0.94F, -7.0F, 15.352F, 0.0F),
                rotL(0.96F, -7.0F, 13.455F, 0.0F),
                rotL(0.98F, -7.0F, 11.383F, 0.0F)
            ));
        }
        private static void ch_15_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -7.0F, 9.163F, 0.0F),
                rotL(1.02F, -7.0F, 6.824F, 0.0F),
                rotL(1.04F, -7.0F, 4.395F, 0.0F),
                rotL(1.06F, -7.0F, 1.909F, 0.0F),
                rotL(1.08F, -7.0F, -0.602F, 0.0F),
                rotL(1.1F, -7.0F, -3.105F, 0.0F)
            ));
        }
        private static void ch_15(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(56);
            ch_15_p0(kfs);
            ch_15_p1(kfs);
            b.addAnimation("tail_5_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_16_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -30.0F, 17.0F, -7.0F),
                rotL(0.02F, -29.87F, 16.967F, -7.265F),
                rotL(0.04F, -29.48F, 16.87F, -7.625F),
                rotL(0.06F, -28.837F, 16.709F, -8.023F),
                rotL(0.08F, -27.948F, 16.487F, -8.438F),
                rotL(0.1F, -26.825F, 16.206F, -8.854F),
                rotL(0.12F, -25.483F, 15.871F, -9.258F),
                rotL(0.14F, -23.939F, 15.485F, -9.64F),
                rotL(0.16F, -22.213F, 15.053F, -9.988F),
                rotL(0.18F, -20.328F, 14.582F, -10.295F),
                rotL(0.2F, -18.308F, 14.077F, -10.553F),
                rotL(0.22F, -16.18F, 13.545F, -10.757F),
                rotL(0.24F, -13.972F, 12.993F, -10.901F),
                rotL(0.26F, -11.711F, 12.428F, -10.982F),
                rotL(0.28F, -9.429F, 11.857F, -10.998F),
                rotL(0.3F, -7.154F, 11.288F, -10.949F),
                rotL(0.32F, -4.916F, 10.729F, -10.836F),
                rotL(0.34F, -2.744F, 10.186F, -10.662F),
                rotL(0.36F, -0.667F, 9.667F, -10.431F),
                rotL(0.38F, 1.289F, 9.178F, -10.147F),
                rotL(0.4F, 3.097F, 8.726F, -9.819F),
                rotL(0.42F, 4.735F, 8.316F, -9.453F),
                rotL(0.44F, 6.18F, 7.955F, -9.059F),
                rotL(0.46F, 7.415F, 7.646F, -8.647F),
                rotL(0.48F, 8.422F, 7.394F, -8.23F),
                rotL(0.5F, 9.19F, 7.202F, -7.821F),
                rotL(0.52F, 9.707F, 7.073F, -7.438F),
                rotL(0.54F, 9.967F, 7.008F, -7.112F),
                rotL(0.56F, 9.967F, 7.008F, -7.0F),
                rotL(0.58F, 9.707F, 7.073F, -7.0F),
                rotL(0.6F, 9.19F, 7.202F, -7.0F),
                rotL(0.62F, 8.422F, 7.394F, -7.0F),
                rotL(0.64F, 7.415F, 7.646F, -7.0F),
                rotL(0.66F, 6.18F, 7.955F, -7.0F),
                rotL(0.68F, 4.735F, 8.316F, -7.0F),
                rotL(0.7F, 3.097F, 8.726F, -7.0F),
                rotL(0.72F, 1.289F, 9.178F, -7.0F),
                rotL(0.74F, -0.667F, 9.667F, -7.0F),
                rotL(0.76F, -2.744F, 10.186F, -7.0F),
                rotL(0.78F, -4.916F, 10.729F, -7.0F),
                rotL(0.8F, -7.154F, 11.288F, -7.0F),
                rotL(0.82F, -9.429F, 11.857F, -7.0F),
                rotL(0.84F, -11.711F, 12.428F, -7.0F),
                rotL(0.86F, -13.972F, 12.993F, -7.0F),
                rotL(0.88F, -16.18F, 13.545F, -7.0F),
                rotL(0.9F, -18.308F, 14.077F, -7.0F),
                rotL(0.92F, -20.328F, 14.582F, -7.0F),
                rotL(0.94F, -22.213F, 15.053F, -7.0F),
                rotL(0.96F, -23.939F, 15.485F, -7.0F),
                rotL(0.98F, -25.483F, 15.871F, -7.0F)
            ));
        }
        private static void ch_16_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -26.825F, 16.206F, -7.0F),
                rotL(1.02F, -27.948F, 16.487F, -7.0F),
                rotL(1.04F, -28.837F, 16.709F, -7.0F),
                rotL(1.06F, -29.48F, 16.87F, -7.0F),
                rotL(1.08F, -29.87F, 16.967F, -7.0F),
                rotL(1.1F, -30.0F, 17.0F, -7.0F)
            ));
        }
        private static void ch_16(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(56);
            ch_16_p0(kfs);
            ch_16_p1(kfs);
            b.addAnimation("leg_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_17(AnimationDefinition.Builder b) {
            b.addAnimation("shin_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 6.0F, 0.0F, 0.0F),
                rotL(0.02F, 4.742F, 0.0F, 0.0F),
                rotL(0.04F, 3.031F, 0.0F, 0.0F),
                rotL(0.06F, 1.139F, 0.0F, 0.0F),
                rotL(0.08F, -0.832F, 0.0F, 0.0F),
                rotL(0.1F, -2.808F, 0.0F, 0.0F),
                rotL(0.12F, -4.728F, 0.0F, 0.0F),
                rotL(0.14F, -6.539F, 0.0F, 0.0F),
                rotL(0.16F, -8.194F, 0.0F, 0.0F),
                rotL(0.18F, -9.652F, 0.0F, 0.0F),
                rotL(0.2F, -10.879F, 0.0F, 0.0F),
                rotL(0.22F, -11.845F, 0.0F, 0.0F),
                rotL(0.24F, -12.528F, 0.0F, 0.0F),
                rotL(0.26F, -12.913F, 0.0F, 0.0F),
                rotL(0.28F, -12.99F, 0.0F, 0.0F),
                rotL(0.3F, -12.759F, 0.0F, 0.0F),
                rotL(0.32F, -12.223F, 0.0F, 0.0F),
                rotL(0.34F, -11.396F, 0.0F, 0.0F),
                rotL(0.36F, -10.296F, 0.0F, 0.0F),
                rotL(0.38F, -8.95F, 0.0F, 0.0F),
                rotL(0.4F, -7.388F, 0.0F, 0.0F),
                rotL(0.42F, -5.65F, 0.0F, 0.0F),
                rotL(0.44F, -3.779F, 0.0F, 0.0F),
                rotL(0.46F, -1.824F, 0.0F, 0.0F),
                rotL(0.48F, 0.158F, 0.0F, 0.0F),
                rotL(0.5F, 2.1F, 0.0F, 0.0F),
                rotL(0.52F, 3.918F, 0.0F, 0.0F),
                rotL(0.54F, 5.47F, 0.0F, 0.0F),
                rotL(0.56F, 6.0F, 0.0F, 0.0F),
                rotL(1.1F, 6.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_18_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 22.0F, 0.0F, 7.0F),
                rotL(0.02F, 21.498F, 0.0F, 7.0F),
                rotL(0.04F, 20.647F, 0.0F, 7.0F),
                rotL(0.06F, 19.534F, 0.0F, 7.0F),
                rotL(0.08F, 18.201F, 0.0F, 7.0F),
                rotL(0.1F, 16.678F, 0.0F, 7.0F),
                rotL(0.12F, 14.998F, 0.0F, 7.0F),
                rotL(0.14F, 13.191F, 0.0F, 7.0F),
                rotL(0.16F, 11.288F, 0.0F, 7.0F),
                rotL(0.18F, 9.32F, 0.0F, 7.0F),
                rotL(0.2F, 7.317F, 0.0F, 7.0F),
                rotL(0.22F, 5.309F, 0.0F, 7.0F),
                rotL(0.24F, 3.326F, 0.0F, 7.0F),
                rotL(0.26F, 1.397F, 0.0F, 7.0F),
                rotL(0.28F, -0.454F, 0.0F, 7.0F),
                rotL(0.3F, -2.201F, 0.0F, 7.0F),
                rotL(0.32F, -3.822F, 0.0F, 7.0F),
                rotL(0.34F, -5.298F, 0.0F, 7.0F),
                rotL(0.36F, -6.613F, 0.0F, 7.0F),
                rotL(0.38F, -7.752F, 0.0F, 7.0F),
                rotL(0.4F, -8.706F, 0.0F, 7.0F),
                rotL(0.42F, -9.467F, 0.0F, 7.0F),
                rotL(0.44F, -10.032F, 0.0F, 7.0F),
                rotL(0.46F, -10.403F, 0.0F, 7.0F),
                rotL(0.48F, -10.583F, 0.0F, 7.0F),
                rotL(0.5F, -10.583F, 0.0F, 7.0F),
                rotL(0.52F, -10.423F, 0.0F, 7.0F),
                rotL(0.54F, -10.141F, 0.0F, 7.0F),
                rotL(0.56F, -9.974F, 0.0F, 7.0F),
                rotL(0.58F, -9.766F, 0.0F, 7.0F),
                rotL(0.6F, -9.352F, 0.0F, 7.0F),
                rotL(0.62F, -8.738F, 0.0F, 7.0F),
                rotL(0.64F, -7.932F, 0.0F, 7.0F),
                rotL(0.66F, -6.944F, 0.0F, 7.0F),
                rotL(0.68F, -5.788F, 0.0F, 7.0F),
                rotL(0.7F, -4.478F, 0.0F, 7.0F),
                rotL(0.72F, -3.031F, 0.0F, 7.0F),
                rotL(0.74F, -1.467F, 0.0F, 7.0F),
                rotL(0.76F, 0.195F, 0.0F, 7.0F),
                rotL(0.78F, 1.933F, 0.0F, 7.0F),
                rotL(0.8F, 3.723F, 0.0F, 7.0F),
                rotL(0.82F, 5.543F, 0.0F, 7.0F),
                rotL(0.84F, 7.369F, 0.0F, 7.0F),
                rotL(0.86F, 9.177F, 0.0F, 7.0F),
                rotL(0.88F, 10.944F, 0.0F, 7.0F),
                rotL(0.9F, 12.647F, 0.0F, 7.0F),
                rotL(0.92F, 14.262F, 0.0F, 7.0F),
                rotL(0.94F, 15.77F, 0.0F, 7.0F),
                rotL(0.96F, 17.151F, 0.0F, 7.0F),
                rotL(0.98F, 18.386F, 0.0F, 7.0F)
            ));
        }
        private static void ch_18_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 19.46F, 0.0F, 7.0F),
                rotL(1.02F, 20.358F, 0.0F, 7.0F),
                rotL(1.04F, 21.07F, 0.0F, 7.0F),
                rotL(1.06F, 21.584F, 0.0F, 7.0F),
                rotL(1.08F, 21.896F, 0.0F, 7.0F),
                rotL(1.1F, 22.0F, 0.0F, 7.0F)
            ));
        }
        private static void ch_18(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(56);
            ch_18_p0(kfs);
            ch_18_p1(kfs);
            b.addAnimation("paw_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_19_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 10.0F, -7.0F, 7.0F),
                rotL(0.02F, 9.87F, -7.033F, 7.0F),
                rotL(0.04F, 9.48F, -7.13F, 7.0F),
                rotL(0.06F, 8.837F, -7.291F, 7.0F),
                rotL(0.08F, 7.948F, -7.513F, 7.0F),
                rotL(0.1F, 6.825F, -7.794F, 7.0F),
                rotL(0.12F, 5.483F, -8.129F, 7.0F),
                rotL(0.14F, 3.939F, -8.515F, 7.0F),
                rotL(0.16F, 2.213F, -8.947F, 7.0F),
                rotL(0.18F, 0.328F, -9.418F, 7.0F),
                rotL(0.2F, -1.692F, -9.923F, 7.0F),
                rotL(0.22F, -3.82F, -10.455F, 7.0F),
                rotL(0.24F, -6.028F, -11.007F, 7.0F),
                rotL(0.26F, -8.289F, -11.572F, 7.0F),
                rotL(0.28F, -10.571F, -12.143F, 7.0F),
                rotL(0.3F, -12.846F, -12.712F, 7.0F),
                rotL(0.32F, -15.084F, -13.271F, 7.0F),
                rotL(0.34F, -17.256F, -13.814F, 7.0F),
                rotL(0.36F, -19.333F, -14.333F, 7.0F),
                rotL(0.38F, -21.289F, -14.822F, 7.0F),
                rotL(0.4F, -23.097F, -15.274F, 7.0F),
                rotL(0.42F, -24.735F, -15.684F, 7.0F),
                rotL(0.44F, -26.18F, -16.045F, 7.0F),
                rotL(0.46F, -27.415F, -16.354F, 7.0F),
                rotL(0.48F, -28.422F, -16.606F, 7.0F),
                rotL(0.5F, -29.19F, -16.797F, 7.0F),
                rotL(0.52F, -29.707F, -16.927F, 7.0F),
                rotL(0.54F, -29.967F, -16.992F, 7.0F),
                rotL(0.56F, -29.967F, -16.992F, 7.112F),
                rotL(0.58F, -29.707F, -16.927F, 7.438F),
                rotL(0.6F, -29.19F, -16.797F, 7.821F),
                rotL(0.62F, -28.422F, -16.606F, 8.23F),
                rotL(0.64F, -27.415F, -16.354F, 8.647F),
                rotL(0.66F, -26.18F, -16.045F, 9.059F),
                rotL(0.68F, -24.735F, -15.684F, 9.453F),
                rotL(0.7F, -23.097F, -15.274F, 9.819F),
                rotL(0.72F, -21.289F, -14.822F, 10.147F),
                rotL(0.74F, -19.333F, -14.333F, 10.431F),
                rotL(0.76F, -17.256F, -13.814F, 10.662F),
                rotL(0.78F, -15.084F, -13.271F, 10.836F),
                rotL(0.8F, -12.846F, -12.712F, 10.949F),
                rotL(0.82F, -10.571F, -12.143F, 10.998F),
                rotL(0.84F, -8.289F, -11.572F, 10.982F),
                rotL(0.86F, -6.028F, -11.007F, 10.901F),
                rotL(0.88F, -3.82F, -10.455F, 10.757F),
                rotL(0.9F, -1.692F, -9.923F, 10.553F),
                rotL(0.92F, 0.328F, -9.418F, 10.295F),
                rotL(0.94F, 2.213F, -8.947F, 9.988F),
                rotL(0.96F, 3.939F, -8.515F, 9.64F),
                rotL(0.98F, 5.483F, -8.129F, 9.258F)
            ));
        }
        private static void ch_19_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 6.825F, -7.794F, 8.854F),
                rotL(1.02F, 7.948F, -7.513F, 8.438F),
                rotL(1.04F, 8.837F, -7.291F, 8.023F),
                rotL(1.06F, 9.48F, -7.13F, 7.625F),
                rotL(1.08F, 9.87F, -7.033F, 7.265F),
                rotL(1.1F, 10.0F, -7.0F, 7.0F)
            ));
        }
        private static void ch_19(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(56);
            ch_19_p0(kfs);
            ch_19_p1(kfs);
            b.addAnimation("leg_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_20(AnimationDefinition.Builder b) {
            b.addAnimation("shin_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 6.0F, 0.0F, 0.0F),
                rotL(0.54F, 6.0F, 0.0F, 0.0F),
                rotL(0.56F, 5.47F, 0.0F, 0.0F),
                rotL(0.58F, 3.918F, 0.0F, 0.0F),
                rotL(0.6F, 2.1F, 0.0F, 0.0F),
                rotL(0.62F, 0.158F, 0.0F, 0.0F),
                rotL(0.64F, -1.824F, 0.0F, 0.0F),
                rotL(0.66F, -3.779F, 0.0F, 0.0F),
                rotL(0.68F, -5.65F, 0.0F, 0.0F),
                rotL(0.7F, -7.388F, 0.0F, 0.0F),
                rotL(0.72F, -8.95F, 0.0F, 0.0F),
                rotL(0.74F, -10.296F, 0.0F, 0.0F),
                rotL(0.76F, -11.396F, 0.0F, 0.0F),
                rotL(0.78F, -12.223F, 0.0F, 0.0F),
                rotL(0.8F, -12.759F, 0.0F, 0.0F),
                rotL(0.82F, -12.99F, 0.0F, 0.0F),
                rotL(0.84F, -12.913F, 0.0F, 0.0F),
                rotL(0.86F, -12.528F, 0.0F, 0.0F),
                rotL(0.88F, -11.845F, 0.0F, 0.0F),
                rotL(0.9F, -10.879F, 0.0F, 0.0F),
                rotL(0.92F, -9.652F, 0.0F, 0.0F),
                rotL(0.94F, -8.194F, 0.0F, 0.0F),
                rotL(0.96F, -6.539F, 0.0F, 0.0F),
                rotL(0.98F, -4.728F, 0.0F, 0.0F),
                rotL(1.0F, -2.808F, 0.0F, 0.0F),
                rotL(1.04F, 1.139F, 0.0F, 0.0F),
                rotL(1.06F, 3.031F, 0.0F, 0.0F),
                rotL(1.08F, 4.742F, 0.0F, 0.0F),
                rotL(1.1F, 6.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_21_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -10.0F, 0.0F, -7.0F),
                rotL(0.02F, -9.896F, 0.0F, -7.0F),
                rotL(0.04F, -9.584F, 0.0F, -7.0F),
                rotL(0.06F, -9.069F, 0.0F, -7.0F),
                rotL(0.08F, -8.358F, 0.0F, -7.0F),
                rotL(0.1F, -7.46F, 0.0F, -7.0F),
                rotL(0.12F, -6.386F, 0.0F, -7.0F),
                rotL(0.14F, -5.151F, 0.0F, -7.0F),
                rotL(0.16F, -3.77F, 0.0F, -7.0F),
                rotL(0.18F, -2.262F, 0.0F, -7.0F),
                rotL(0.2F, -0.647F, 0.0F, -7.0F),
                rotL(0.22F, 1.056F, 0.0F, -7.0F),
                rotL(0.24F, 2.823F, 0.0F, -7.0F),
                rotL(0.26F, 4.631F, 0.0F, -7.0F),
                rotL(0.28F, 6.457F, 0.0F, -7.0F),
                rotL(0.3F, 8.277F, 0.0F, -7.0F),
                rotL(0.32F, 10.068F, 0.0F, -7.0F),
                rotL(0.34F, 11.805F, 0.0F, -7.0F),
                rotL(0.36F, 13.467F, 0.0F, -7.0F),
                rotL(0.38F, 15.031F, 0.0F, -7.0F),
                rotL(0.4F, 16.478F, 0.0F, -7.0F),
                rotL(0.42F, 17.788F, 0.0F, -7.0F),
                rotL(0.44F, 18.944F, 0.0F, -7.0F),
                rotL(0.46F, 19.932F, 0.0F, -7.0F),
                rotL(0.48F, 20.738F, 0.0F, -7.0F),
                rotL(0.5F, 21.352F, 0.0F, -7.0F),
                rotL(0.52F, 21.766F, 0.0F, -7.0F),
                rotL(0.54F, 21.974F, 0.0F, -7.0F),
                rotL(0.56F, 21.806F, 0.0F, -7.0F),
                rotL(0.58F, 21.108F, 0.0F, -7.0F),
                rotL(0.6F, 20.12F, 0.0F, -7.0F),
                rotL(0.62F, 18.893F, 0.0F, -7.0F),
                rotL(0.64F, 17.461F, 0.0F, -7.0F),
                rotL(0.66F, 15.856F, 0.0F, -7.0F),
                rotL(0.68F, 14.109F, 0.0F, -7.0F),
                rotL(0.7F, 12.25F, 0.0F, -7.0F),
                rotL(0.72F, 10.31F, 0.0F, -7.0F),
                rotL(0.74F, 8.32F, 0.0F, -7.0F),
                rotL(0.76F, 6.311F, 0.0F, -7.0F),
                rotL(0.78F, 4.313F, 0.0F, -7.0F),
                rotL(0.8F, 2.353F, 0.0F, -7.0F),
                rotL(0.82F, 0.46F, 0.0F, -7.0F),
                rotL(0.84F, -1.342F, 0.0F, -7.0F),
                rotL(0.86F, -3.028F, 0.0F, -7.0F),
                rotL(0.88F, -4.58F, 0.0F, -7.0F),
                rotL(0.9F, -5.977F, 0.0F, -7.0F),
                rotL(0.92F, -7.205F, 0.0F, -7.0F),
                rotL(0.94F, -8.253F, 0.0F, -7.0F),
                rotL(0.96F, -9.111F, 0.0F, -7.0F),
                rotL(0.98F, -9.774F, 0.0F, -7.0F)
            ));
        }
        private static void ch_21_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -10.242F, 0.0F, -7.0F),
                rotL(1.02F, -10.516F, 0.0F, -7.0F),
                rotL(1.04F, -10.605F, 0.0F, -7.0F),
                rotL(1.06F, -10.522F, 0.0F, -7.0F),
                rotL(1.08F, -10.293F, 0.0F, -7.0F),
                rotL(1.1F, -10.0F, 0.0F, -7.0F)
            ));
        }
        private static void ch_21(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(56);
            ch_21_p0(kfs);
            ch_21_p1(kfs);
            b.addAnimation("paw_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_22_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 28.0F, -17.0F, -6.0F),
                rotL(0.02F, 27.857F, -16.961F, -6.0F),
                rotL(0.04F, 27.428F, -16.844F, -6.0F),
                rotL(0.06F, 26.721F, -16.651F, -6.0F),
                rotL(0.08F, 25.743F, -16.384F, -6.0F),
                rotL(0.1F, 24.508F, -16.047F, -6.0F),
                rotL(0.12F, 23.031F, -15.645F, -6.0F),
                rotL(0.14F, 21.333F, -15.182F, -6.0F),
                rotL(0.16F, 19.434F, -14.664F, -6.0F),
                rotL(0.18F, 17.361F, -14.098F, -6.0F),
                rotL(0.2F, 15.139F, -13.492F, -6.0F),
                rotL(0.22F, 12.798F, -12.854F, -6.0F),
                rotL(0.24F, 10.369F, -12.191F, -6.0F),
                rotL(0.26F, 7.883F, -11.514F, -6.0F),
                rotL(0.28F, 5.372F, -10.829F, -6.0F),
                rotL(0.3F, 2.869F, -10.146F, -6.0F),
                rotL(0.32F, 0.407F, -9.475F, -6.0F),
                rotL(0.34F, -1.982F, -8.823F, -6.0F),
                rotL(0.36F, -4.267F, -8.2F, -6.0F),
                rotL(0.38F, -6.418F, -7.613F, -6.0F),
                rotL(0.4F, -8.407F, -7.071F, -6.0F),
                rotL(0.42F, -10.208F, -6.58F, -6.0F),
                rotL(0.44F, -11.798F, -6.146F, -6.0F),
                rotL(0.46F, -13.156F, -5.776F, -6.0F),
                rotL(0.48F, -14.265F, -5.473F, -6.0F),
                rotL(0.5F, -15.109F, -5.243F, -6.0F),
                rotL(0.52F, -15.678F, -5.088F, -6.0F),
                rotL(0.54F, -15.964F, -5.01F, -6.0F),
                rotL(0.56F, -15.964F, -5.01F, -6.112F),
                rotL(0.58F, -15.678F, -5.088F, -6.438F),
                rotL(0.6F, -15.109F, -5.243F, -6.821F),
                rotL(0.62F, -14.265F, -5.473F, -7.23F),
                rotL(0.64F, -13.156F, -5.776F, -7.647F),
                rotL(0.66F, -11.798F, -6.146F, -8.059F),
                rotL(0.68F, -10.208F, -6.58F, -8.453F),
                rotL(0.7F, -8.407F, -7.071F, -8.819F),
                rotL(0.72F, -6.418F, -7.613F, -9.147F),
                rotL(0.74F, -4.267F, -8.2F, -9.431F),
                rotL(0.76F, -1.982F, -8.823F, -9.662F),
                rotL(0.78F, 0.407F, -9.475F, -9.836F),
                rotL(0.8F, 2.869F, -10.146F, -9.949F),
                rotL(0.82F, 5.372F, -10.829F, -9.998F),
                rotL(0.84F, 7.883F, -11.514F, -9.982F),
                rotL(0.86F, 10.369F, -12.191F, -9.901F),
                rotL(0.88F, 12.798F, -12.854F, -9.757F),
                rotL(0.9F, 15.139F, -13.492F, -9.553F),
                rotL(0.92F, 17.361F, -14.098F, -9.295F),
                rotL(0.94F, 19.434F, -14.664F, -8.988F),
                rotL(0.96F, 21.333F, -15.182F, -8.64F),
                rotL(0.98F, 23.031F, -15.645F, -8.258F)
            ));
        }
        private static void ch_22_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 24.508F, -16.047F, -7.854F),
                rotL(1.02F, 25.743F, -16.384F, -7.438F),
                rotL(1.04F, 26.721F, -16.651F, -7.023F),
                rotL(1.06F, 27.428F, -16.844F, -6.625F),
                rotL(1.08F, 27.857F, -16.961F, -6.265F),
                rotL(1.1F, 28.0F, -17.0F, -6.0F)
            ));
        }
        private static void ch_22(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(56);
            ch_22_p0(kfs);
            ch_22_p1(kfs);
            b.addAnimation("leg_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_23(AnimationDefinition.Builder b) {
            b.addAnimation("shin_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -8.0F, 0.0F, 0.0F),
                rotL(0.54F, -8.0F, 0.0F, 0.0F),
                rotL(0.56F, -7.442F, 0.0F, 0.0F),
                rotL(0.58F, -5.808F, 0.0F, 0.0F),
                rotL(0.6F, -3.895F, 0.0F, 0.0F),
                rotL(0.62F, -1.85F, 0.0F, 0.0F),
                rotL(0.64F, 0.235F, 0.0F, 0.0F),
                rotL(0.66F, 2.293F, 0.0F, 0.0F),
                rotL(0.68F, 4.263F, 0.0F, 0.0F),
                rotL(0.7F, 6.093F, 0.0F, 0.0F),
                rotL(0.72F, 7.737F, 0.0F, 0.0F),
                rotL(0.74F, 9.154F, 0.0F, 0.0F),
                rotL(0.76F, 10.311F, 0.0F, 0.0F),
                rotL(0.78F, 11.182F, 0.0F, 0.0F),
                rotL(0.8F, 11.746F, 0.0F, 0.0F),
                rotL(0.82F, 11.99F, 0.0F, 0.0F),
                rotL(0.84F, 11.908F, 0.0F, 0.0F),
                rotL(0.86F, 11.503F, 0.0F, 0.0F),
                rotL(0.88F, 10.784F, 0.0F, 0.0F),
                rotL(0.9F, 9.767F, 0.0F, 0.0F),
                rotL(0.92F, 8.476F, 0.0F, 0.0F),
                rotL(0.94F, 6.941F, 0.0F, 0.0F),
                rotL(0.96F, 5.199F, 0.0F, 0.0F),
                rotL(0.98F, 3.293F, 0.0F, 0.0F),
                rotL(1.0F, 1.272F, 0.0F, 0.0F),
                rotL(1.04F, -2.883F, 0.0F, 0.0F),
                rotL(1.06F, -4.875F, 0.0F, 0.0F),
                rotL(1.08F, -6.675F, 0.0F, 0.0F),
                rotL(1.1F, -8.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_24_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -20.0F, 0.0F, 6.0F),
                rotL(0.02F, -19.896F, 0.0F, 6.0F),
                rotL(0.04F, -19.584F, 0.0F, 6.0F),
                rotL(0.06F, -19.07F, 0.0F, 6.0F),
                rotL(0.08F, -18.358F, 0.0F, 6.0F),
                rotL(0.1F, -17.46F, 0.0F, 6.0F),
                rotL(0.12F, -16.386F, 0.0F, 6.0F),
                rotL(0.14F, -15.151F, 0.0F, 6.0F),
                rotL(0.16F, -13.77F, 0.0F, 6.0F),
                rotL(0.18F, -12.262F, 0.0F, 6.0F),
                rotL(0.2F, -10.647F, 0.0F, 6.0F),
                rotL(0.22F, -8.944F, 0.0F, 6.0F),
                rotL(0.24F, -7.177F, 0.0F, 6.0F),
                rotL(0.26F, -5.369F, 0.0F, 6.0F),
                rotL(0.28F, -3.543F, 0.0F, 6.0F),
                rotL(0.3F, -1.723F, 0.0F, 6.0F),
                rotL(0.32F, 0.068F, 0.0F, 6.0F),
                rotL(0.34F, 1.805F, 0.0F, 6.0F),
                rotL(0.36F, 3.467F, 0.0F, 6.0F),
                rotL(0.38F, 5.031F, 0.0F, 6.0F),
                rotL(0.4F, 6.478F, 0.0F, 6.0F),
                rotL(0.42F, 7.788F, 0.0F, 6.0F),
                rotL(0.44F, 8.944F, 0.0F, 6.0F),
                rotL(0.46F, 9.932F, 0.0F, 6.0F),
                rotL(0.48F, 10.738F, 0.0F, 6.0F),
                rotL(0.5F, 11.352F, 0.0F, 6.0F),
                rotL(0.52F, 11.766F, 0.0F, 6.0F),
                rotL(0.54F, 11.974F, 0.0F, 6.0F),
                rotL(0.56F, 12.141F, 0.0F, 6.0F),
                rotL(0.58F, 12.423F, 0.0F, 6.0F),
                rotL(0.6F, 12.583F, 0.0F, 6.0F),
                rotL(0.62F, 12.583F, 0.0F, 6.0F),
                rotL(0.64F, 12.403F, 0.0F, 6.0F),
                rotL(0.66F, 12.032F, 0.0F, 6.0F),
                rotL(0.68F, 11.467F, 0.0F, 6.0F),
                rotL(0.7F, 10.706F, 0.0F, 6.0F),
                rotL(0.72F, 9.752F, 0.0F, 6.0F),
                rotL(0.74F, 8.613F, 0.0F, 6.0F),
                rotL(0.76F, 7.298F, 0.0F, 6.0F),
                rotL(0.78F, 5.822F, 0.0F, 6.0F),
                rotL(0.8F, 4.201F, 0.0F, 6.0F),
                rotL(0.82F, 2.454F, 0.0F, 6.0F),
                rotL(0.84F, 0.603F, 0.0F, 6.0F),
                rotL(0.86F, -1.327F, 0.0F, 6.0F),
                rotL(0.88F, -3.309F, 0.0F, 6.0F),
                rotL(0.92F, -7.32F, 0.0F, 6.0F),
                rotL(0.94F, -9.288F, 0.0F, 6.0F),
                rotL(0.96F, -11.191F, 0.0F, 6.0F),
                rotL(0.98F, -12.998F, 0.0F, 6.0F),
                rotL(1.0F, -14.678F, 0.0F, 6.0F)
            ));
        }
        private static void ch_24_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.02F, -16.201F, 0.0F, 6.0F),
                rotL(1.04F, -17.534F, 0.0F, 6.0F),
                rotL(1.06F, -18.647F, 0.0F, 6.0F),
                rotL(1.08F, -19.498F, 0.0F, 6.0F),
                rotL(1.1F, -20.0F, 0.0F, 6.0F)
            ));
        }
        private static void ch_24(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(55);
            ch_24_p0(kfs);
            ch_24_p1(kfs);
            b.addAnimation("paw_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_25_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, -16.0F, 5.0F, 6.0F),
                rotL(0.02F, -15.857F, 5.039F, 6.265F),
                rotL(0.04F, -15.428F, 5.156F, 6.625F),
                rotL(0.06F, -14.721F, 5.349F, 7.023F),
                rotL(0.08F, -13.743F, 5.616F, 7.438F),
                rotL(0.1F, -12.508F, 5.952F, 7.854F),
                rotL(0.12F, -11.031F, 6.355F, 8.258F),
                rotL(0.14F, -9.333F, 6.818F, 8.64F),
                rotL(0.16F, -7.434F, 7.336F, 8.988F),
                rotL(0.18F, -5.361F, 7.902F, 9.295F),
                rotL(0.2F, -3.139F, 8.508F, 9.553F),
                rotL(0.22F, -0.798F, 9.146F, 9.757F),
                rotL(0.24F, 1.631F, 9.809F, 9.901F),
                rotL(0.26F, 4.117F, 10.486F, 9.982F),
                rotL(0.28F, 6.628F, 11.171F, 9.998F),
                rotL(0.3F, 9.131F, 11.854F, 9.949F),
                rotL(0.32F, 11.593F, 12.525F, 9.836F),
                rotL(0.34F, 13.982F, 13.177F, 9.662F),
                rotL(0.36F, 16.267F, 13.8F, 9.431F),
                rotL(0.38F, 18.418F, 14.387F, 9.147F),
                rotL(0.4F, 20.407F, 14.929F, 8.819F),
                rotL(0.42F, 22.208F, 15.42F, 8.453F),
                rotL(0.44F, 23.798F, 15.854F, 8.059F),
                rotL(0.46F, 25.156F, 16.224F, 7.647F),
                rotL(0.48F, 26.265F, 16.527F, 7.23F),
                rotL(0.5F, 27.109F, 16.757F, 6.821F),
                rotL(0.52F, 27.678F, 16.912F, 6.438F),
                rotL(0.54F, 27.964F, 16.99F, 6.112F),
                rotL(0.56F, 27.964F, 16.99F, 6.0F),
                rotL(0.58F, 27.678F, 16.912F, 6.0F),
                rotL(0.6F, 27.109F, 16.757F, 6.0F),
                rotL(0.62F, 26.265F, 16.527F, 6.0F),
                rotL(0.64F, 25.156F, 16.224F, 6.0F),
                rotL(0.66F, 23.798F, 15.854F, 6.0F),
                rotL(0.68F, 22.208F, 15.42F, 6.0F),
                rotL(0.7F, 20.407F, 14.929F, 6.0F),
                rotL(0.72F, 18.418F, 14.387F, 6.0F),
                rotL(0.74F, 16.267F, 13.8F, 6.0F),
                rotL(0.76F, 13.982F, 13.177F, 6.0F),
                rotL(0.78F, 11.593F, 12.525F, 6.0F),
                rotL(0.8F, 9.131F, 11.854F, 6.0F),
                rotL(0.82F, 6.628F, 11.171F, 6.0F),
                rotL(0.84F, 4.117F, 10.486F, 6.0F),
                rotL(0.86F, 1.631F, 9.809F, 6.0F),
                rotL(0.88F, -0.798F, 9.146F, 6.0F),
                rotL(0.9F, -3.139F, 8.508F, 6.0F),
                rotL(0.92F, -5.361F, 7.902F, 6.0F),
                rotL(0.94F, -7.434F, 7.336F, 6.0F),
                rotL(0.96F, -9.333F, 6.818F, 6.0F),
                rotL(0.98F, -11.031F, 6.355F, 6.0F)
            ));
        }
        private static void ch_25_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -12.508F, 5.952F, 6.0F),
                rotL(1.02F, -13.743F, 5.616F, 6.0F),
                rotL(1.04F, -14.721F, 5.349F, 6.0F),
                rotL(1.06F, -15.428F, 5.156F, 6.0F),
                rotL(1.08F, -15.857F, 5.039F, 6.0F),
                rotL(1.1F, -16.0F, 5.0F, 6.0F)
            ));
        }
        private static void ch_25(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(56);
            ch_25_p0(kfs);
            ch_25_p1(kfs);
            b.addAnimation("leg_br", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_26(AnimationDefinition.Builder b) {
            b.addAnimation("shin_br", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -8.0F, 0.0F, 0.0F),
                rotL(0.02F, -6.675F, 0.0F, 0.0F),
                rotL(0.04F, -4.875F, 0.0F, 0.0F),
                rotL(0.06F, -2.883F, 0.0F, 0.0F),
                rotL(0.08F, -0.808F, 0.0F, 0.0F),
                rotL(0.1F, 1.272F, 0.0F, 0.0F),
                rotL(0.12F, 3.293F, 0.0F, 0.0F),
                rotL(0.14F, 5.199F, 0.0F, 0.0F),
                rotL(0.16F, 6.941F, 0.0F, 0.0F),
                rotL(0.18F, 8.476F, 0.0F, 0.0F),
                rotL(0.2F, 9.767F, 0.0F, 0.0F),
                rotL(0.22F, 10.784F, 0.0F, 0.0F),
                rotL(0.24F, 11.503F, 0.0F, 0.0F),
                rotL(0.26F, 11.908F, 0.0F, 0.0F),
                rotL(0.28F, 11.99F, 0.0F, 0.0F),
                rotL(0.3F, 11.746F, 0.0F, 0.0F),
                rotL(0.32F, 11.182F, 0.0F, 0.0F),
                rotL(0.34F, 10.311F, 0.0F, 0.0F),
                rotL(0.36F, 9.154F, 0.0F, 0.0F),
                rotL(0.38F, 7.737F, 0.0F, 0.0F),
                rotL(0.4F, 6.093F, 0.0F, 0.0F),
                rotL(0.42F, 4.263F, 0.0F, 0.0F),
                rotL(0.44F, 2.293F, 0.0F, 0.0F),
                rotL(0.46F, 0.235F, 0.0F, 0.0F),
                rotL(0.48F, -1.85F, 0.0F, 0.0F),
                rotL(0.5F, -3.895F, 0.0F, 0.0F),
                rotL(0.52F, -5.808F, 0.0F, 0.0F),
                rotL(0.54F, -7.442F, 0.0F, 0.0F),
                rotL(0.56F, -8.0F, 0.0F, 0.0F),
                rotL(1.1F, -8.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_27_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 12.0F, 0.0F, -6.0F),
                rotL(0.02F, 12.293F, 0.0F, -6.0F),
                rotL(0.04F, 12.522F, 0.0F, -6.0F),
                rotL(0.06F, 12.605F, 0.0F, -6.0F),
                rotL(0.08F, 12.516F, 0.0F, -6.0F),
                rotL(0.1F, 12.242F, 0.0F, -6.0F),
                rotL(0.12F, 11.774F, 0.0F, -6.0F),
                rotL(0.14F, 11.111F, 0.0F, -6.0F),
                rotL(0.16F, 10.253F, 0.0F, -6.0F),
                rotL(0.18F, 9.205F, 0.0F, -6.0F),
                rotL(0.2F, 7.977F, 0.0F, -6.0F),
                rotL(0.22F, 6.58F, 0.0F, -6.0F),
                rotL(0.24F, 5.028F, 0.0F, -6.0F),
                rotL(0.26F, 3.342F, 0.0F, -6.0F),
                rotL(0.28F, 1.54F, 0.0F, -6.0F),
                rotL(0.3F, -0.353F, 0.0F, -6.0F),
                rotL(0.32F, -2.313F, 0.0F, -6.0F),
                rotL(0.34F, -4.311F, 0.0F, -6.0F),
                rotL(0.36F, -6.321F, 0.0F, -6.0F),
                rotL(0.38F, -8.31F, 0.0F, -6.0F),
                rotL(0.4F, -10.25F, 0.0F, -6.0F),
                rotL(0.42F, -12.109F, 0.0F, -6.0F),
                rotL(0.44F, -13.856F, 0.0F, -6.0F),
                rotL(0.46F, -15.461F, 0.0F, -6.0F),
                rotL(0.48F, -16.893F, 0.0F, -6.0F),
                rotL(0.5F, -18.12F, 0.0F, -6.0F),
                rotL(0.52F, -19.108F, 0.0F, -6.0F),
                rotL(0.54F, -19.806F, 0.0F, -6.0F),
                rotL(0.56F, -19.974F, 0.0F, -6.0F),
                rotL(0.58F, -19.766F, 0.0F, -6.0F),
                rotL(0.6F, -19.352F, 0.0F, -6.0F),
                rotL(0.62F, -18.738F, 0.0F, -6.0F),
                rotL(0.64F, -17.932F, 0.0F, -6.0F),
                rotL(0.66F, -16.944F, 0.0F, -6.0F),
                rotL(0.68F, -15.788F, 0.0F, -6.0F),
                rotL(0.7F, -14.478F, 0.0F, -6.0F),
                rotL(0.72F, -13.031F, 0.0F, -6.0F),
                rotL(0.74F, -11.467F, 0.0F, -6.0F),
                rotL(0.76F, -9.805F, 0.0F, -6.0F),
                rotL(0.78F, -8.068F, 0.0F, -6.0F),
                rotL(0.8F, -6.277F, 0.0F, -6.0F),
                rotL(0.82F, -4.457F, 0.0F, -6.0F),
                rotL(0.84F, -2.631F, 0.0F, -6.0F),
                rotL(0.86F, -0.823F, 0.0F, -6.0F),
                rotL(0.88F, 0.944F, 0.0F, -6.0F),
                rotL(0.9F, 2.647F, 0.0F, -6.0F),
                rotL(0.92F, 4.262F, 0.0F, -6.0F),
                rotL(0.94F, 5.77F, 0.0F, -6.0F),
                rotL(0.96F, 7.151F, 0.0F, -6.0F),
                rotL(0.98F, 8.386F, 0.0F, -6.0F)
            ));
        }
        private static void ch_27_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 9.46F, 0.0F, -6.0F),
                rotL(1.02F, 10.358F, 0.0F, -6.0F),
                rotL(1.04F, 11.069F, 0.0F, -6.0F),
                rotL(1.06F, 11.584F, 0.0F, -6.0F),
                rotL(1.08F, 11.896F, 0.0F, -6.0F),
                rotL(1.1F, 12.0F, 0.0F, -6.0F)
            ));
        }
        private static void ch_27(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(56);
            ch_27_p0(kfs);
            ch_27_p1(kfs);
            b.addAnimation("paw_br", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        static AnimationDefinition create() {
            AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(1.1F).looping();
            ch_0(b);
            ch_1(b);
            ch_2(b);
            ch_3(b);
            ch_4(b);
            ch_5(b);
            ch_6(b);
            ch_7(b);
            ch_8(b);
            ch_9(b);
            ch_10(b);
            ch_11(b);
            ch_12(b);
            ch_13(b);
            ch_14(b);
            ch_15(b);
            ch_16(b);
            ch_17(b);
            ch_18(b);
            ch_19(b);
            ch_20(b);
            ch_21(b);
            ch_22(b);
            ch_23(b);
            ch_24(b);
            ch_25(b);
            ch_26(b);
            ch_27(b);
            return b.build();
        }
    }

    private static final class ClimbLedgeAnimBuilder {
        private static void ch_0(AnimationDefinition.Builder b) {
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -62.0F, 0.0F, 0.0F),
                rotL(0.02F, -61.207F, 0.0F, 0.0F),
                rotL(0.04F, -60.029F, 0.0F, 0.0F),
                rotL(0.06F, -58.499F, 0.0F, 0.0F),
                rotL(0.08F, -56.65F, 0.0F, 0.0F),
                rotL(0.1F, -54.517F, 0.0F, 0.0F),
                rotL(0.12F, -52.133F, 0.0F, 0.0F),
                rotL(0.14F, -49.534F, 0.0F, 0.0F),
                rotL(0.16F, -46.754F, 0.0F, 0.0F),
                rotL(0.18F, -43.825F, 0.0F, 0.0F),
                rotL(0.2F, -40.783F, 0.0F, 0.0F),
                rotL(0.22F, -37.66F, 0.0F, 0.0F),
                rotL(0.24F, -34.489F, 0.0F, 0.0F),
                rotL(0.26F, -31.301F, 0.0F, 0.0F),
                rotL(0.28F, -28.127F, 0.0F, 0.0F),
                rotL(0.3F, -24.997F, 0.0F, 0.0F),
                rotL(0.32F, -21.939F, 0.0F, 0.0F),
                rotL(0.34F, -18.981F, 0.0F, 0.0F),
                rotL(0.36F, -16.15F, 0.0F, 0.0F),
                rotL(0.38F, -13.47F, 0.0F, 0.0F),
                rotL(0.4F, -10.964F, 0.0F, 0.0F),
                rotL(0.42F, -8.654F, 0.0F, 0.0F),
                rotL(0.44F, -6.561F, 0.0F, 0.0F),
                rotL(0.46F, -4.701F, 0.0F, 0.0F),
                rotL(0.48F, -3.09F, 0.0F, 0.0F),
                rotL(0.5F, -1.743F, 0.0F, 0.0F),
                rotL(0.52F, -0.669F, 0.0F, 0.0F),
                rotL(0.54F, 0.125F, 0.0F, 0.0F),
                rotL(0.56F, 0.634F, 0.0F, 0.0F),
                rotL(0.58F, 0.862F, 0.0F, 0.0F),
                rotL(0.6F, 0.815F, 0.0F, 0.0F),
                rotL(0.62F, 0.514F, 0.0F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_1(AnimationDefinition.Builder b) {
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                posL(0.0F, 0.0F, 1.2F, 1.6F),
                posL(0.02F, 0.0F, 1.309F, 1.517F),
                posL(0.04F, 0.0F, 1.411F, 1.426F),
                posL(0.06F, 0.0F, 1.504F, 1.328F),
                posL(0.08F, 0.0F, 1.589F, 1.225F),
                posL(0.1F, 0.0F, 1.663F, 1.118F),
                posL(0.12F, 0.0F, 1.728F, 1.008F),
                posL(0.14F, 0.0F, 1.782F, 0.896F),
                posL(0.16F, 0.0F, 1.826F, 0.784F),
                posL(0.18F, 0.0F, 1.858F, 0.673F),
                posL(0.2F, 0.0F, 1.878F, 0.564F),
                posL(0.22F, 0.0F, 1.886F, 0.457F),
                posL(0.24F, 0.0F, 1.883F, 0.355F),
                posL(0.26F, 0.0F, 1.867F, 0.257F),
                posL(0.28F, 0.0F, 1.84F, 0.165F),
                posL(0.3F, 0.0F, 1.801F, 0.079F),
                posL(0.32F, 0.0F, 1.75F, 0.0F),
                posL(0.34F, 0.0F, 1.688F, -0.071F),
                posL(0.36F, 0.0F, 1.616F, -0.134F),
                posL(0.38F, 0.0F, 1.534F, -0.188F),
                posL(0.4F, 0.0F, 1.442F, -0.233F),
                posL(0.42F, 0.0F, 1.342F, -0.268F),
                posL(0.44F, 0.0F, 1.234F, -0.294F),
                posL(0.46F, 0.0F, 1.12F, -0.31F),
                posL(0.48F, 0.0F, 1.001F, -0.316F),
                posL(0.5F, 0.0F, 0.877F, -0.311F),
                posL(0.52F, 0.0F, 0.75F, -0.297F),
                posL(0.54F, 0.0F, 0.621F, -0.272F),
                posL(0.56F, 0.0F, 0.492F, -0.237F),
                posL(0.58F, 0.0F, 0.363F, -0.193F),
                posL(0.6F, 0.0F, 0.238F, -0.138F),
                posL(0.62F, 0.0F, 0.116F, -0.074F),
                posL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_2(AnimationDefinition.Builder b) {
            b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, 1.372F, 0.0F, 0.0F),
                rotL(0.04F, 2.731F, 0.0F, 0.0F),
                rotL(0.06F, 4.064F, 0.0F, 0.0F),
                rotL(0.08F, 5.358F, 0.0F, 0.0F),
                rotL(0.1F, 6.6F, 0.0F, 0.0F),
                rotL(0.12F, 7.778F, 0.0F, 0.0F),
                rotL(0.14F, 8.882F, 0.0F, 0.0F),
                rotL(0.16F, 9.899F, 0.0F, 0.0F),
                rotL(0.18F, 10.822F, 0.0F, 0.0F),
                rotL(0.2F, 11.641F, 0.0F, 0.0F),
                rotL(0.22F, 12.347F, 0.0F, 0.0F),
                rotL(0.24F, 12.934F, 0.0F, 0.0F),
                rotL(0.26F, 13.397F, 0.0F, 0.0F),
                rotL(0.28F, 13.731F, 0.0F, 0.0F),
                rotL(0.3F, 13.933F, 0.0F, 0.0F),
                rotL(0.32F, 14.0F, 0.0F, 0.0F),
                rotL(0.34F, 13.933F, 0.0F, 0.0F),
                rotL(0.36F, 13.731F, 0.0F, 0.0F),
                rotL(0.38F, 13.397F, 0.0F, 0.0F),
                rotL(0.4F, 12.934F, 0.0F, 0.0F),
                rotL(0.42F, 12.347F, 0.0F, 0.0F),
                rotL(0.44F, 11.641F, 0.0F, 0.0F),
                rotL(0.46F, 10.822F, 0.0F, 0.0F),
                rotL(0.48F, 9.899F, 0.0F, 0.0F),
                rotL(0.5F, 8.882F, 0.0F, 0.0F),
                rotL(0.52F, 7.778F, 0.0F, 0.0F),
                rotL(0.54F, 6.6F, 0.0F, 0.0F),
                rotL(0.56F, 5.358F, 0.0F, 0.0F),
                rotL(0.58F, 4.064F, 0.0F, 0.0F),
                rotL(0.6F, 2.731F, 0.0F, 0.0F),
                rotL(0.62F, 1.372F, 0.0F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_3(AnimationDefinition.Builder b) {
            b.addAnimation("mid_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.784F, 0.0F, 0.0F),
                rotL(0.04F, -1.561F, 0.0F, 0.0F),
                rotL(0.06F, -2.322F, 0.0F, 0.0F),
                rotL(0.08F, -3.062F, 0.0F, 0.0F),
                rotL(0.1F, -3.771F, 0.0F, 0.0F),
                rotL(0.12F, -4.445F, 0.0F, 0.0F),
                rotL(0.14F, -5.075F, 0.0F, 0.0F),
                rotL(0.16F, -5.657F, 0.0F, 0.0F),
                rotL(0.18F, -6.184F, 0.0F, 0.0F),
                rotL(0.2F, -6.652F, 0.0F, 0.0F),
                rotL(0.22F, -7.055F, 0.0F, 0.0F),
                rotL(0.24F, -7.391F, 0.0F, 0.0F),
                rotL(0.26F, -7.655F, 0.0F, 0.0F),
                rotL(0.28F, -7.846F, 0.0F, 0.0F),
                rotL(0.3F, -7.962F, 0.0F, 0.0F),
                rotL(0.32F, -8.0F, 0.0F, 0.0F),
                rotL(0.34F, -7.962F, 0.0F, 0.0F),
                rotL(0.36F, -7.846F, 0.0F, 0.0F),
                rotL(0.38F, -7.655F, 0.0F, 0.0F),
                rotL(0.4F, -7.391F, 0.0F, 0.0F),
                rotL(0.42F, -7.055F, 0.0F, 0.0F),
                rotL(0.44F, -6.652F, 0.0F, 0.0F),
                rotL(0.46F, -6.184F, 0.0F, 0.0F),
                rotL(0.48F, -5.657F, 0.0F, 0.0F),
                rotL(0.5F, -5.075F, 0.0F, 0.0F),
                rotL(0.52F, -4.445F, 0.0F, 0.0F),
                rotL(0.54F, -3.771F, 0.0F, 0.0F),
                rotL(0.56F, -3.062F, 0.0F, 0.0F),
                rotL(0.58F, -2.322F, 0.0F, 0.0F),
                rotL(0.6F, -1.561F, 0.0F, 0.0F),
                rotL(0.62F, -0.784F, 0.0F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_4(AnimationDefinition.Builder b) {
            b.addAnimation("pelvis_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.98F, 0.0F, 0.0F),
                rotL(0.04F, -1.951F, 0.0F, 0.0F),
                rotL(0.06F, -2.903F, 0.0F, 0.0F),
                rotL(0.08F, -3.827F, 0.0F, 0.0F),
                rotL(0.1F, -4.714F, 0.0F, 0.0F),
                rotL(0.12F, -5.556F, 0.0F, 0.0F),
                rotL(0.14F, -6.344F, 0.0F, 0.0F),
                rotL(0.16F, -7.071F, 0.0F, 0.0F),
                rotL(0.18F, -7.73F, 0.0F, 0.0F),
                rotL(0.2F, -8.315F, 0.0F, 0.0F),
                rotL(0.22F, -8.819F, 0.0F, 0.0F),
                rotL(0.24F, -9.239F, 0.0F, 0.0F),
                rotL(0.26F, -9.569F, 0.0F, 0.0F),
                rotL(0.28F, -9.808F, 0.0F, 0.0F),
                rotL(0.3F, -9.952F, 0.0F, 0.0F),
                rotL(0.32F, -10.0F, 0.0F, 0.0F),
                rotL(0.34F, -9.952F, 0.0F, 0.0F),
                rotL(0.36F, -9.808F, 0.0F, 0.0F),
                rotL(0.38F, -9.569F, 0.0F, 0.0F),
                rotL(0.4F, -9.239F, 0.0F, 0.0F),
                rotL(0.42F, -8.819F, 0.0F, 0.0F),
                rotL(0.44F, -8.315F, 0.0F, 0.0F),
                rotL(0.46F, -7.73F, 0.0F, 0.0F),
                rotL(0.48F, -7.071F, 0.0F, 0.0F),
                rotL(0.5F, -6.344F, 0.0F, 0.0F),
                rotL(0.52F, -5.556F, 0.0F, 0.0F),
                rotL(0.54F, -4.714F, 0.0F, 0.0F),
                rotL(0.56F, -3.827F, 0.0F, 0.0F),
                rotL(0.58F, -2.903F, 0.0F, 0.0F),
                rotL(0.6F, -1.951F, 0.0F, 0.0F),
                rotL(0.62F, -0.98F, 0.0F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_5(AnimationDefinition.Builder b) {
            b.addAnimation("neck_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 14.0F, 0.0F, 0.0F),
                rotL(0.02F, 14.548F, 0.0F, 0.0F),
                rotL(0.04F, 15.013F, 0.0F, 0.0F),
                rotL(0.06F, 15.396F, 0.0F, 0.0F),
                rotL(0.08F, 15.694F, 0.0F, 0.0F),
                rotL(0.1F, 15.91F, 0.0F, 0.0F),
                rotL(0.12F, 16.041F, 0.0F, 0.0F),
                rotL(0.14F, 16.09F, 0.0F, 0.0F),
                rotL(0.16F, 16.055F, 0.0F, 0.0F),
                rotL(0.18F, 15.939F, 0.0F, 0.0F),
                rotL(0.2F, 15.742F, 0.0F, 0.0F),
                rotL(0.22F, 15.466F, 0.0F, 0.0F),
                rotL(0.24F, 15.114F, 0.0F, 0.0F),
                rotL(0.26F, 14.687F, 0.0F, 0.0F),
                rotL(0.28F, 14.19F, 0.0F, 0.0F),
                rotL(0.3F, 13.627F, 0.0F, 0.0F),
                rotL(0.32F, 13.0F, 0.0F, 0.0F),
                rotL(0.34F, 12.316F, 0.0F, 0.0F),
                rotL(0.36F, 11.579F, 0.0F, 0.0F),
                rotL(0.38F, 10.796F, 0.0F, 0.0F),
                rotL(0.4F, 9.973F, 0.0F, 0.0F),
                rotL(0.42F, 9.117F, 0.0F, 0.0F),
                rotL(0.44F, 8.236F, 0.0F, 0.0F),
                rotL(0.46F, 7.337F, 0.0F, 0.0F),
                rotL(0.5F, 5.523F, 0.0F, 0.0F),
                rotL(0.52F, 4.625F, 0.0F, 0.0F),
                rotL(0.54F, 3.747F, 0.0F, 0.0F),
                rotL(0.56F, 2.898F, 0.0F, 0.0F),
                rotL(0.58F, 2.088F, 0.0F, 0.0F),
                rotL(0.6F, 1.328F, 0.0F, 0.0F),
                rotL(0.62F, 0.628F, 0.0F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_6(AnimationDefinition.Builder b) {
            b.addAnimation("head_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 12.0F, 0.0F, 0.0F),
                rotL(0.02F, 11.476F, 0.0F, 0.0F),
                rotL(0.04F, 10.89F, 0.0F, 0.0F),
                rotL(0.06F, 10.252F, 0.0F, 0.0F),
                rotL(0.08F, 9.571F, 0.0F, 0.0F),
                rotL(0.1F, 8.856F, 0.0F, 0.0F),
                rotL(0.12F, 8.115F, 0.0F, 0.0F),
                rotL(0.14F, 7.357F, 0.0F, 0.0F),
                rotL(0.18F, 5.821F, 0.0F, 0.0F),
                rotL(0.2F, 5.059F, 0.0F, 0.0F),
                rotL(0.22F, 4.311F, 0.0F, 0.0F),
                rotL(0.24F, 3.584F, 0.0F, 0.0F),
                rotL(0.26F, 2.883F, 0.0F, 0.0F),
                rotL(0.28F, 2.215F, 0.0F, 0.0F),
                rotL(0.3F, 1.586F, 0.0F, 0.0F),
                rotL(0.32F, 1.0F, 0.0F, 0.0F),
                rotL(0.34F, 0.462F, 0.0F, 0.0F),
                rotL(0.36F, -0.023F, 0.0F, 0.0F),
                rotL(0.38F, -0.452F, 0.0F, 0.0F),
                rotL(0.4F, -0.823F, 0.0F, 0.0F),
                rotL(0.42F, -1.131F, 0.0F, 0.0F),
                rotL(0.44F, -1.374F, 0.0F, 0.0F),
                rotL(0.46F, -1.551F, 0.0F, 0.0F),
                rotL(0.48F, -1.661F, 0.0F, 0.0F),
                rotL(0.5F, -1.7F, 0.0F, 0.0F),
                rotL(0.52F, -1.67F, 0.0F, 0.0F),
                rotL(0.54F, -1.57F, 0.0F, 0.0F),
                rotL(0.56F, -1.398F, 0.0F, 0.0F),
                rotL(0.58F, -1.155F, 0.0F, 0.0F),
                rotL(0.6F, -0.841F, 0.0F, 0.0F),
                rotL(0.62F, -0.456F, 0.0F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_7(AnimationDefinition.Builder b) {
            b.addAnimation("jaw_ul_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.784F, 0.0F, 0.0F),
                rotL(0.04F, -1.561F, 0.0F, 0.0F),
                rotL(0.06F, -2.322F, 0.0F, 0.0F),
                rotL(0.08F, -3.062F, 0.0F, 0.0F),
                rotL(0.1F, -3.771F, 0.0F, 0.0F),
                rotL(0.12F, -4.445F, 0.0F, 0.0F),
                rotL(0.14F, -5.075F, 0.0F, 0.0F),
                rotL(0.16F, -5.657F, 0.0F, 0.0F),
                rotL(0.18F, -6.184F, 0.0F, 0.0F),
                rotL(0.2F, -6.652F, 0.0F, 0.0F),
                rotL(0.22F, -7.055F, 0.0F, 0.0F),
                rotL(0.24F, -7.391F, 0.0F, 0.0F),
                rotL(0.26F, -7.655F, 0.0F, 0.0F),
                rotL(0.28F, -7.846F, 0.0F, 0.0F),
                rotL(0.3F, -7.962F, 0.0F, 0.0F),
                rotL(0.32F, -8.0F, 0.0F, 0.0F),
                rotL(0.34F, -7.962F, 0.0F, 0.0F),
                rotL(0.36F, -7.846F, 0.0F, 0.0F),
                rotL(0.38F, -7.655F, 0.0F, 0.0F),
                rotL(0.4F, -7.391F, 0.0F, 0.0F),
                rotL(0.42F, -7.055F, 0.0F, 0.0F),
                rotL(0.44F, -6.652F, 0.0F, 0.0F),
                rotL(0.46F, -6.184F, 0.0F, 0.0F),
                rotL(0.48F, -5.657F, 0.0F, 0.0F),
                rotL(0.5F, -5.075F, 0.0F, 0.0F),
                rotL(0.52F, -4.445F, 0.0F, 0.0F),
                rotL(0.54F, -3.771F, 0.0F, 0.0F),
                rotL(0.56F, -3.062F, 0.0F, 0.0F),
                rotL(0.58F, -2.322F, 0.0F, 0.0F),
                rotL(0.6F, -1.561F, 0.0F, 0.0F),
                rotL(0.62F, -0.784F, 0.0F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8(AnimationDefinition.Builder b) {
            b.addAnimation("jaw_ur_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.784F, 0.0F, 0.0F),
                rotL(0.04F, -1.561F, 0.0F, 0.0F),
                rotL(0.06F, -2.322F, 0.0F, 0.0F),
                rotL(0.08F, -3.062F, 0.0F, 0.0F),
                rotL(0.1F, -3.771F, 0.0F, 0.0F),
                rotL(0.12F, -4.445F, 0.0F, 0.0F),
                rotL(0.14F, -5.075F, 0.0F, 0.0F),
                rotL(0.16F, -5.657F, 0.0F, 0.0F),
                rotL(0.18F, -6.184F, 0.0F, 0.0F),
                rotL(0.2F, -6.652F, 0.0F, 0.0F),
                rotL(0.22F, -7.055F, 0.0F, 0.0F),
                rotL(0.24F, -7.391F, 0.0F, 0.0F),
                rotL(0.26F, -7.655F, 0.0F, 0.0F),
                rotL(0.28F, -7.846F, 0.0F, 0.0F),
                rotL(0.3F, -7.962F, 0.0F, 0.0F),
                rotL(0.32F, -8.0F, 0.0F, 0.0F),
                rotL(0.34F, -7.962F, 0.0F, 0.0F),
                rotL(0.36F, -7.846F, 0.0F, 0.0F),
                rotL(0.38F, -7.655F, 0.0F, 0.0F),
                rotL(0.4F, -7.391F, 0.0F, 0.0F),
                rotL(0.42F, -7.055F, 0.0F, 0.0F),
                rotL(0.44F, -6.652F, 0.0F, 0.0F),
                rotL(0.46F, -6.184F, 0.0F, 0.0F),
                rotL(0.48F, -5.657F, 0.0F, 0.0F),
                rotL(0.5F, -5.075F, 0.0F, 0.0F),
                rotL(0.52F, -4.445F, 0.0F, 0.0F),
                rotL(0.54F, -3.771F, 0.0F, 0.0F),
                rotL(0.56F, -3.062F, 0.0F, 0.0F),
                rotL(0.58F, -2.322F, 0.0F, 0.0F),
                rotL(0.6F, -1.561F, 0.0F, 0.0F),
                rotL(0.62F, -0.784F, 0.0F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9(AnimationDefinition.Builder b) {
            b.addAnimation("jaw_dl_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.784F, 0.0F, 0.0F),
                rotL(0.04F, -1.561F, 0.0F, 0.0F),
                rotL(0.06F, -2.322F, 0.0F, 0.0F),
                rotL(0.08F, -3.062F, 0.0F, 0.0F),
                rotL(0.1F, -3.771F, 0.0F, 0.0F),
                rotL(0.12F, -4.445F, 0.0F, 0.0F),
                rotL(0.14F, -5.075F, 0.0F, 0.0F),
                rotL(0.16F, -5.657F, 0.0F, 0.0F),
                rotL(0.18F, -6.184F, 0.0F, 0.0F),
                rotL(0.2F, -6.652F, 0.0F, 0.0F),
                rotL(0.22F, -7.055F, 0.0F, 0.0F),
                rotL(0.24F, -7.391F, 0.0F, 0.0F),
                rotL(0.26F, -7.655F, 0.0F, 0.0F),
                rotL(0.28F, -7.846F, 0.0F, 0.0F),
                rotL(0.3F, -7.962F, 0.0F, 0.0F),
                rotL(0.32F, -8.0F, 0.0F, 0.0F),
                rotL(0.34F, -7.962F, 0.0F, 0.0F),
                rotL(0.36F, -7.846F, 0.0F, 0.0F),
                rotL(0.38F, -7.655F, 0.0F, 0.0F),
                rotL(0.4F, -7.391F, 0.0F, 0.0F),
                rotL(0.42F, -7.055F, 0.0F, 0.0F),
                rotL(0.44F, -6.652F, 0.0F, 0.0F),
                rotL(0.46F, -6.184F, 0.0F, 0.0F),
                rotL(0.48F, -5.657F, 0.0F, 0.0F),
                rotL(0.5F, -5.075F, 0.0F, 0.0F),
                rotL(0.52F, -4.445F, 0.0F, 0.0F),
                rotL(0.54F, -3.771F, 0.0F, 0.0F),
                rotL(0.56F, -3.062F, 0.0F, 0.0F),
                rotL(0.58F, -2.322F, 0.0F, 0.0F),
                rotL(0.6F, -1.561F, 0.0F, 0.0F),
                rotL(0.62F, -0.784F, 0.0F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10(AnimationDefinition.Builder b) {
            b.addAnimation("jaw_dr_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.784F, 0.0F, 0.0F),
                rotL(0.04F, -1.561F, 0.0F, 0.0F),
                rotL(0.06F, -2.322F, 0.0F, 0.0F),
                rotL(0.08F, -3.062F, 0.0F, 0.0F),
                rotL(0.1F, -3.771F, 0.0F, 0.0F),
                rotL(0.12F, -4.445F, 0.0F, 0.0F),
                rotL(0.14F, -5.075F, 0.0F, 0.0F),
                rotL(0.16F, -5.657F, 0.0F, 0.0F),
                rotL(0.18F, -6.184F, 0.0F, 0.0F),
                rotL(0.2F, -6.652F, 0.0F, 0.0F),
                rotL(0.22F, -7.055F, 0.0F, 0.0F),
                rotL(0.24F, -7.391F, 0.0F, 0.0F),
                rotL(0.26F, -7.655F, 0.0F, 0.0F),
                rotL(0.28F, -7.846F, 0.0F, 0.0F),
                rotL(0.3F, -7.962F, 0.0F, 0.0F),
                rotL(0.32F, -8.0F, 0.0F, 0.0F),
                rotL(0.34F, -7.962F, 0.0F, 0.0F),
                rotL(0.36F, -7.846F, 0.0F, 0.0F),
                rotL(0.38F, -7.655F, 0.0F, 0.0F),
                rotL(0.4F, -7.391F, 0.0F, 0.0F),
                rotL(0.42F, -7.055F, 0.0F, 0.0F),
                rotL(0.44F, -6.652F, 0.0F, 0.0F),
                rotL(0.46F, -6.184F, 0.0F, 0.0F),
                rotL(0.48F, -5.657F, 0.0F, 0.0F),
                rotL(0.5F, -5.075F, 0.0F, 0.0F),
                rotL(0.52F, -4.445F, 0.0F, 0.0F),
                rotL(0.54F, -3.771F, 0.0F, 0.0F),
                rotL(0.56F, -3.062F, 0.0F, 0.0F),
                rotL(0.58F, -2.322F, 0.0F, 0.0F),
                rotL(0.6F, -1.561F, 0.0F, 0.0F),
                rotL(0.62F, -0.784F, 0.0F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11(AnimationDefinition.Builder b) {
            b.addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -4.0F, 0.0F, 0.0F),
                rotL(0.02F, -2.812F, -0.153F, 0.0F),
                rotL(0.04F, -1.614F, -0.597F, 0.0F),
                rotL(0.06F, -0.418F, -1.29F, 0.0F),
                rotL(0.08F, 0.764F, -2.165F, 0.0F),
                rotL(0.1F, 1.919F, -3.136F, 0.0F),
                rotL(0.12F, 3.036F, -4.106F, 0.0F),
                rotL(0.14F, 4.103F, -4.978F, 0.0F),
                rotL(0.16F, 5.11F, -5.657F, 0.0F),
                rotL(0.18F, 6.047F, -6.065F, 0.0F),
                rotL(0.2F, 6.905F, -6.145F, 0.0F),
                rotL(0.22F, 7.676F, -5.866F, 0.0F),
                rotL(0.24F, 8.352F, -5.226F, 0.0F),
                rotL(0.26F, 8.927F, -4.253F, 0.0F),
                rotL(0.28F, 9.396F, -3.003F, 0.0F),
                rotL(0.3F, 9.755F, -1.553F, 0.0F),
                rotL(0.32F, 10.0F, 0.0F, 0.0F),
                rotL(0.34F, 10.13F, 1.553F, 0.0F),
                rotL(0.36F, 10.143F, 3.003F, 0.0F),
                rotL(0.38F, 10.039F, 4.253F, 0.0F),
                rotL(0.4F, 9.821F, 5.226F, 0.0F),
                rotL(0.42F, 9.49F, 5.866F, 0.0F),
                rotL(0.44F, 9.05F, 6.145F, 0.0F),
                rotL(0.46F, 8.505F, 6.065F, 0.0F),
                rotL(0.48F, 7.86F, 5.657F, 0.0F),
                rotL(0.5F, 7.122F, 4.978F, 0.0F),
                rotL(0.52F, 6.298F, 4.106F, 0.0F),
                rotL(0.54F, 5.394F, 3.136F, 0.0F),
                rotL(0.56F, 4.42F, 2.165F, 0.0F),
                rotL(0.58F, 3.385F, 1.29F, 0.0F),
                rotL(0.6F, 2.296F, 0.597F, 0.0F),
                rotL(0.62F, 1.165F, 0.153F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_12(AnimationDefinition.Builder b) {
            b.addAnimation("tail_2_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -4.0F, 0.0F, 0.0F),
                rotL(0.02F, -3.204F, 0.352F, 0.0F),
                rotL(0.04F, -2.394F, 0.251F, 0.0F),
                rotL(0.06F, -1.579F, -0.31F, 0.0F),
                rotL(0.08F, -0.767F, -1.293F, 0.0F),
                rotL(0.1F, 0.034F, -2.621F, 0.0F),
                rotL(0.12F, 0.814F, -4.182F, 0.0F),
                rotL(0.14F, 1.566F, -5.84F, 0.0F),
                rotL(0.16F, 2.282F, -7.447F, 0.0F),
                rotL(0.18F, 2.955F, -8.852F, 0.0F),
                rotL(0.2F, 3.579F, -9.92F, 0.0F),
                rotL(0.22F, 4.148F, -10.541F, 0.0F),
                rotL(0.24F, 4.657F, -10.638F, 0.0F),
                rotL(0.26F, 5.1F, -10.176F, 0.0F),
                rotL(0.28F, 5.473F, -9.166F, 0.0F),
                rotL(0.3F, 5.774F, -7.66F, 0.0F),
                rotL(0.32F, 6.0F, -5.753F, 0.0F),
                rotL(0.34F, 6.149F, -3.571F, 0.0F),
                rotL(0.36F, 6.219F, -1.26F, 0.0F),
                rotL(0.38F, 6.211F, 1.021F, 0.0F),
                rotL(0.4F, 6.125F, 3.121F, 0.0F),
                rotL(0.42F, 5.962F, 4.903F, 0.0F),
                rotL(0.44F, 5.724F, 6.259F, 0.0F),
                rotL(0.46F, 5.413F, 7.117F, 0.0F),
                rotL(0.48F, 5.032F, 7.447F, 0.0F),
                rotL(0.5F, 4.585F, 7.264F, 0.0F),
                rotL(0.52F, 4.075F, 6.628F, 0.0F),
                rotL(0.54F, 3.509F, 5.634F, 0.0F),
                rotL(0.56F, 2.89F, 4.406F, 0.0F),
                rotL(0.58F, 2.223F, 3.087F, 0.0F),
                rotL(0.6F, 1.516F, 1.823F, 0.0F),
                rotL(0.62F, 0.773F, 0.754F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_13(AnimationDefinition.Builder b) {
            b.addAnimation("tail_3_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -4.0F, 0.0F, 0.0F),
                rotL(0.02F, -3.596F, 1.058F, 0.0F),
                rotL(0.04F, -3.175F, 1.67F, 0.0F),
                rotL(0.06F, -2.74F, 1.74F, 0.0F),
                rotL(0.08F, -2.297F, 1.222F, 0.0F),
                rotL(0.1F, -1.852F, 0.129F, 0.0F),
                rotL(0.12F, -1.409F, -1.476F, 0.0F),
                rotL(0.14F, -0.972F, -3.481F, 0.0F),
                rotL(0.16F, -0.547F, -5.731F, 0.0F),
                rotL(0.18F, -0.137F, -8.048F, 0.0F),
                rotL(0.2F, 0.254F, -10.242F, 0.0F),
                rotL(0.22F, 0.621F, -12.127F, 0.0F),
                rotL(0.24F, 0.961F, -13.54F, 0.0F),
                rotL(0.26F, 1.272F, -14.352F, 0.0F),
                rotL(0.28F, 1.55F, -14.479F, 0.0F),
                rotL(0.3F, 1.794F, -13.893F, 0.0F),
                rotL(0.32F, 2.0F, -12.622F, 0.0F),
                rotL(0.34F, 2.168F, -10.746F, 0.0F),
                rotL(0.36F, 2.296F, -8.395F, 0.0F),
                rotL(0.38F, 2.384F, -5.734F, 0.0F),
                rotL(0.4F, 2.43F, -2.951F, 0.0F),
                rotL(0.42F, 2.435F, -0.241F, 0.0F),
                rotL(0.44F, 2.398F, 2.209F, 0.0F),
                rotL(0.46F, 2.321F, 4.241F, 0.0F),
                rotL(0.48F, 2.203F, 5.731F, 0.0F),
                rotL(0.5F, 2.047F, 6.605F, 0.0F),
                rotL(0.52F, 1.853F, 6.843F, 0.0F),
                rotL(0.54F, 1.623F, 6.482F, 0.0F),
                rotL(0.56F, 1.359F, 5.609F, 0.0F),
                rotL(0.58F, 1.062F, 4.354F, 0.0F),
                rotL(0.6F, 0.735F, 2.88F, 0.0F),
                rotL(0.62F, 0.381F, 1.368F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_14(AnimationDefinition.Builder b) {
            b.addAnimation("tail_4_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, 0.0F, 1.702F, 0.0F),
                rotL(0.04F, 0.0F, 3.141F, 0.0F),
                rotL(0.06F, 0.0F, 4.128F, 0.0F),
                rotL(0.08F, 0.0F, 4.514F, 0.0F),
                rotL(0.1F, 0.0F, 4.203F, 0.0F),
                rotL(0.12F, 0.0F, 3.164F, 0.0F),
                rotL(0.14F, 0.0F, 1.43F, 0.0F),
                rotL(0.16F, 0.0F, -0.9F, 0.0F),
                rotL(0.18F, 0.0F, -3.673F, 0.0F),
                rotL(0.2F, 0.0F, -6.691F, 0.0F),
                rotL(0.22F, 0.0F, -9.731F, 0.0F),
                rotL(0.24F, 0.0F, -12.561F, 0.0F),
                rotL(0.26F, 0.0F, -14.963F, 0.0F),
                rotL(0.28F, 0.0F, -16.747F, 0.0F),
                rotL(0.3F, 0.0F, -17.772F, 0.0F),
                rotL(0.32F, 0.0F, -17.955F, 0.0F),
                rotL(0.34F, 0.0F, -17.278F, 0.0F),
                rotL(0.36F, 0.0F, -15.791F, 0.0F),
                rotL(0.38F, 0.0F, -13.609F, 0.0F),
                rotL(0.4F, 0.0F, -10.898F, 0.0F),
                rotL(0.42F, 0.0F, -7.864F, 0.0F),
                rotL(0.44F, 0.0F, -4.735F, 0.0F),
                rotL(0.46F, 0.0F, -1.742F, 0.0F),
                rotL(0.48F, 0.0F, 0.9F, 0.0F),
                rotL(0.5F, 0.0F, 3.014F, 0.0F),
                rotL(0.52F, 0.0F, 4.471F, 0.0F),
                rotL(0.54F, 0.0F, 5.201F, 0.0F),
                rotL(0.56F, 0.0F, 5.203F, 0.0F),
                rotL(0.58F, 0.0F, 4.539F, 0.0F),
                rotL(0.6F, 0.0F, 3.331F, 0.0F),
                rotL(0.62F, 0.0F, 1.75F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_15(AnimationDefinition.Builder b) {
            b.addAnimation("tail_5_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, 0.0F, 1.907F, 0.0F),
                rotL(0.04F, 0.0F, 3.899F, 0.0F),
                rotL(0.06F, 0.0F, 5.732F, 0.0F),
                rotL(0.08F, 0.0F, 7.173F, 0.0F),
                rotL(0.1F, 0.0F, 8.025F, 0.0F),
                rotL(0.12F, 0.0F, 8.139F, 0.0F),
                rotL(0.14F, 0.0F, 7.429F, 0.0F),
                rotL(0.16F, 0.0F, 5.885F, 0.0F),
                rotL(0.18F, 0.0F, 3.567F, 0.0F),
                rotL(0.2F, 0.0F, 0.607F, 0.0F),
                rotL(0.22F, 0.0F, -2.807F, 0.0F),
                rotL(0.24F, 0.0F, -6.443F, 0.0F),
                rotL(0.26F, 0.0F, -10.045F, 0.0F),
                rotL(0.28F, 0.0F, -13.355F, 0.0F),
                rotL(0.3F, 0.0F, -16.135F, 0.0F),
                rotL(0.32F, 0.0F, -18.186F, 0.0F),
                rotL(0.34F, 0.0F, -19.366F, 0.0F),
                rotL(0.36F, 0.0F, -19.603F, 0.0F),
                rotL(0.38F, 0.0F, -18.895F, 0.0F),
                rotL(0.4F, 0.0F, -17.318F, 0.0F),
                rotL(0.42F, 0.0F, -15.014F, 0.0F),
                rotL(0.44F, 0.0F, -12.18F, 0.0F),
                rotL(0.46F, 0.0F, -9.053F, 0.0F),
                rotL(0.48F, 0.0F, -5.885F, 0.0F),
                rotL(0.5F, 0.0F, -2.928F, 0.0F),
                rotL(0.52F, 0.0F, -0.406F, 0.0F),
                rotL(0.54F, 0.0F, 1.501F, 0.0F),
                rotL(0.56F, 0.0F, 2.669F, 0.0F),
                rotL(0.58F, 0.0F, 3.047F, 0.0F),
                rotL(0.6F, 0.0F, 2.656F, 0.0F),
                rotL(0.62F, 0.0F, 1.589F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_16(AnimationDefinition.Builder b) {
            b.addAnimation("leg_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -22.0F, 8.0F, -4.0F),
                rotL(0.02F, -20.565F, 7.977F, -3.989F),
                rotL(0.04F, -19.022F, 7.91F, -3.955F),
                rotL(0.06F, -17.392F, 7.802F, -3.901F),
                rotL(0.08F, -15.697F, 7.656F, -3.828F),
                rotL(0.1F, -13.957F, 7.475F, -3.737F),
                rotL(0.12F, -12.192F, 7.262F, -3.631F),
                rotL(0.14F, -10.421F, 7.019F, -3.51F),
                rotL(0.16F, -8.663F, 6.75F, -3.375F),
                rotL(0.18F, -6.936F, 6.457F, -3.229F),
                rotL(0.2F, -5.257F, 6.144F, -3.072F),
                rotL(0.22F, -3.642F, 5.814F, -2.907F),
                rotL(0.24F, -2.105F, 5.469F, -2.734F),
                rotL(0.26F, -0.66F, 5.112F, -2.556F),
                rotL(0.28F, 0.679F, 4.746F, -2.373F),
                rotL(0.3F, 1.903F, 4.375F, -2.187F),
                rotL(0.32F, 3.0F, 4.0F, -2.0F),
                rotL(0.34F, 3.962F, 3.626F, -1.813F),
                rotL(0.36F, 4.783F, 3.254F, -1.627F),
                rotL(0.38F, 5.455F, 2.888F, -1.444F),
                rotL(0.4F, 5.973F, 2.531F, -1.266F),
                rotL(0.42F, 6.335F, 2.186F, -1.093F),
                rotL(0.44F, 6.538F, 1.855F, -0.928F),
                rotL(0.46F, 6.58F, 1.542F, -0.771F),
                rotL(0.48F, 6.462F, 1.25F, -0.625F),
                rotL(0.5F, 6.184F, 0.981F, -0.49F),
                rotL(0.52F, 5.748F, 0.738F, -0.369F),
                rotL(0.54F, 5.156F, 0.525F, -0.263F),
                rotL(0.56F, 4.412F, 0.344F, -0.172F),
                rotL(0.58F, 3.52F, 0.198F, -0.099F),
                rotL(0.6F, 2.484F, 0.09F, -0.045F),
                rotL(0.62F, 1.309F, 0.023F, -0.011F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_17(AnimationDefinition.Builder b) {
            b.addAnimation("shin_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -1.372F, 0.0F, 0.0F),
                rotL(0.04F, -2.731F, 0.0F, 0.0F),
                rotL(0.06F, -4.064F, 0.0F, 0.0F),
                rotL(0.08F, -5.358F, 0.0F, 0.0F),
                rotL(0.1F, -6.6F, 0.0F, 0.0F),
                rotL(0.12F, -7.778F, 0.0F, 0.0F),
                rotL(0.14F, -8.882F, 0.0F, 0.0F),
                rotL(0.16F, -9.899F, 0.0F, 0.0F),
                rotL(0.18F, -10.822F, 0.0F, 0.0F),
                rotL(0.2F, -11.641F, 0.0F, 0.0F),
                rotL(0.22F, -12.347F, 0.0F, 0.0F),
                rotL(0.24F, -12.934F, 0.0F, 0.0F),
                rotL(0.26F, -13.397F, 0.0F, 0.0F),
                rotL(0.28F, -13.731F, 0.0F, 0.0F),
                rotL(0.3F, -13.933F, 0.0F, 0.0F),
                rotL(0.32F, -14.0F, 0.0F, 0.0F),
                rotL(0.34F, -13.933F, 0.0F, 0.0F),
                rotL(0.36F, -13.731F, 0.0F, 0.0F),
                rotL(0.38F, -13.397F, 0.0F, 0.0F),
                rotL(0.4F, -12.934F, 0.0F, 0.0F),
                rotL(0.42F, -12.347F, 0.0F, 0.0F),
                rotL(0.44F, -11.641F, 0.0F, 0.0F),
                rotL(0.46F, -10.822F, 0.0F, 0.0F),
                rotL(0.48F, -9.899F, 0.0F, 0.0F),
                rotL(0.5F, -8.882F, 0.0F, 0.0F),
                rotL(0.52F, -7.778F, 0.0F, 0.0F),
                rotL(0.54F, -6.6F, 0.0F, 0.0F),
                rotL(0.56F, -5.358F, 0.0F, 0.0F),
                rotL(0.58F, -4.064F, 0.0F, 0.0F),
                rotL(0.6F, -2.731F, 0.0F, 0.0F),
                rotL(0.62F, -1.372F, 0.0F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_18(AnimationDefinition.Builder b) {
            b.addAnimation("paw_fl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 18.0F, 0.0F, 4.0F),
                rotL(0.02F, 17.948F, 0.0F, 3.989F),
                rotL(0.04F, 17.798F, 0.0F, 3.955F),
                rotL(0.06F, 17.555F, 0.0F, 3.901F),
                rotL(0.08F, 17.227F, 0.0F, 3.828F),
                rotL(0.1F, 16.819F, 0.0F, 3.737F),
                rotL(0.12F, 16.339F, 0.0F, 3.631F),
                rotL(0.14F, 15.793F, 0.0F, 3.51F),
                rotL(0.16F, 15.188F, 0.0F, 3.375F),
                rotL(0.18F, 14.529F, 0.0F, 3.229F),
                rotL(0.2F, 13.825F, 0.0F, 3.072F),
                rotL(0.22F, 13.081F, 0.0F, 2.907F),
                rotL(0.24F, 12.305F, 0.0F, 2.734F),
                rotL(0.26F, 11.502F, 0.0F, 2.556F),
                rotL(0.28F, 10.679F, 0.0F, 2.373F),
                rotL(0.3F, 9.843F, 0.0F, 2.187F),
                rotL(0.34F, 8.157F, 0.0F, 1.813F),
                rotL(0.36F, 7.321F, 0.0F, 1.627F),
                rotL(0.38F, 6.498F, 0.0F, 1.444F),
                rotL(0.4F, 5.695F, 0.0F, 1.266F),
                rotL(0.42F, 4.919F, 0.0F, 1.093F),
                rotL(0.44F, 4.175F, 0.0F, 0.928F),
                rotL(0.46F, 3.471F, 0.0F, 0.771F),
                rotL(0.48F, 2.812F, 0.0F, 0.625F),
                rotL(0.5F, 2.207F, 0.0F, 0.49F),
                rotL(0.52F, 1.661F, 0.0F, 0.369F),
                rotL(0.54F, 1.181F, 0.0F, 0.263F),
                rotL(0.56F, 0.773F, 0.0F, 0.172F),
                rotL(0.58F, 0.445F, 0.0F, 0.099F),
                rotL(0.6F, 0.202F, 0.0F, 0.045F),
                rotL(0.62F, 0.052F, 0.0F, 0.011F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_19(AnimationDefinition.Builder b) {
            b.addAnimation("leg_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -22.0F, -8.0F, 4.0F),
                rotL(0.02F, -20.565F, -7.977F, 3.989F),
                rotL(0.04F, -19.022F, -7.91F, 3.955F),
                rotL(0.06F, -17.392F, -7.802F, 3.901F),
                rotL(0.08F, -15.697F, -7.656F, 3.828F),
                rotL(0.1F, -13.957F, -7.475F, 3.737F),
                rotL(0.12F, -12.192F, -7.262F, 3.631F),
                rotL(0.14F, -10.421F, -7.019F, 3.51F),
                rotL(0.16F, -8.663F, -6.75F, 3.375F),
                rotL(0.18F, -6.936F, -6.457F, 3.229F),
                rotL(0.2F, -5.257F, -6.144F, 3.072F),
                rotL(0.22F, -3.642F, -5.814F, 2.907F),
                rotL(0.24F, -2.105F, -5.469F, 2.734F),
                rotL(0.26F, -0.66F, -5.112F, 2.556F),
                rotL(0.28F, 0.679F, -4.746F, 2.373F),
                rotL(0.3F, 1.903F, -4.375F, 2.187F),
                rotL(0.32F, 3.0F, -4.0F, 2.0F),
                rotL(0.34F, 3.962F, -3.626F, 1.813F),
                rotL(0.36F, 4.783F, -3.254F, 1.627F),
                rotL(0.38F, 5.455F, -2.888F, 1.444F),
                rotL(0.4F, 5.973F, -2.531F, 1.266F),
                rotL(0.42F, 6.335F, -2.186F, 1.093F),
                rotL(0.44F, 6.538F, -1.855F, 0.928F),
                rotL(0.46F, 6.58F, -1.542F, 0.771F),
                rotL(0.48F, 6.462F, -1.25F, 0.625F),
                rotL(0.5F, 6.184F, -0.981F, 0.49F),
                rotL(0.52F, 5.748F, -0.738F, 0.369F),
                rotL(0.54F, 5.156F, -0.525F, 0.263F),
                rotL(0.56F, 4.412F, -0.344F, 0.172F),
                rotL(0.58F, 3.52F, -0.198F, 0.099F),
                rotL(0.6F, 2.484F, -0.09F, 0.045F),
                rotL(0.62F, 1.309F, -0.023F, 0.011F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_20(AnimationDefinition.Builder b) {
            b.addAnimation("shin_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -1.372F, 0.0F, 0.0F),
                rotL(0.04F, -2.731F, 0.0F, 0.0F),
                rotL(0.06F, -4.064F, 0.0F, 0.0F),
                rotL(0.08F, -5.358F, 0.0F, 0.0F),
                rotL(0.1F, -6.6F, 0.0F, 0.0F),
                rotL(0.12F, -7.778F, 0.0F, 0.0F),
                rotL(0.14F, -8.882F, 0.0F, 0.0F),
                rotL(0.16F, -9.899F, 0.0F, 0.0F),
                rotL(0.18F, -10.822F, 0.0F, 0.0F),
                rotL(0.2F, -11.641F, 0.0F, 0.0F),
                rotL(0.22F, -12.347F, 0.0F, 0.0F),
                rotL(0.24F, -12.934F, 0.0F, 0.0F),
                rotL(0.26F, -13.397F, 0.0F, 0.0F),
                rotL(0.28F, -13.731F, 0.0F, 0.0F),
                rotL(0.3F, -13.933F, 0.0F, 0.0F),
                rotL(0.32F, -14.0F, 0.0F, 0.0F),
                rotL(0.34F, -13.933F, 0.0F, 0.0F),
                rotL(0.36F, -13.731F, 0.0F, 0.0F),
                rotL(0.38F, -13.397F, 0.0F, 0.0F),
                rotL(0.4F, -12.934F, 0.0F, 0.0F),
                rotL(0.42F, -12.347F, 0.0F, 0.0F),
                rotL(0.44F, -11.641F, 0.0F, 0.0F),
                rotL(0.46F, -10.822F, 0.0F, 0.0F),
                rotL(0.48F, -9.899F, 0.0F, 0.0F),
                rotL(0.5F, -8.882F, 0.0F, 0.0F),
                rotL(0.52F, -7.778F, 0.0F, 0.0F),
                rotL(0.54F, -6.6F, 0.0F, 0.0F),
                rotL(0.56F, -5.358F, 0.0F, 0.0F),
                rotL(0.58F, -4.064F, 0.0F, 0.0F),
                rotL(0.6F, -2.731F, 0.0F, 0.0F),
                rotL(0.62F, -1.372F, 0.0F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_21(AnimationDefinition.Builder b) {
            b.addAnimation("paw_fr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 18.0F, 0.0F, -4.0F),
                rotL(0.02F, 17.948F, 0.0F, -3.989F),
                rotL(0.04F, 17.798F, 0.0F, -3.955F),
                rotL(0.06F, 17.555F, 0.0F, -3.901F),
                rotL(0.08F, 17.227F, 0.0F, -3.828F),
                rotL(0.1F, 16.819F, 0.0F, -3.737F),
                rotL(0.12F, 16.339F, 0.0F, -3.631F),
                rotL(0.14F, 15.793F, 0.0F, -3.51F),
                rotL(0.16F, 15.188F, 0.0F, -3.375F),
                rotL(0.18F, 14.529F, 0.0F, -3.229F),
                rotL(0.2F, 13.825F, 0.0F, -3.072F),
                rotL(0.22F, 13.081F, 0.0F, -2.907F),
                rotL(0.24F, 12.305F, 0.0F, -2.734F),
                rotL(0.26F, 11.502F, 0.0F, -2.556F),
                rotL(0.28F, 10.679F, 0.0F, -2.373F),
                rotL(0.3F, 9.843F, 0.0F, -2.187F),
                rotL(0.34F, 8.157F, 0.0F, -1.813F),
                rotL(0.36F, 7.321F, 0.0F, -1.627F),
                rotL(0.38F, 6.498F, 0.0F, -1.444F),
                rotL(0.4F, 5.695F, 0.0F, -1.266F),
                rotL(0.42F, 4.919F, 0.0F, -1.093F),
                rotL(0.44F, 4.175F, 0.0F, -0.928F),
                rotL(0.46F, 3.471F, 0.0F, -0.771F),
                rotL(0.48F, 2.812F, 0.0F, -0.625F),
                rotL(0.5F, 2.207F, 0.0F, -0.49F),
                rotL(0.52F, 1.661F, 0.0F, -0.369F),
                rotL(0.54F, 1.181F, 0.0F, -0.263F),
                rotL(0.56F, 0.773F, 0.0F, -0.172F),
                rotL(0.58F, 0.445F, 0.0F, -0.099F),
                rotL(0.6F, 0.202F, 0.0F, -0.045F),
                rotL(0.62F, 0.052F, 0.0F, -0.011F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_22(AnimationDefinition.Builder b) {
            b.addAnimation("leg_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 16.0F, -8.0F, -4.0F),
                rotL(0.02F, 14.778F, -7.977F, -3.989F),
                rotL(0.04F, 13.479F, -7.91F, -3.955F),
                rotL(0.06F, 12.121F, -7.802F, -3.901F),
                rotL(0.08F, 10.72F, -7.656F, -3.828F),
                rotL(0.1F, 9.293F, -7.475F, -3.737F),
                rotL(0.12F, 7.857F, -7.262F, -3.631F),
                rotL(0.14F, 6.425F, -7.019F, -3.51F),
                rotL(0.16F, 5.015F, -6.75F, -3.375F),
                rotL(0.18F, 3.639F, -6.457F, -3.229F),
                rotL(0.2F, 2.311F, -6.144F, -3.072F),
                rotL(0.22F, 1.045F, -5.814F, -2.907F),
                rotL(0.24F, -0.149F, -5.469F, -2.734F),
                rotL(0.26F, -1.26F, -5.112F, -2.556F),
                rotL(0.28F, -2.277F, -4.746F, -2.373F),
                rotL(0.3F, -3.193F, -4.375F, -2.187F),
                rotL(0.32F, -4.0F, -4.0F, -2.0F),
                rotL(0.34F, -4.691F, -3.626F, -1.813F),
                rotL(0.36F, -5.262F, -3.254F, -1.627F),
                rotL(0.38F, -5.707F, -2.888F, -1.444F),
                rotL(0.4F, -6.024F, -2.531F, -1.266F),
                rotL(0.42F, -6.211F, -2.186F, -1.093F),
                rotL(0.44F, -6.267F, -1.855F, -0.928F),
                rotL(0.46F, -6.191F, -1.542F, -0.771F),
                rotL(0.48F, -5.985F, -1.25F, -0.625F),
                rotL(0.5F, -5.651F, -0.981F, -0.49F),
                rotL(0.52F, -5.19F, -0.738F, -0.369F),
                rotL(0.54F, -4.607F, -0.525F, -0.263F),
                rotL(0.56F, -3.905F, -0.344F, -0.172F),
                rotL(0.58F, -3.088F, -0.198F, -0.099F),
                rotL(0.6F, -2.161F, -0.09F, -0.045F),
                rotL(0.62F, -1.13F, -0.023F, -0.011F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_23(AnimationDefinition.Builder b) {
            b.addAnimation("shin_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, 1.176F, 0.0F, 0.0F),
                rotL(0.04F, 2.341F, 0.0F, 0.0F),
                rotL(0.06F, 3.483F, 0.0F, 0.0F),
                rotL(0.08F, 4.592F, 0.0F, 0.0F),
                rotL(0.1F, 5.657F, 0.0F, 0.0F),
                rotL(0.12F, 6.667F, 0.0F, 0.0F),
                rotL(0.14F, 7.613F, 0.0F, 0.0F),
                rotL(0.16F, 8.485F, 0.0F, 0.0F),
                rotL(0.18F, 9.276F, 0.0F, 0.0F),
                rotL(0.2F, 9.978F, 0.0F, 0.0F),
                rotL(0.22F, 10.583F, 0.0F, 0.0F),
                rotL(0.24F, 11.087F, 0.0F, 0.0F),
                rotL(0.26F, 11.483F, 0.0F, 0.0F),
                rotL(0.28F, 11.769F, 0.0F, 0.0F),
                rotL(0.3F, 11.942F, 0.0F, 0.0F),
                rotL(0.32F, 12.0F, 0.0F, 0.0F),
                rotL(0.34F, 11.942F, 0.0F, 0.0F),
                rotL(0.36F, 11.769F, 0.0F, 0.0F),
                rotL(0.38F, 11.483F, 0.0F, 0.0F),
                rotL(0.4F, 11.087F, 0.0F, 0.0F),
                rotL(0.42F, 10.583F, 0.0F, 0.0F),
                rotL(0.44F, 9.978F, 0.0F, 0.0F),
                rotL(0.46F, 9.276F, 0.0F, 0.0F),
                rotL(0.48F, 8.485F, 0.0F, 0.0F),
                rotL(0.5F, 7.613F, 0.0F, 0.0F),
                rotL(0.52F, 6.667F, 0.0F, 0.0F),
                rotL(0.54F, 5.657F, 0.0F, 0.0F),
                rotL(0.56F, 4.592F, 0.0F, 0.0F),
                rotL(0.58F, 3.483F, 0.0F, 0.0F),
                rotL(0.6F, 2.341F, 0.0F, 0.0F),
                rotL(0.62F, 1.176F, 0.0F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_24(AnimationDefinition.Builder b) {
            b.addAnimation("paw_bl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -14.0F, 0.0F, 4.0F),
                rotL(0.02F, -13.96F, 0.0F, 3.989F),
                rotL(0.04F, -13.843F, 0.0F, 3.955F),
                rotL(0.06F, -13.654F, 0.0F, 3.901F),
                rotL(0.08F, -13.398F, 0.0F, 3.828F),
                rotL(0.1F, -13.081F, 0.0F, 3.737F),
                rotL(0.12F, -12.708F, 0.0F, 3.631F),
                rotL(0.14F, -12.283F, 0.0F, 3.51F),
                rotL(0.16F, -11.812F, 0.0F, 3.375F),
                rotL(0.18F, -11.301F, 0.0F, 3.229F),
                rotL(0.2F, -10.753F, 0.0F, 3.072F),
                rotL(0.22F, -10.174F, 0.0F, 2.907F),
                rotL(0.24F, -9.57F, 0.0F, 2.734F),
                rotL(0.26F, -8.946F, 0.0F, 2.556F),
                rotL(0.28F, -8.306F, 0.0F, 2.373F),
                rotL(0.36F, -5.694F, 0.0F, 1.627F),
                rotL(0.38F, -5.054F, 0.0F, 1.444F),
                rotL(0.4F, -4.43F, 0.0F, 1.266F),
                rotL(0.42F, -3.826F, 0.0F, 1.093F),
                rotL(0.44F, -3.247F, 0.0F, 0.928F),
                rotL(0.46F, -2.699F, 0.0F, 0.771F),
                rotL(0.48F, -2.188F, 0.0F, 0.625F),
                rotL(0.5F, -1.717F, 0.0F, 0.49F),
                rotL(0.52F, -1.292F, 0.0F, 0.369F),
                rotL(0.54F, -0.919F, 0.0F, 0.263F),
                rotL(0.56F, -0.602F, 0.0F, 0.172F),
                rotL(0.58F, -0.346F, 0.0F, 0.099F),
                rotL(0.6F, -0.157F, 0.0F, 0.045F),
                rotL(0.62F, -0.04F, 0.0F, 0.011F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_25(AnimationDefinition.Builder b) {
            b.addAnimation("leg_br", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 16.0F, 8.0F, 4.0F),
                rotL(0.02F, 14.778F, 7.977F, 3.989F),
                rotL(0.04F, 13.479F, 7.91F, 3.955F),
                rotL(0.06F, 12.121F, 7.802F, 3.901F),
                rotL(0.08F, 10.72F, 7.656F, 3.828F),
                rotL(0.1F, 9.293F, 7.475F, 3.737F),
                rotL(0.12F, 7.857F, 7.262F, 3.631F),
                rotL(0.14F, 6.425F, 7.019F, 3.51F),
                rotL(0.16F, 5.015F, 6.75F, 3.375F),
                rotL(0.18F, 3.639F, 6.457F, 3.229F),
                rotL(0.2F, 2.311F, 6.144F, 3.072F),
                rotL(0.22F, 1.045F, 5.814F, 2.907F),
                rotL(0.24F, -0.149F, 5.469F, 2.734F),
                rotL(0.26F, -1.26F, 5.112F, 2.556F),
                rotL(0.28F, -2.277F, 4.746F, 2.373F),
                rotL(0.3F, -3.193F, 4.375F, 2.187F),
                rotL(0.32F, -4.0F, 4.0F, 2.0F),
                rotL(0.34F, -4.691F, 3.626F, 1.813F),
                rotL(0.36F, -5.262F, 3.254F, 1.627F),
                rotL(0.38F, -5.707F, 2.888F, 1.444F),
                rotL(0.4F, -6.024F, 2.531F, 1.266F),
                rotL(0.42F, -6.211F, 2.186F, 1.093F),
                rotL(0.44F, -6.267F, 1.855F, 0.928F),
                rotL(0.46F, -6.191F, 1.542F, 0.771F),
                rotL(0.48F, -5.985F, 1.25F, 0.625F),
                rotL(0.5F, -5.651F, 0.981F, 0.49F),
                rotL(0.52F, -5.19F, 0.738F, 0.369F),
                rotL(0.54F, -4.607F, 0.525F, 0.263F),
                rotL(0.56F, -3.905F, 0.344F, 0.172F),
                rotL(0.58F, -3.088F, 0.198F, 0.099F),
                rotL(0.6F, -2.161F, 0.09F, 0.045F),
                rotL(0.62F, -1.13F, 0.023F, 0.011F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_26(AnimationDefinition.Builder b) {
            b.addAnimation("shin_br", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, 1.176F, 0.0F, 0.0F),
                rotL(0.04F, 2.341F, 0.0F, 0.0F),
                rotL(0.06F, 3.483F, 0.0F, 0.0F),
                rotL(0.08F, 4.592F, 0.0F, 0.0F),
                rotL(0.1F, 5.657F, 0.0F, 0.0F),
                rotL(0.12F, 6.667F, 0.0F, 0.0F),
                rotL(0.14F, 7.613F, 0.0F, 0.0F),
                rotL(0.16F, 8.485F, 0.0F, 0.0F),
                rotL(0.18F, 9.276F, 0.0F, 0.0F),
                rotL(0.2F, 9.978F, 0.0F, 0.0F),
                rotL(0.22F, 10.583F, 0.0F, 0.0F),
                rotL(0.24F, 11.087F, 0.0F, 0.0F),
                rotL(0.26F, 11.483F, 0.0F, 0.0F),
                rotL(0.28F, 11.769F, 0.0F, 0.0F),
                rotL(0.3F, 11.942F, 0.0F, 0.0F),
                rotL(0.32F, 12.0F, 0.0F, 0.0F),
                rotL(0.34F, 11.942F, 0.0F, 0.0F),
                rotL(0.36F, 11.769F, 0.0F, 0.0F),
                rotL(0.38F, 11.483F, 0.0F, 0.0F),
                rotL(0.4F, 11.087F, 0.0F, 0.0F),
                rotL(0.42F, 10.583F, 0.0F, 0.0F),
                rotL(0.44F, 9.978F, 0.0F, 0.0F),
                rotL(0.46F, 9.276F, 0.0F, 0.0F),
                rotL(0.48F, 8.485F, 0.0F, 0.0F),
                rotL(0.5F, 7.613F, 0.0F, 0.0F),
                rotL(0.52F, 6.667F, 0.0F, 0.0F),
                rotL(0.54F, 5.657F, 0.0F, 0.0F),
                rotL(0.56F, 4.592F, 0.0F, 0.0F),
                rotL(0.58F, 3.483F, 0.0F, 0.0F),
                rotL(0.6F, 2.341F, 0.0F, 0.0F),
                rotL(0.62F, 1.176F, 0.0F, 0.0F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_27(AnimationDefinition.Builder b) {
            b.addAnimation("paw_br", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                rotL(0.0F, -14.0F, 0.0F, -4.0F),
                rotL(0.02F, -13.96F, 0.0F, -3.989F),
                rotL(0.04F, -13.843F, 0.0F, -3.955F),
                rotL(0.06F, -13.654F, 0.0F, -3.901F),
                rotL(0.08F, -13.398F, 0.0F, -3.828F),
                rotL(0.1F, -13.081F, 0.0F, -3.737F),
                rotL(0.12F, -12.708F, 0.0F, -3.631F),
                rotL(0.14F, -12.283F, 0.0F, -3.51F),
                rotL(0.16F, -11.812F, 0.0F, -3.375F),
                rotL(0.18F, -11.301F, 0.0F, -3.229F),
                rotL(0.2F, -10.753F, 0.0F, -3.072F),
                rotL(0.22F, -10.174F, 0.0F, -2.907F),
                rotL(0.24F, -9.57F, 0.0F, -2.734F),
                rotL(0.26F, -8.946F, 0.0F, -2.556F),
                rotL(0.28F, -8.306F, 0.0F, -2.373F),
                rotL(0.36F, -5.694F, 0.0F, -1.627F),
                rotL(0.38F, -5.054F, 0.0F, -1.444F),
                rotL(0.4F, -4.43F, 0.0F, -1.266F),
                rotL(0.42F, -3.826F, 0.0F, -1.093F),
                rotL(0.44F, -3.247F, 0.0F, -0.928F),
                rotL(0.46F, -2.699F, 0.0F, -0.771F),
                rotL(0.48F, -2.188F, 0.0F, -0.625F),
                rotL(0.5F, -1.717F, 0.0F, -0.49F),
                rotL(0.52F, -1.292F, 0.0F, -0.369F),
                rotL(0.54F, -0.919F, 0.0F, -0.263F),
                rotL(0.56F, -0.602F, 0.0F, -0.172F),
                rotL(0.58F, -0.346F, 0.0F, -0.099F),
                rotL(0.6F, -0.157F, 0.0F, -0.045F),
                rotL(0.62F, -0.04F, 0.0F, -0.011F),
                rotL(0.64F, 0.0F, 0.0F, 0.0F)
            ));
        }
        static AnimationDefinition create() {
            AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(0.64F);
            ch_0(b);
            ch_1(b);
            ch_2(b);
            ch_3(b);
            ch_4(b);
            ch_5(b);
            ch_6(b);
            ch_7(b);
            ch_8(b);
            ch_9(b);
            ch_10(b);
            ch_11(b);
            ch_12(b);
            ch_13(b);
            ch_14(b);
            ch_15(b);
            ch_16(b);
            ch_17(b);
            ch_18(b);
            ch_19(b);
            ch_20(b);
            ch_21(b);
            ch_22(b);
            ch_23(b);
            ch_24(b);
            ch_25(b);
            ch_26(b);
            ch_27(b);
            return b.build();
        }
    }

    private static final class PetalFlareAnimBuilder {
        private static void ch_0(AnimationDefinition.Builder b) {
            b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                posL(0.0F, 0.0F, 0.0F, 0.0F),
                posL(0.4F, 0.0F, 0.264F, 0.0F),
                posL(0.54F, 0.0F, 0.325F, 0.0F),
                posL(0.68F, 0.0F, 0.35F, 0.0F),
                posL(0.82F, 0.0F, 0.336F, 0.0F),
                posL(0.94F, 0.0F, 0.294F, 0.0F),
                posL(1.38F, 0.0F, 0.01F, 0.0F),
                posL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_1_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.155F, -0.013F, 0.0F),
                rotL(0.04F, -0.343F, -0.055F, 0.0F),
                rotL(0.06F, -0.546F, -0.127F, 0.0F),
                rotL(0.08F, -0.758F, -0.227F, 0.0F),
                rotL(0.1F, -0.977F, -0.347F, 0.0F),
                rotL(0.14F, -1.425F, -0.616F, 0.0F),
                rotL(0.16F, -1.652F, -0.744F, 0.0F),
                rotL(0.18F, -1.879F, -0.853F, 0.0F),
                rotL(0.2F, -2.105F, -0.933F, 0.0F),
                rotL(0.22F, -2.33F, -0.974F, 0.0F),
                rotL(0.24F, -2.552F, -0.968F, 0.0F),
                rotL(0.26F, -2.771F, -0.91F, 0.0F),
                rotL(0.28F, -2.985F, -0.798F, 0.0F),
                rotL(0.3F, -3.195F, -0.63F, 0.0F),
                rotL(0.32F, -3.398F, -0.411F, 0.0F),
                rotL(0.34F, -3.596F, -0.146F, 0.0F),
                rotL(0.36F, -3.786F, 0.154F, 0.0F),
                rotL(0.38F, -3.969F, 0.48F, 0.0F),
                rotL(0.4F, -4.144F, 0.817F, 0.0F),
                rotL(0.42F, -4.31F, 1.152F, 0.0F),
                rotL(0.44F, -4.467F, 1.468F, 0.0F),
                rotL(0.46F, -4.615F, 1.751F, 0.0F),
                rotL(0.48F, -4.752F, 1.986F, 0.0F),
                rotL(0.5F, -4.878F, 2.162F, 0.0F),
                rotL(0.52F, -4.994F, 2.268F, 0.0F),
                rotL(0.54F, -5.099F, 2.297F, 0.0F),
                rotL(0.56F, -5.192F, 2.244F, 0.0F),
                rotL(0.58F, -5.273F, 2.111F, 0.0F),
                rotL(0.6F, -5.342F, 1.898F, 0.0F),
                rotL(0.62F, -5.399F, 1.615F, 0.0F),
                rotL(0.64F, -5.443F, 1.269F, 0.0F),
                rotL(0.66F, -5.474F, 0.874F, 0.0F),
                rotL(0.68F, -5.494F, 0.446F, 0.0F),
                rotL(0.7F, -5.5F, 0.0F, 0.0F),
                rotL(0.72F, -5.494F, -0.446F, 0.0F),
                rotL(0.74F, -5.474F, -0.874F, 0.0F),
                rotL(0.76F, -5.443F, -1.269F, 0.0F),
                rotL(0.78F, -5.399F, -1.615F, 0.0F),
                rotL(0.8F, -5.342F, -1.898F, 0.0F),
                rotL(0.82F, -5.273F, -2.111F, 0.0F),
                rotL(0.84F, -5.192F, -2.244F, 0.0F),
                rotL(0.86F, -5.099F, -2.297F, 0.0F),
                rotL(0.88F, -4.994F, -2.268F, 0.0F),
                rotL(0.9F, -4.878F, -2.162F, 0.0F),
                rotL(0.92F, -4.752F, -1.986F, 0.0F),
                rotL(0.94F, -4.615F, -1.751F, 0.0F),
                rotL(0.96F, -4.467F, -1.468F, 0.0F),
                rotL(0.98F, -4.31F, -1.152F, 0.0F),
                rotL(1.0F, -4.144F, -0.817F, 0.0F)
            ));
        }
        private static void ch_1_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.02F, -3.969F, -0.48F, 0.0F),
                rotL(1.04F, -3.786F, -0.154F, 0.0F),
                rotL(1.06F, -3.596F, 0.146F, 0.0F),
                rotL(1.08F, -3.398F, 0.411F, 0.0F),
                rotL(1.1F, -3.195F, 0.63F, 0.0F),
                rotL(1.12F, -2.985F, 0.798F, 0.0F),
                rotL(1.14F, -2.771F, 0.91F, 0.0F),
                rotL(1.16F, -2.552F, 0.968F, 0.0F),
                rotL(1.18F, -2.33F, 0.974F, 0.0F),
                rotL(1.2F, -2.105F, 0.933F, 0.0F),
                rotL(1.22F, -1.879F, 0.853F, 0.0F),
                rotL(1.24F, -1.652F, 0.744F, 0.0F),
                rotL(1.26F, -1.425F, 0.616F, 0.0F),
                rotL(1.3F, -0.977F, 0.347F, 0.0F),
                rotL(1.32F, -0.758F, 0.227F, 0.0F),
                rotL(1.34F, -0.546F, 0.127F, 0.0F),
                rotL(1.36F, -0.343F, 0.055F, 0.0F),
                rotL(1.38F, -0.155F, 0.013F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_1(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(69);
            ch_1_p0(kfs);
            ch_1_p1(kfs);
            b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_2_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, 0.07F, 0.018F, 0.0F),
                rotL(0.04F, 0.156F, 0.077F, 0.0F),
                rotL(0.06F, 0.248F, 0.178F, 0.0F),
                rotL(0.08F, 0.345F, 0.318F, 0.0F),
                rotL(0.1F, 0.444F, 0.486F, 0.0F),
                rotL(0.14F, 0.648F, 0.863F, 0.0F),
                rotL(0.16F, 0.751F, 1.042F, 0.0F),
                rotL(0.18F, 0.854F, 1.195F, 0.0F),
                rotL(0.2F, 0.957F, 1.306F, 0.0F),
                rotL(0.22F, 1.059F, 1.363F, 0.0F),
                rotL(0.24F, 1.16F, 1.355F, 0.0F),
                rotL(0.26F, 1.259F, 1.274F, 0.0F),
                rotL(0.28F, 1.357F, 1.117F, 0.0F),
                rotL(0.3F, 1.452F, 0.882F, 0.0F),
                rotL(0.32F, 1.545F, 0.575F, 0.0F),
                rotL(0.34F, 1.635F, 0.205F, 0.0F),
                rotL(0.36F, 1.721F, -0.216F, 0.0F),
                rotL(0.38F, 1.804F, -0.672F, 0.0F),
                rotL(0.42F, 1.959F, -1.612F, 0.0F),
                rotL(0.44F, 2.031F, -2.055F, 0.0F),
                rotL(0.46F, 2.098F, -2.451F, 0.0F),
                rotL(0.48F, 2.16F, -2.78F, 0.0F),
                rotL(0.5F, 2.217F, -3.027F, 0.0F),
                rotL(0.52F, 2.27F, -3.175F, 0.0F),
                rotL(0.54F, 2.318F, -3.215F, 0.0F),
                rotL(0.56F, 2.36F, -3.142F, 0.0F),
                rotL(0.58F, 2.397F, -2.955F, 0.0F),
                rotL(0.6F, 2.428F, -2.658F, 0.0F),
                rotL(0.62F, 2.454F, -2.26F, 0.0F),
                rotL(0.64F, 2.474F, -1.776F, 0.0F),
                rotL(0.66F, 2.488F, -1.224F, 0.0F),
                rotL(0.68F, 2.497F, -0.624F, 0.0F),
                rotL(0.7F, 2.5F, 0.0F, 0.0F),
                rotL(0.72F, 2.497F, 0.624F, 0.0F),
                rotL(0.74F, 2.488F, 1.224F, 0.0F),
                rotL(0.76F, 2.474F, 1.776F, 0.0F),
                rotL(0.78F, 2.454F, 2.26F, 0.0F),
                rotL(0.8F, 2.428F, 2.658F, 0.0F),
                rotL(0.82F, 2.397F, 2.955F, 0.0F),
                rotL(0.84F, 2.36F, 3.142F, 0.0F),
                rotL(0.86F, 2.318F, 3.215F, 0.0F),
                rotL(0.88F, 2.27F, 3.175F, 0.0F),
                rotL(0.9F, 2.217F, 3.027F, 0.0F),
                rotL(0.92F, 2.16F, 2.78F, 0.0F),
                rotL(0.94F, 2.098F, 2.451F, 0.0F),
                rotL(0.96F, 2.031F, 2.055F, 0.0F),
                rotL(0.98F, 1.959F, 1.612F, 0.0F),
                rotL(1.02F, 1.804F, 0.672F, 0.0F),
                rotL(1.04F, 1.721F, 0.216F, 0.0F)
            ));
        }
        private static void ch_2_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.06F, 1.635F, -0.205F, 0.0F),
                rotL(1.08F, 1.545F, -0.575F, 0.0F),
                rotL(1.1F, 1.452F, -0.882F, 0.0F),
                rotL(1.12F, 1.357F, -1.117F, 0.0F),
                rotL(1.14F, 1.259F, -1.274F, 0.0F),
                rotL(1.16F, 1.16F, -1.355F, 0.0F),
                rotL(1.18F, 1.059F, -1.363F, 0.0F),
                rotL(1.2F, 0.957F, -1.306F, 0.0F),
                rotL(1.22F, 0.854F, -1.195F, 0.0F),
                rotL(1.24F, 0.751F, -1.042F, 0.0F),
                rotL(1.26F, 0.648F, -0.863F, 0.0F),
                rotL(1.3F, 0.444F, -0.486F, 0.0F),
                rotL(1.32F, 0.345F, -0.318F, 0.0F),
                rotL(1.34F, 0.248F, -0.178F, 0.0F),
                rotL(1.36F, 0.156F, -0.077F, 0.0F),
                rotL(1.38F, 0.07F, -0.018F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_2(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(67);
            ch_2_p0(kfs);
            ch_2_p1(kfs);
            b.addAnimation("mid_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_3_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, 0.085F, 0.025F, 0.0F),
                rotL(0.04F, 0.187F, 0.11F, 0.0F),
                rotL(0.06F, 0.298F, 0.255F, 0.0F),
                rotL(0.08F, 0.414F, 0.454F, 0.0F),
                rotL(0.1F, 0.533F, 0.694F, 0.0F),
                rotL(0.12F, 0.654F, 0.96F, 0.0F),
                rotL(0.14F, 0.777F, 1.232F, 0.0F),
                rotL(0.16F, 0.901F, 1.488F, 0.0F),
                rotL(0.18F, 1.025F, 1.706F, 0.0F),
                rotL(0.2F, 1.148F, 1.866F, 0.0F),
                rotL(0.22F, 1.271F, 1.948F, 0.0F),
                rotL(0.24F, 1.392F, 1.936F, 0.0F),
                rotL(0.26F, 1.511F, 1.821F, 0.0F),
                rotL(0.28F, 1.628F, 1.595F, 0.0F),
                rotL(0.3F, 1.742F, 1.26F, 0.0F),
                rotL(0.32F, 1.854F, 0.822F, 0.0F),
                rotL(0.34F, 1.961F, 0.293F, 0.0F),
                rotL(0.36F, 2.065F, -0.309F, 0.0F),
                rotL(0.38F, 2.165F, -0.96F, 0.0F),
                rotL(0.4F, 2.26F, -1.635F, 0.0F),
                rotL(0.42F, 2.351F, -2.303F, 0.0F),
                rotL(0.44F, 2.437F, -2.935F, 0.0F),
                rotL(0.46F, 2.517F, -3.501F, 0.0F),
                rotL(0.48F, 2.592F, -3.972F, 0.0F),
                rotL(0.5F, 2.661F, -4.324F, 0.0F),
                rotL(0.52F, 2.724F, -4.536F, 0.0F),
                rotL(0.54F, 2.781F, -4.593F, 0.0F),
                rotL(0.56F, 2.832F, -4.489F, 0.0F),
                rotL(0.58F, 2.876F, -4.221F, 0.0F),
                rotL(0.6F, 2.914F, -3.797F, 0.0F),
                rotL(0.62F, 2.945F, -3.229F, 0.0F),
                rotL(0.64F, 2.969F, -2.538F, 0.0F),
                rotL(0.66F, 2.986F, -1.749F, 0.0F),
                rotL(0.68F, 2.997F, -0.892F, 0.0F),
                rotL(0.7F, 3.0F, 0.0F, 0.0F),
                rotL(0.72F, 2.997F, 0.892F, 0.0F),
                rotL(0.74F, 2.986F, 1.749F, 0.0F),
                rotL(0.76F, 2.969F, 2.538F, 0.0F),
                rotL(0.78F, 2.945F, 3.229F, 0.0F),
                rotL(0.8F, 2.914F, 3.797F, 0.0F),
                rotL(0.82F, 2.876F, 4.221F, 0.0F),
                rotL(0.84F, 2.832F, 4.489F, 0.0F),
                rotL(0.86F, 2.781F, 4.593F, 0.0F),
                rotL(0.88F, 2.724F, 4.536F, 0.0F),
                rotL(0.9F, 2.661F, 4.324F, 0.0F),
                rotL(0.92F, 2.592F, 3.972F, 0.0F),
                rotL(0.94F, 2.517F, 3.501F, 0.0F),
                rotL(0.96F, 2.437F, 2.935F, 0.0F),
                rotL(0.98F, 2.351F, 2.303F, 0.0F)
            ));
        }
        private static void ch_3_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 2.26F, 1.635F, 0.0F),
                rotL(1.02F, 2.165F, 0.96F, 0.0F),
                rotL(1.04F, 2.065F, 0.309F, 0.0F),
                rotL(1.06F, 1.961F, -0.293F, 0.0F),
                rotL(1.08F, 1.854F, -0.822F, 0.0F),
                rotL(1.1F, 1.742F, -1.26F, 0.0F),
                rotL(1.12F, 1.628F, -1.595F, 0.0F),
                rotL(1.14F, 1.511F, -1.821F, 0.0F),
                rotL(1.16F, 1.392F, -1.936F, 0.0F),
                rotL(1.18F, 1.271F, -1.948F, 0.0F),
                rotL(1.2F, 1.148F, -1.866F, 0.0F),
                rotL(1.22F, 1.025F, -1.706F, 0.0F),
                rotL(1.24F, 0.901F, -1.488F, 0.0F),
                rotL(1.26F, 0.777F, -1.232F, 0.0F),
                rotL(1.28F, 0.654F, -0.96F, 0.0F),
                rotL(1.3F, 0.533F, -0.694F, 0.0F),
                rotL(1.32F, 0.414F, -0.454F, 0.0F),
                rotL(1.34F, 0.298F, -0.255F, 0.0F),
                rotL(1.36F, 0.187F, -0.11F, 0.0F),
                rotL(1.38F, 0.085F, -0.025F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_3(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(71);
            ch_3_p0(kfs);
            ch_3_p1(kfs);
            b.addAnimation("pelvis_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_4_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.169F, -0.015F, 0.0F),
                rotL(0.04F, -0.375F, -0.066F, 0.0F),
                rotL(0.06F, -0.596F, -0.153F, 0.0F),
                rotL(0.08F, -0.827F, -0.272F, 0.0F),
                rotL(0.1F, -1.066F, -0.417F, 0.0F),
                rotL(0.14F, -1.555F, -0.739F, 0.0F),
                rotL(0.16F, -1.802F, -0.893F, 0.0F),
                rotL(0.18F, -2.05F, -1.024F, 0.0F),
                rotL(0.2F, -2.297F, -1.12F, 0.0F),
                rotL(0.22F, -2.542F, -1.169F, 0.0F),
                rotL(0.24F, -2.784F, -1.162F, 0.0F),
                rotL(0.26F, -3.023F, -1.092F, 0.0F),
                rotL(0.28F, -3.256F, -0.957F, 0.0F),
                rotL(0.3F, -3.485F, -0.756F, 0.0F),
                rotL(0.32F, -3.707F, -0.493F, 0.0F),
                rotL(0.34F, -3.923F, -0.176F, 0.0F),
                rotL(0.36F, -4.131F, 0.185F, 0.0F),
                rotL(0.38F, -4.33F, 0.576F, 0.0F),
                rotL(0.4F, -4.521F, 0.981F, 0.0F),
                rotL(0.42F, -4.702F, 1.382F, 0.0F),
                rotL(0.44F, -4.873F, 1.761F, 0.0F),
                rotL(0.46F, -5.034F, 2.101F, 0.0F),
                rotL(0.48F, -5.184F, 2.383F, 0.0F),
                rotL(0.5F, -5.322F, 2.594F, 0.0F),
                rotL(0.52F, -5.448F, 2.721F, 0.0F),
                rotL(0.54F, -5.562F, 2.756F, 0.0F),
                rotL(0.56F, -5.663F, 2.693F, 0.0F),
                rotL(0.58F, -5.752F, 2.533F, 0.0F),
                rotL(0.6F, -5.827F, 2.278F, 0.0F),
                rotL(0.62F, -5.889F, 1.937F, 0.0F),
                rotL(0.64F, -5.938F, 1.523F, 0.0F),
                rotL(0.66F, -5.972F, 1.049F, 0.0F),
                rotL(0.68F, -5.993F, 0.535F, 0.0F),
                rotL(0.7F, -6.0F, 0.0F, 0.0F),
                rotL(0.72F, -5.993F, -0.535F, 0.0F),
                rotL(0.74F, -5.972F, -1.049F, 0.0F),
                rotL(0.76F, -5.938F, -1.523F, 0.0F),
                rotL(0.78F, -5.889F, -1.937F, 0.0F),
                rotL(0.8F, -5.827F, -2.278F, 0.0F),
                rotL(0.82F, -5.752F, -2.533F, 0.0F),
                rotL(0.84F, -5.663F, -2.693F, 0.0F),
                rotL(0.86F, -5.562F, -2.756F, 0.0F),
                rotL(0.88F, -5.448F, -2.721F, 0.0F),
                rotL(0.9F, -5.322F, -2.594F, 0.0F),
                rotL(0.92F, -5.184F, -2.383F, 0.0F),
                rotL(0.94F, -5.034F, -2.101F, 0.0F),
                rotL(0.96F, -4.873F, -1.761F, 0.0F),
                rotL(0.98F, -4.702F, -1.382F, 0.0F),
                rotL(1.0F, -4.521F, -0.981F, 0.0F)
            ));
        }
        private static void ch_4_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.02F, -4.33F, -0.576F, 0.0F),
                rotL(1.04F, -4.131F, -0.185F, 0.0F),
                rotL(1.06F, -3.923F, 0.176F, 0.0F),
                rotL(1.08F, -3.707F, 0.493F, 0.0F),
                rotL(1.1F, -3.485F, 0.756F, 0.0F),
                rotL(1.12F, -3.256F, 0.957F, 0.0F),
                rotL(1.14F, -3.023F, 1.092F, 0.0F),
                rotL(1.16F, -2.784F, 1.162F, 0.0F),
                rotL(1.18F, -2.542F, 1.169F, 0.0F),
                rotL(1.2F, -2.297F, 1.12F, 0.0F),
                rotL(1.22F, -2.05F, 1.024F, 0.0F),
                rotL(1.24F, -1.802F, 0.893F, 0.0F),
                rotL(1.26F, -1.555F, 0.739F, 0.0F),
                rotL(1.3F, -1.066F, 0.417F, 0.0F),
                rotL(1.32F, -0.827F, 0.272F, 0.0F),
                rotL(1.34F, -0.596F, 0.153F, 0.0F),
                rotL(1.36F, -0.375F, 0.066F, 0.0F),
                rotL(1.38F, -0.169F, 0.015F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_4(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(69);
            ch_4_p0(kfs);
            ch_4_p1(kfs);
            b.addAnimation("neck_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_5_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.211F, 0.0F, 0.024F),
                rotL(0.04F, -0.468F, 0.0F, 0.106F),
                rotL(0.06F, -0.745F, 0.0F, 0.251F),
                rotL(0.08F, -1.034F, 0.0F, 0.46F),
                rotL(0.1F, -1.332F, 0.0F, 0.732F),
                rotL(0.12F, -1.636F, 0.0F, 1.063F),
                rotL(0.14F, -1.943F, 0.0F, 1.447F),
                rotL(0.16F, -2.253F, 0.0F, 1.877F),
                rotL(0.18F, -2.562F, 0.0F, 2.346F),
                rotL(0.2F, -2.871F, 0.0F, 2.843F),
                rotL(0.22F, -3.177F, 0.0F, 3.359F),
                rotL(0.26F, -3.778F, 0.0F, 4.401F),
                rotL(0.28F, -4.071F, 0.0F, 4.904F),
                rotL(0.3F, -4.356F, 0.0F, 5.38F),
                rotL(0.32F, -4.634F, 0.0F, 5.817F),
                rotL(0.34F, -4.904F, 0.0F, 6.205F),
                rotL(0.36F, -5.163F, 0.0F, 6.534F),
                rotL(0.38F, -5.413F, 0.0F, 6.794F),
                rotL(0.4F, -5.651F, 0.0F, 6.979F),
                rotL(0.42F, -5.878F, 0.0F, 7.081F),
                rotL(0.44F, -6.092F, 0.0F, 7.095F),
                rotL(0.46F, -6.293F, 0.0F, 7.019F),
                rotL(0.48F, -6.48F, 0.0F, 6.85F),
                rotL(0.5F, -6.652F, 0.0F, 6.588F),
                rotL(0.52F, -6.81F, 0.0F, 6.235F),
                rotL(0.54F, -6.953F, 0.0F, 5.794F),
                rotL(0.56F, -7.079F, 0.0F, 5.271F),
                rotL(0.58F, -7.19F, 0.0F, 4.671F),
                rotL(0.6F, -7.284F, 0.0F, 4.003F),
                rotL(0.62F, -7.362F, 0.0F, 3.276F),
                rotL(0.64F, -7.422F, 0.0F, 2.501F),
                rotL(0.66F, -7.465F, 0.0F, 1.688F),
                rotL(0.68F, -7.491F, 0.0F, 0.851F),
                rotL(0.7F, -7.5F, 0.0F, 0.0F),
                rotL(0.72F, -7.491F, 0.0F, -0.851F),
                rotL(0.74F, -7.465F, 0.0F, -1.688F),
                rotL(0.76F, -7.422F, 0.0F, -2.501F),
                rotL(0.78F, -7.362F, 0.0F, -3.276F),
                rotL(0.8F, -7.284F, 0.0F, -4.003F),
                rotL(0.82F, -7.19F, 0.0F, -4.671F),
                rotL(0.84F, -7.079F, 0.0F, -5.271F),
                rotL(0.86F, -6.953F, 0.0F, -5.794F),
                rotL(0.88F, -6.81F, 0.0F, -6.235F),
                rotL(0.9F, -6.652F, 0.0F, -6.588F),
                rotL(0.92F, -6.48F, 0.0F, -6.85F),
                rotL(0.94F, -6.293F, 0.0F, -7.019F),
                rotL(0.96F, -6.092F, 0.0F, -7.095F),
                rotL(0.98F, -5.878F, 0.0F, -7.081F),
                rotL(1.0F, -5.651F, 0.0F, -6.979F)
            ));
        }
        private static void ch_5_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.02F, -5.413F, 0.0F, -6.794F),
                rotL(1.04F, -5.163F, 0.0F, -6.534F),
                rotL(1.06F, -4.904F, 0.0F, -6.205F),
                rotL(1.08F, -4.634F, 0.0F, -5.817F),
                rotL(1.1F, -4.356F, 0.0F, -5.38F),
                rotL(1.12F, -4.071F, 0.0F, -4.904F),
                rotL(1.14F, -3.778F, 0.0F, -4.401F),
                rotL(1.18F, -3.177F, 0.0F, -3.359F),
                rotL(1.2F, -2.871F, 0.0F, -2.843F),
                rotL(1.22F, -2.562F, 0.0F, -2.346F),
                rotL(1.24F, -2.253F, 0.0F, -1.877F),
                rotL(1.26F, -1.943F, 0.0F, -1.447F),
                rotL(1.28F, -1.636F, 0.0F, -1.063F),
                rotL(1.3F, -1.332F, 0.0F, -0.732F),
                rotL(1.32F, -1.034F, 0.0F, -0.46F),
                rotL(1.34F, -0.745F, 0.0F, -0.251F),
                rotL(1.36F, -0.468F, 0.0F, -0.106F),
                rotL(1.38F, -0.211F, 0.0F, -0.024F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_5(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(69);
            ch_5_p0(kfs);
            ch_5_p1(kfs);
            b.addAnimation("head_group", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_6_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.723F, 0.0F, 0.0F),
                rotL(0.04F, -1.641F, 0.0F, 0.0F),
                rotL(0.06F, -2.663F, 0.0F, 0.0F),
                rotL(0.08F, -3.751F, 0.0F, 0.0F),
                rotL(0.12F, -5.998F, 0.0F, 0.0F),
                rotL(0.14F, -7.094F, 0.0F, 0.0F),
                rotL(0.16F, -8.136F, 0.0F, 0.0F),
                rotL(0.18F, -9.103F, 0.0F, 0.0F),
                rotL(0.2F, -9.985F, 0.0F, 0.0F),
                rotL(0.22F, -10.78F, 0.0F, 0.0F),
                rotL(0.24F, -11.496F, 0.0F, 0.0F),
                rotL(0.26F, -12.152F, 0.0F, 0.0F),
                rotL(0.3F, -13.386F, 0.0F, 0.0F),
                rotL(0.32F, -14.027F, 0.0F, 0.0F),
                rotL(0.34F, -14.725F, 0.0F, 0.0F),
                rotL(0.36F, -15.505F, 0.0F, 0.0F),
                rotL(0.38F, -16.384F, 0.0F, 0.0F),
                rotL(0.4F, -17.365F, 0.0F, 0.0F),
                rotL(0.42F, -18.441F, 0.0F, 0.0F),
                rotL(0.44F, -19.593F, 0.0F, 0.0F),
                rotL(0.48F, -21.985F, 0.0F, 0.0F),
                rotL(0.5F, -23.137F, 0.0F, 0.0F),
                rotL(0.52F, -24.194F, 0.0F, 0.0F),
                rotL(0.54F, -25.11F, 0.0F, 0.0F),
                rotL(0.56F, -25.842F, 0.0F, 0.0F),
                rotL(0.58F, -26.361F, 0.0F, 0.0F),
                rotL(0.6F, -26.648F, 0.0F, 0.0F),
                rotL(0.62F, -26.699F, 0.0F, 0.0F),
                rotL(0.64F, -26.528F, 0.0F, 0.0F),
                rotL(0.66F, -26.161F, 0.0F, 0.0F),
                rotL(0.68F, -25.635F, 0.0F, 0.0F),
                rotL(0.7F, -25.0F, 0.0F, 0.0F),
                rotL(0.72F, -24.307F, 0.0F, 0.0F),
                rotL(0.74F, -23.608F, 0.0F, 0.0F),
                rotL(0.76F, -22.952F, 0.0F, 0.0F),
                rotL(0.78F, -22.378F, 0.0F, 0.0F),
                rotL(0.8F, -21.913F, 0.0F, 0.0F),
                rotL(0.82F, -21.573F, 0.0F, 0.0F),
                rotL(0.84F, -21.354F, 0.0F, 0.0F),
                rotL(0.86F, -21.241F, 0.0F, 0.0F),
                rotL(0.88F, -21.207F, 0.0F, 0.0F),
                rotL(0.92F, -21.213F, 0.0F, 0.0F),
                rotL(0.94F, -21.163F, 0.0F, 0.0F),
                rotL(0.96F, -21.02F, 0.0F, 0.0F),
                rotL(0.98F, -20.744F, 0.0F, 0.0F),
                rotL(1.0F, -20.31F, 0.0F, 0.0F),
                rotL(1.02F, -19.702F, 0.0F, 0.0F),
                rotL(1.04F, -18.917F, 0.0F, 0.0F),
                rotL(1.06F, -17.965F, 0.0F, 0.0F)
            ));
        }
        private static void ch_6_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.08F, -16.868F, 0.0F, 0.0F),
                rotL(1.1F, -15.656F, 0.0F, 0.0F),
                rotL(1.12F, -14.366F, 0.0F, 0.0F),
                rotL(1.16F, -11.704F, 0.0F, 0.0F),
                rotL(1.18F, -10.402F, 0.0F, 0.0F),
                rotL(1.2F, -9.155F, 0.0F, 0.0F),
                rotL(1.22F, -7.979F, 0.0F, 0.0F),
                rotL(1.24F, -6.882F, 0.0F, 0.0F),
                rotL(1.26F, -5.862F, 0.0F, 0.0F),
                rotL(1.28F, -4.908F, 0.0F, 0.0F),
                rotL(1.3F, -4.007F, 0.0F, 0.0F),
                rotL(1.32F, -3.144F, 0.0F, 0.0F),
                rotL(1.34F, -2.304F, 0.0F, 0.0F),
                rotL(1.36F, -1.481F, 0.0F, 0.0F),
                rotL(1.38F, -0.685F, 0.0F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_6(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(66);
            ch_6_p0(kfs);
            ch_6_p1(kfs);
            b.addAnimation("jaw_ul_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_7_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.685F, 0.0F, 0.0F),
                rotL(0.04F, -1.481F, 0.0F, 0.0F),
                rotL(0.06F, -2.304F, 0.0F, 0.0F),
                rotL(0.08F, -3.144F, 0.0F, 0.0F),
                rotL(0.1F, -4.007F, 0.0F, 0.0F),
                rotL(0.12F, -4.908F, 0.0F, 0.0F),
                rotL(0.14F, -5.862F, 0.0F, 0.0F),
                rotL(0.16F, -6.882F, 0.0F, 0.0F),
                rotL(0.18F, -7.979F, 0.0F, 0.0F),
                rotL(0.2F, -9.155F, 0.0F, 0.0F),
                rotL(0.22F, -10.402F, 0.0F, 0.0F),
                rotL(0.24F, -11.704F, 0.0F, 0.0F),
                rotL(0.28F, -14.366F, 0.0F, 0.0F),
                rotL(0.3F, -15.656F, 0.0F, 0.0F),
                rotL(0.32F, -16.868F, 0.0F, 0.0F),
                rotL(0.34F, -17.965F, 0.0F, 0.0F),
                rotL(0.36F, -18.917F, 0.0F, 0.0F),
                rotL(0.38F, -19.702F, 0.0F, 0.0F),
                rotL(0.4F, -20.31F, 0.0F, 0.0F),
                rotL(0.42F, -20.744F, 0.0F, 0.0F),
                rotL(0.44F, -21.02F, 0.0F, 0.0F),
                rotL(0.46F, -21.163F, 0.0F, 0.0F),
                rotL(0.48F, -21.213F, 0.0F, 0.0F),
                rotL(0.52F, -21.207F, 0.0F, 0.0F),
                rotL(0.54F, -21.241F, 0.0F, 0.0F),
                rotL(0.56F, -21.354F, 0.0F, 0.0F),
                rotL(0.58F, -21.573F, 0.0F, 0.0F),
                rotL(0.6F, -21.913F, 0.0F, 0.0F),
                rotL(0.62F, -22.378F, 0.0F, 0.0F),
                rotL(0.64F, -22.952F, 0.0F, 0.0F),
                rotL(0.66F, -23.608F, 0.0F, 0.0F),
                rotL(0.68F, -24.307F, 0.0F, 0.0F),
                rotL(0.7F, -25.0F, 0.0F, 0.0F),
                rotL(0.72F, -25.635F, 0.0F, 0.0F),
                rotL(0.74F, -26.161F, 0.0F, 0.0F),
                rotL(0.76F, -26.528F, 0.0F, 0.0F),
                rotL(0.78F, -26.699F, 0.0F, 0.0F),
                rotL(0.8F, -26.648F, 0.0F, 0.0F),
                rotL(0.82F, -26.361F, 0.0F, 0.0F),
                rotL(0.84F, -25.842F, 0.0F, 0.0F),
                rotL(0.86F, -25.11F, 0.0F, 0.0F),
                rotL(0.88F, -24.194F, 0.0F, 0.0F),
                rotL(0.9F, -23.137F, 0.0F, 0.0F),
                rotL(0.92F, -21.985F, 0.0F, 0.0F),
                rotL(0.96F, -19.593F, 0.0F, 0.0F),
                rotL(0.98F, -18.441F, 0.0F, 0.0F),
                rotL(1.0F, -17.365F, 0.0F, 0.0F),
                rotL(1.02F, -16.384F, 0.0F, 0.0F),
                rotL(1.04F, -15.505F, 0.0F, 0.0F)
            ));
        }
        private static void ch_7_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.06F, -14.725F, 0.0F, 0.0F),
                rotL(1.08F, -14.027F, 0.0F, 0.0F),
                rotL(1.1F, -13.386F, 0.0F, 0.0F),
                rotL(1.14F, -12.152F, 0.0F, 0.0F),
                rotL(1.16F, -11.496F, 0.0F, 0.0F),
                rotL(1.18F, -10.78F, 0.0F, 0.0F),
                rotL(1.2F, -9.985F, 0.0F, 0.0F),
                rotL(1.22F, -9.103F, 0.0F, 0.0F),
                rotL(1.24F, -8.136F, 0.0F, 0.0F),
                rotL(1.26F, -7.094F, 0.0F, 0.0F),
                rotL(1.28F, -5.998F, 0.0F, 0.0F),
                rotL(1.32F, -3.751F, 0.0F, 0.0F),
                rotL(1.34F, -2.663F, 0.0F, 0.0F),
                rotL(1.36F, -1.641F, 0.0F, 0.0F),
                rotL(1.38F, -0.723F, 0.0F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_7(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(66);
            ch_7_p0(kfs);
            ch_7_p1(kfs);
            b.addAnimation("jaw_ur_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_8_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.657F, 0.0F, 0.0F),
                rotL(0.04F, -1.418F, 0.0F, 0.0F),
                rotL(0.06F, -2.204F, 0.0F, 0.0F),
                rotL(0.08F, -3.006F, 0.0F, 0.0F),
                rotL(0.1F, -3.83F, 0.0F, 0.0F),
                rotL(0.12F, -4.69F, 0.0F, 0.0F),
                rotL(0.14F, -5.603F, 0.0F, 0.0F),
                rotL(0.16F, -6.582F, 0.0F, 0.0F),
                rotL(0.18F, -7.638F, 0.0F, 0.0F),
                rotL(0.2F, -8.772F, 0.0F, 0.0F),
                rotL(0.22F, -9.979F, 0.0F, 0.0F),
                rotL(0.24F, -11.241F, 0.0F, 0.0F),
                rotL(0.28F, -13.824F, 0.0F, 0.0F),
                rotL(0.3F, -15.075F, 0.0F, 0.0F),
                rotL(0.32F, -16.25F, 0.0F, 0.0F),
                rotL(0.34F, -17.311F, 0.0F, 0.0F),
                rotL(0.36F, -18.228F, 0.0F, 0.0F),
                rotL(0.38F, -18.98F, 0.0F, 0.0F),
                rotL(0.4F, -19.557F, 0.0F, 0.0F),
                rotL(0.42F, -19.96F, 0.0F, 0.0F),
                rotL(0.44F, -20.207F, 0.0F, 0.0F),
                rotL(0.46F, -20.325F, 0.0F, 0.0F),
                rotL(0.48F, -20.349F, 0.0F, 0.0F),
                rotL(0.52F, -20.299F, 0.0F, 0.0F),
                rotL(0.54F, -20.314F, 0.0F, 0.0F),
                rotL(0.56F, -20.41F, 0.0F, 0.0F),
                rotL(0.58F, -20.614F, 0.0F, 0.0F),
                rotL(0.6F, -20.942F, 0.0F, 0.0F),
                rotL(0.62F, -21.396F, 0.0F, 0.0F),
                rotL(0.64F, -21.962F, 0.0F, 0.0F),
                rotL(0.66F, -22.613F, 0.0F, 0.0F),
                rotL(0.7F, -24.0F, 0.0F, 0.0F),
                rotL(0.72F, -24.637F, 0.0F, 0.0F),
                rotL(0.74F, -25.165F, 0.0F, 0.0F),
                rotL(0.76F, -25.539F, 0.0F, 0.0F),
                rotL(0.78F, -25.718F, 0.0F, 0.0F),
                rotL(0.8F, -25.677F, 0.0F, 0.0F),
                rotL(0.82F, -25.402F, 0.0F, 0.0F),
                rotL(0.84F, -24.898F, 0.0F, 0.0F),
                rotL(0.86F, -24.183F, 0.0F, 0.0F),
                rotL(0.88F, -23.286F, 0.0F, 0.0F),
                rotL(0.9F, -22.25F, 0.0F, 0.0F),
                rotL(0.92F, -21.121F, 0.0F, 0.0F),
                rotL(0.94F, -19.948F, 0.0F, 0.0F),
                rotL(0.96F, -18.78F, 0.0F, 0.0F),
                rotL(0.98F, -17.657F, 0.0F, 0.0F),
                rotL(1.0F, -16.611F, 0.0F, 0.0F),
                rotL(1.02F, -15.662F, 0.0F, 0.0F),
                rotL(1.04F, -14.817F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.06F, -14.072F, 0.0F, 0.0F),
                rotL(1.08F, -13.409F, 0.0F, 0.0F),
                rotL(1.1F, -12.805F, 0.0F, 0.0F),
                rotL(1.12F, -12.229F, 0.0F, 0.0F),
                rotL(1.14F, -11.648F, 0.0F, 0.0F),
                rotL(1.16F, -11.033F, 0.0F, 0.0F),
                rotL(1.18F, -10.357F, 0.0F, 0.0F),
                rotL(1.2F, -9.603F, 0.0F, 0.0F),
                rotL(1.22F, -8.762F, 0.0F, 0.0F),
                rotL(1.24F, -7.835F, 0.0F, 0.0F),
                rotL(1.26F, -6.835F, 0.0F, 0.0F),
                rotL(1.28F, -5.779F, 0.0F, 0.0F),
                rotL(1.32F, -3.613F, 0.0F, 0.0F),
                rotL(1.34F, -2.563F, 0.0F, 0.0F),
                rotL(1.36F, -1.578F, 0.0F, 0.0F),
                rotL(1.38F, -0.695F, 0.0F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_8(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(67);
            ch_8_p0(kfs);
            ch_8_p1(kfs);
            b.addAnimation("jaw_dl_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_9_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.695F, 0.0F, 0.0F),
                rotL(0.04F, -1.578F, 0.0F, 0.0F),
                rotL(0.06F, -2.563F, 0.0F, 0.0F),
                rotL(0.08F, -3.613F, 0.0F, 0.0F),
                rotL(0.12F, -5.779F, 0.0F, 0.0F),
                rotL(0.14F, -6.835F, 0.0F, 0.0F),
                rotL(0.16F, -7.835F, 0.0F, 0.0F),
                rotL(0.18F, -8.762F, 0.0F, 0.0F),
                rotL(0.2F, -9.603F, 0.0F, 0.0F),
                rotL(0.22F, -10.357F, 0.0F, 0.0F),
                rotL(0.24F, -11.033F, 0.0F, 0.0F),
                rotL(0.26F, -11.648F, 0.0F, 0.0F),
                rotL(0.3F, -12.805F, 0.0F, 0.0F),
                rotL(0.32F, -13.409F, 0.0F, 0.0F),
                rotL(0.34F, -14.072F, 0.0F, 0.0F),
                rotL(0.36F, -14.817F, 0.0F, 0.0F),
                rotL(0.38F, -15.662F, 0.0F, 0.0F),
                rotL(0.4F, -16.611F, 0.0F, 0.0F),
                rotL(0.42F, -17.657F, 0.0F, 0.0F),
                rotL(0.44F, -18.78F, 0.0F, 0.0F),
                rotL(0.46F, -19.948F, 0.0F, 0.0F),
                rotL(0.48F, -21.121F, 0.0F, 0.0F),
                rotL(0.5F, -22.25F, 0.0F, 0.0F),
                rotL(0.52F, -23.286F, 0.0F, 0.0F),
                rotL(0.54F, -24.183F, 0.0F, 0.0F),
                rotL(0.56F, -24.898F, 0.0F, 0.0F),
                rotL(0.58F, -25.402F, 0.0F, 0.0F),
                rotL(0.6F, -25.677F, 0.0F, 0.0F),
                rotL(0.62F, -25.718F, 0.0F, 0.0F),
                rotL(0.64F, -25.539F, 0.0F, 0.0F),
                rotL(0.66F, -25.165F, 0.0F, 0.0F),
                rotL(0.68F, -24.637F, 0.0F, 0.0F),
                rotL(0.7F, -24.0F, 0.0F, 0.0F),
                rotL(0.74F, -22.613F, 0.0F, 0.0F),
                rotL(0.76F, -21.962F, 0.0F, 0.0F),
                rotL(0.78F, -21.396F, 0.0F, 0.0F),
                rotL(0.8F, -20.942F, 0.0F, 0.0F),
                rotL(0.82F, -20.614F, 0.0F, 0.0F),
                rotL(0.84F, -20.41F, 0.0F, 0.0F),
                rotL(0.86F, -20.314F, 0.0F, 0.0F),
                rotL(0.88F, -20.299F, 0.0F, 0.0F),
                rotL(0.92F, -20.349F, 0.0F, 0.0F),
                rotL(0.94F, -20.325F, 0.0F, 0.0F),
                rotL(0.96F, -20.207F, 0.0F, 0.0F),
                rotL(0.98F, -19.96F, 0.0F, 0.0F),
                rotL(1.0F, -19.557F, 0.0F, 0.0F),
                rotL(1.02F, -18.98F, 0.0F, 0.0F),
                rotL(1.04F, -18.228F, 0.0F, 0.0F),
                rotL(1.06F, -17.311F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.08F, -16.25F, 0.0F, 0.0F),
                rotL(1.1F, -15.075F, 0.0F, 0.0F),
                rotL(1.12F, -13.824F, 0.0F, 0.0F),
                rotL(1.16F, -11.241F, 0.0F, 0.0F),
                rotL(1.18F, -9.979F, 0.0F, 0.0F),
                rotL(1.2F, -8.772F, 0.0F, 0.0F),
                rotL(1.22F, -7.638F, 0.0F, 0.0F),
                rotL(1.24F, -6.582F, 0.0F, 0.0F),
                rotL(1.26F, -5.603F, 0.0F, 0.0F),
                rotL(1.28F, -4.69F, 0.0F, 0.0F),
                rotL(1.3F, -3.83F, 0.0F, 0.0F),
                rotL(1.32F, -3.006F, 0.0F, 0.0F),
                rotL(1.34F, -2.204F, 0.0F, 0.0F),
                rotL(1.36F, -1.418F, 0.0F, 0.0F),
                rotL(1.38F, -0.657F, 0.0F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_9(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(66);
            ch_9_p0(kfs);
            ch_9_p1(kfs);
            b.addAnimation("jaw_dr_hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_10_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.113F, 0.047F, 0.0F),
                rotL(0.04F, -0.25F, -0.052F, 0.0F),
                rotL(0.06F, -0.397F, -0.329F, 0.0F),
                rotL(0.08F, -0.552F, -0.784F, 0.0F),
                rotL(0.1F, -0.711F, -1.399F, 0.0F),
                rotL(0.12F, -0.873F, -2.141F, 0.0F),
                rotL(0.14F, -1.036F, -2.965F, 0.0F),
                rotL(0.16F, -1.201F, -3.814F, 0.0F),
                rotL(0.18F, -1.367F, -4.628F, 0.0F),
                rotL(0.2F, -1.531F, -5.344F, 0.0F),
                rotL(0.22F, -1.695F, -5.899F, 0.0F),
                rotL(0.24F, -1.856F, -6.237F, 0.0F),
                rotL(0.26F, -2.015F, -6.31F, 0.0F),
                rotL(0.28F, -2.171F, -6.083F, 0.0F),
                rotL(0.3F, -2.323F, -5.536F, 0.0F),
                rotL(0.32F, -2.472F, -4.663F, 0.0F),
                rotL(0.34F, -2.615F, -3.478F, 0.0F),
                rotL(0.36F, -2.754F, -2.011F, 0.0F),
                rotL(0.38F, -2.887F, -0.31F, 0.0F),
                rotL(0.4F, -3.014F, 1.564F, 0.0F),
                rotL(0.42F, -3.135F, 3.538F, 0.0F),
                rotL(0.44F, -3.249F, 5.53F, 0.0F),
                rotL(0.46F, -3.356F, 7.453F, 0.0F),
                rotL(0.48F, -3.456F, 9.22F, 0.0F),
                rotL(0.5F, -3.548F, 10.749F, 0.0F),
                rotL(0.52F, -3.632F, 11.964F, 0.0F),
                rotL(0.54F, -3.708F, 12.801F, 0.0F),
                rotL(0.56F, -3.776F, 13.214F, 0.0F),
                rotL(0.58F, -3.835F, 13.17F, 0.0F),
                rotL(0.6F, -3.885F, 12.661F, 0.0F),
                rotL(0.62F, -3.926F, 11.695F, 0.0F),
                rotL(0.64F, -3.958F, 10.303F, 0.0F),
                rotL(0.66F, -3.982F, 8.533F, 0.0F),
                rotL(0.68F, -3.995F, 6.452F, 0.0F),
                rotL(0.7F, -4.0F, 4.137F, 0.0F),
                rotL(0.72F, -3.995F, 1.681F, 0.0F),
                rotL(0.74F, -3.982F, -0.822F, 0.0F),
                rotL(0.76F, -3.958F, -3.274F, 0.0F),
                rotL(0.78F, -3.926F, -5.579F, 0.0F),
                rotL(0.8F, -3.885F, -7.651F, 0.0F),
                rotL(0.82F, -3.835F, -9.411F, 0.0F),
                rotL(0.84F, -3.776F, -10.8F, 0.0F),
                rotL(0.86F, -3.708F, -11.772F, 0.0F),
                rotL(0.88F, -3.632F, -12.301F, 0.0F),
                rotL(0.9F, -3.548F, -12.382F, 0.0F),
                rotL(0.92F, -3.456F, -12.03F, 0.0F),
                rotL(0.94F, -3.356F, -11.278F, 0.0F),
                rotL(0.96F, -3.249F, -10.174F, 0.0F),
                rotL(0.98F, -3.135F, -8.784F, 0.0F)
            ));
        }
        private static void ch_10_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -3.014F, -7.181F, 0.0F),
                rotL(1.02F, -2.887F, -5.446F, 0.0F),
                rotL(1.04F, -2.754F, -3.662F, 0.0F),
                rotL(1.06F, -2.615F, -1.91F, 0.0F),
                rotL(1.08F, -2.472F, -0.266F, 0.0F),
                rotL(1.1F, -2.323F, 1.206F, 0.0F),
                rotL(1.12F, -2.171F, 2.45F, 0.0F),
                rotL(1.14F, -2.015F, 3.43F, 0.0F),
                rotL(1.16F, -1.856F, 4.122F, 0.0F),
                rotL(1.18F, -1.695F, 4.521F, 0.0F),
                rotL(1.2F, -1.531F, 4.639F, 0.0F),
                rotL(1.22F, -1.367F, 4.502F, 0.0F),
                rotL(1.24F, -1.201F, 4.148F, 0.0F),
                rotL(1.26F, -1.036F, 3.627F, 0.0F),
                rotL(1.28F, -0.873F, 2.997F, 0.0F),
                rotL(1.3F, -0.711F, 2.315F, 0.0F),
                rotL(1.32F, -0.552F, 1.643F, 0.0F),
                rotL(1.34F, -0.397F, 1.034F, 0.0F),
                rotL(1.36F, -0.25F, 0.535F, 0.0F),
                rotL(1.38F, -0.113F, 0.182F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_10(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(71);
            ch_10_p0(kfs);
            ch_10_p1(kfs);
            b.addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_11_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.085F, 0.295F, 0.0F),
                rotL(0.04F, -0.187F, 0.48F, 0.0F),
                rotL(0.06F, -0.298F, 0.462F, 0.0F),
                rotL(0.08F, -0.414F, 0.203F, 0.0F),
                rotL(0.1F, -0.533F, -0.311F, 0.0F),
                rotL(0.12F, -0.654F, -1.074F, 0.0F),
                rotL(0.14F, -0.777F, -2.057F, 0.0F),
                rotL(0.16F, -0.901F, -3.212F, 0.0F),
                rotL(0.18F, -1.025F, -4.478F, 0.0F),
                rotL(0.2F, -1.148F, -5.78F, 0.0F),
                rotL(0.22F, -1.271F, -7.035F, 0.0F),
                rotL(0.24F, -1.392F, -8.157F, 0.0F),
                rotL(0.26F, -1.511F, -9.062F, 0.0F),
                rotL(0.28F, -1.628F, -9.671F, 0.0F),
                rotL(0.3F, -1.742F, -9.918F, 0.0F),
                rotL(0.32F, -1.854F, -9.752F, 0.0F),
                rotL(0.34F, -1.961F, -9.143F, 0.0F),
                rotL(0.36F, -2.065F, -8.08F, 0.0F),
                rotL(0.38F, -2.165F, -6.575F, 0.0F),
                rotL(0.4F, -2.26F, -4.666F, 0.0F),
                rotL(0.42F, -2.351F, -2.41F, 0.0F),
                rotL(0.44F, -2.437F, 0.115F, 0.0F),
                rotL(0.46F, -2.517F, 2.813F, 0.0F),
                rotL(0.48F, -2.592F, 5.578F, 0.0F),
                rotL(0.5F, -2.661F, 8.296F, 0.0F),
                rotL(0.52F, -2.724F, 10.85F, 0.0F),
                rotL(0.54F, -2.781F, 13.127F, 0.0F),
                rotL(0.56F, -2.832F, 15.024F, 0.0F),
                rotL(0.58F, -2.876F, 16.453F, 0.0F),
                rotL(0.6F, -2.914F, 17.342F, 0.0F),
                rotL(0.62F, -2.945F, 17.643F, 0.0F),
                rotL(0.64F, -2.969F, 17.335F, 0.0F),
                rotL(0.66F, -2.986F, 16.419F, 0.0F),
                rotL(0.68F, -2.997F, 14.927F, 0.0F),
                rotL(0.7F, -3.0F, 12.912F, 0.0F),
                rotL(0.72F, -2.997F, 10.454F, 0.0F),
                rotL(0.74F, -2.986F, 7.647F, 0.0F),
                rotL(0.76F, -2.969F, 4.604F, 0.0F),
                rotL(0.78F, -2.945F, 1.446F, 0.0F),
                rotL(0.8F, -2.914F, -1.704F, 0.0F),
                rotL(0.82F, -2.876F, -4.721F, 0.0F),
                rotL(0.84F, -2.832F, -7.492F, 0.0F),
                rotL(0.86F, -2.781F, -9.914F, 0.0F),
                rotL(0.88F, -2.724F, -11.902F, 0.0F),
                rotL(0.9F, -2.661F, -13.393F, 0.0F),
                rotL(0.92F, -2.592F, -14.347F, 0.0F),
                rotL(0.94F, -2.517F, -14.75F, 0.0F),
                rotL(0.96F, -2.437F, -14.61F, 0.0F),
                rotL(0.98F, -2.351F, -13.964F, 0.0F)
            ));
        }
        private static void ch_11_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, -2.26F, -12.866F, 0.0F),
                rotL(1.02F, -2.165F, -11.391F, 0.0F),
                rotL(1.04F, -2.065F, -9.628F, 0.0F),
                rotL(1.06F, -1.961F, -7.673F, 0.0F),
                rotL(1.08F, -1.854F, -5.63F, 0.0F),
                rotL(1.1F, -1.742F, -3.597F, 0.0F),
                rotL(1.12F, -1.628F, -1.669F, 0.0F),
                rotL(1.14F, -1.511F, 0.071F, 0.0F),
                rotL(1.16F, -1.392F, 1.556F, 0.0F),
                rotL(1.18F, -1.271F, 2.735F, 0.0F),
                rotL(1.2F, -1.148F, 3.58F, 0.0F),
                rotL(1.22F, -1.025F, 4.082F, 0.0F),
                rotL(1.24F, -0.901F, 4.253F, 0.0F),
                rotL(1.26F, -0.777F, 4.124F, 0.0F),
                rotL(1.28F, -0.654F, 3.743F, 0.0F),
                rotL(1.3F, -0.533F, 3.171F, 0.0F),
                rotL(1.32F, -0.414F, 2.479F, 0.0F),
                rotL(1.34F, -0.298F, 1.74F, 0.0F),
                rotL(1.36F, -0.187F, 1.03F, 0.0F),
                rotL(1.38F, -0.085F, 0.421F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_11(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(71);
            ch_11_p0(kfs);
            ch_11_p1(kfs);
            b.addAnimation("tail_2_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_12_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, -0.056F, 0.558F, 0.0F),
                rotL(0.04F, -0.125F, 1.11F, 0.0F),
                rotL(0.06F, -0.199F, 1.508F, 0.0F),
                rotL(0.08F, -0.276F, 1.667F, 0.0F),
                rotL(0.1F, -0.355F, 1.53F, 0.0F),
                rotL(0.12F, -0.436F, 1.061F, 0.0F),
                rotL(0.14F, -0.518F, 0.247F, 0.0F),
                rotL(0.16F, -0.601F, -0.897F, 0.0F),
                rotL(0.18F, -0.683F, -2.333F, 0.0F),
                rotL(0.2F, -0.766F, -4.002F, 0.0F),
                rotL(0.22F, -0.847F, -5.822F, 0.0F),
                rotL(0.24F, -0.928F, -7.698F, 0.0F),
                rotL(0.26F, -1.008F, -9.523F, 0.0F),
                rotL(0.28F, -1.085F, -11.185F, 0.0F),
                rotL(0.3F, -1.162F, -12.576F, 0.0F),
                rotL(0.32F, -1.236F, -13.594F, 0.0F),
                rotL(0.34F, -1.308F, -14.149F, 0.0F),
                rotL(0.36F, -1.377F, -14.172F, 0.0F),
                rotL(0.38F, -1.443F, -13.618F, 0.0F),
                rotL(0.4F, -1.507F, -12.467F, 0.0F),
                rotL(0.42F, -1.567F, -10.729F, 0.0F),
                rotL(0.44F, -1.625F, -8.444F, 0.0F),
                rotL(0.46F, -1.678F, -5.677F, 0.0F),
                rotL(0.48F, -1.728F, -2.523F, 0.0F),
                rotL(0.5F, -1.774F, 0.905F, 0.0F),
                rotL(0.54F, -1.854F, 8.044F, 0.0F),
                rotL(0.56F, -1.888F, 11.466F, 0.0F),
                rotL(0.58F, -1.917F, 14.598F, 0.0F),
                rotL(0.6F, -1.942F, 17.305F, 0.0F),
                rotL(0.62F, -1.963F, 19.47F, 0.0F),
                rotL(0.64F, -1.979F, 20.995F, 0.0F),
                rotL(0.66F, -1.991F, 21.813F, 0.0F),
                rotL(0.68F, -1.998F, 21.883F, 0.0F),
                rotL(0.7F, -2.0F, 21.198F, 0.0F),
                rotL(0.72F, -1.998F, 19.784F, 0.0F),
                rotL(0.74F, -1.991F, 17.697F, 0.0F),
                rotL(0.76F, -1.979F, 15.021F, 0.0F),
                rotL(0.78F, -1.963F, 11.869F, 0.0F),
                rotL(0.8F, -1.942F, 8.368F, 0.0F),
                rotL(0.82F, -1.917F, 4.662F, 0.0F),
                rotL(0.84F, -1.888F, 0.9F, 0.0F),
                rotL(0.86F, -1.854F, -2.768F, 0.0F),
                rotL(0.88F, -1.816F, -6.202F, 0.0F),
                rotL(0.9F, -1.774F, -9.273F, 0.0F),
                rotL(0.92F, -1.728F, -11.873F, 0.0F),
                rotL(0.94F, -1.678F, -13.919F, 0.0F),
                rotL(0.96F, -1.625F, -15.354F, 0.0F),
                rotL(0.98F, -1.567F, -16.151F, 0.0F),
                rotL(1.0F, -1.507F, -16.315F, 0.0F)
            ));
        }
        private static void ch_12_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.02F, -1.443F, -15.878F, 0.0F),
                rotL(1.04F, -1.377F, -14.898F, 0.0F),
                rotL(1.06F, -1.308F, -13.459F, 0.0F),
                rotL(1.08F, -1.236F, -11.659F, 0.0F),
                rotL(1.1F, -1.162F, -9.61F, 0.0F),
                rotL(1.12F, -1.085F, -7.431F, 0.0F),
                rotL(1.14F, -1.008F, -5.237F, 0.0F),
                rotL(1.16F, -0.928F, -3.14F, 0.0F),
                rotL(1.18F, -0.847F, -1.237F, 0.0F),
                rotL(1.2F, -0.766F, 0.391F, 0.0F),
                rotL(1.22F, -0.683F, 1.684F, 0.0F),
                rotL(1.24F, -0.601F, 2.606F, 0.0F),
                rotL(1.26F, -0.518F, 3.147F, 0.0F),
                rotL(1.28F, -0.436F, 3.321F, 0.0F),
                rotL(1.3F, -0.355F, 3.165F, 0.0F),
                rotL(1.32F, -0.276F, 2.735F, 0.0F),
                rotL(1.34F, -0.199F, 2.107F, 0.0F),
                rotL(1.36F, -0.125F, 1.368F, 0.0F),
                rotL(1.38F, -0.056F, 0.617F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_12(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(70);
            ch_12_p0(kfs);
            ch_12_p1(kfs);
            b.addAnimation("tail_3_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_13_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, 0.0F, 0.703F, 0.0F),
                rotL(0.04F, 0.0F, 1.548F, 0.0F),
                rotL(0.06F, 0.0F, 2.365F, 0.0F),
                rotL(0.08F, 0.0F, 3.043F, 0.0F),
                rotL(0.1F, 0.0F, 3.485F, 0.0F),
                rotL(0.12F, 0.0F, 3.607F, 0.0F),
                rotL(0.14F, 0.0F, 3.349F, 0.0F),
                rotL(0.16F, 0.0F, 2.672F, 0.0F),
                rotL(0.18F, 0.0F, 1.565F, 0.0F),
                rotL(0.2F, 0.0F, 0.046F, 0.0F),
                rotL(0.22F, 0.0F, -1.841F, 0.0F),
                rotL(0.24F, 0.0F, -4.024F, 0.0F),
                rotL(0.26F, 0.0F, -6.407F, 0.0F),
                rotL(0.28F, 0.0F, -8.878F, 0.0F),
                rotL(0.3F, 0.0F, -11.309F, 0.0F),
                rotL(0.32F, 0.0F, -13.568F, 0.0F),
                rotL(0.34F, 0.0F, -15.521F, 0.0F),
                rotL(0.36F, 0.0F, -17.044F, 0.0F),
                rotL(0.38F, 0.0F, -18.028F, 0.0F),
                rotL(0.4F, 0.0F, -18.385F, 0.0F),
                rotL(0.42F, 0.0F, -18.053F, 0.0F),
                rotL(0.44F, 0.0F, -17.0F, 0.0F),
                rotL(0.46F, 0.0F, -15.23F, 0.0F),
                rotL(0.48F, 0.0F, -12.779F, 0.0F),
                rotL(0.5F, 0.0F, -9.717F, 0.0F),
                rotL(0.52F, 0.0F, -6.144F, 0.0F),
                rotL(0.54F, 0.0F, -2.188F, 0.0F),
                rotL(0.56F, 0.0F, 2.002F, 0.0F),
                rotL(0.58F, 0.0F, 6.265F, 0.0F),
                rotL(0.6F, 0.0F, 10.43F, 0.0F),
                rotL(0.62F, 0.0F, 14.328F, 0.0F),
                rotL(0.64F, 0.0F, 17.8F, 0.0F),
                rotL(0.66F, 0.0F, 20.702F, 0.0F),
                rotL(0.68F, 0.0F, 22.914F, 0.0F),
                rotL(0.7F, 0.0F, 24.346F, 0.0F),
                rotL(0.72F, 0.0F, 24.94F, 0.0F),
                rotL(0.74F, 0.0F, 24.675F, 0.0F),
                rotL(0.76F, 0.0F, 23.566F, 0.0F),
                rotL(0.78F, 0.0F, 21.664F, 0.0F),
                rotL(0.8F, 0.0F, 19.056F, 0.0F),
                rotL(0.82F, 0.0F, 15.855F, 0.0F),
                rotL(0.84F, 0.0F, 12.201F, 0.0F),
                rotL(0.86F, 0.0F, 8.248F, 0.0F),
                rotL(0.88F, 0.0F, 4.161F, 0.0F),
                rotL(0.9F, 0.0F, 0.106F, 0.0F),
                rotL(0.92F, 0.0F, -3.755F, 0.0F),
                rotL(0.94F, 0.0F, -7.276F, 0.0F),
                rotL(0.96F, 0.0F, -10.331F, 0.0F),
                rotL(0.98F, 0.0F, -12.82F, 0.0F)
            ));
        }
        private static void ch_13_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 0.0F, -14.671F, 0.0F),
                rotL(1.02F, 0.0F, -15.847F, 0.0F),
                rotL(1.04F, 0.0F, -16.343F, 0.0F),
                rotL(1.06F, 0.0F, -16.186F, 0.0F),
                rotL(1.08F, 0.0F, -15.435F, 0.0F),
                rotL(1.1F, 0.0F, -14.172F, 0.0F),
                rotL(1.12F, 0.0F, -12.502F, 0.0F),
                rotL(1.14F, 0.0F, -10.544F, 0.0F),
                rotL(1.16F, 0.0F, -8.423F, 0.0F),
                rotL(1.18F, 0.0F, -6.266F, 0.0F),
                rotL(1.2F, 0.0F, -4.194F, 0.0F),
                rotL(1.22F, 0.0F, -2.312F, 0.0F),
                rotL(1.24F, 0.0F, -0.709F, 0.0F),
                rotL(1.26F, 0.0F, 0.55F, 0.0F),
                rotL(1.28F, 0.0F, 1.425F, 0.0F),
                rotL(1.3F, 0.0F, 1.907F, 0.0F),
                rotL(1.32F, 0.0F, 2.013F, 0.0F),
                rotL(1.34F, 0.0F, 1.786F, 0.0F),
                rotL(1.36F, 0.0F, 1.298F, 0.0F),
                rotL(1.38F, 0.0F, 0.646F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_13(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(71);
            ch_13_p0(kfs);
            ch_13_p1(kfs);
            b.addAnimation("tail_4_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        private static void ch_14_p0(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(0.0F, 0.0F, 0.0F, 0.0F),
                rotL(0.02F, 0.0F, 0.672F, 0.0F),
                rotL(0.04F, 0.0F, 1.63F, 0.0F),
                rotL(0.06F, 0.0F, 2.731F, 0.0F),
                rotL(0.08F, 0.0F, 3.861F, 0.0F),
                rotL(0.1F, 0.0F, 4.903F, 0.0F),
                rotL(0.12F, 0.0F, 5.741F, 0.0F),
                rotL(0.14F, 0.0F, 6.269F, 0.0F),
                rotL(0.16F, 0.0F, 6.394F, 0.0F),
                rotL(0.18F, 0.0F, 6.047F, 0.0F),
                rotL(0.2F, 0.0F, 5.184F, 0.0F),
                rotL(0.22F, 0.0F, 3.791F, 0.0F),
                rotL(0.24F, 0.0F, 1.887F, 0.0F),
                rotL(0.26F, 0.0F, -0.476F, 0.0F),
                rotL(0.28F, 0.0F, -3.217F, 0.0F),
                rotL(0.3F, 0.0F, -6.225F, 0.0F),
                rotL(0.32F, 0.0F, -9.37F, 0.0F),
                rotL(0.34F, 0.0F, -12.503F, 0.0F),
                rotL(0.36F, 0.0F, -15.468F, 0.0F),
                rotL(0.38F, 0.0F, -18.108F, 0.0F),
                rotL(0.4F, 0.0F, -20.274F, 0.0F),
                rotL(0.42F, 0.0F, -21.832F, 0.0F),
                rotL(0.44F, 0.0F, -22.672F, 0.0F),
                rotL(0.46F, 0.0F, -22.714F, 0.0F),
                rotL(0.48F, 0.0F, -21.911F, 0.0F),
                rotL(0.5F, 0.0F, -20.254F, 0.0F),
                rotL(0.52F, 0.0F, -17.773F, 0.0F),
                rotL(0.54F, 0.0F, -14.54F, 0.0F),
                rotL(0.56F, 0.0F, -10.657F, 0.0F),
                rotL(0.58F, 0.0F, -6.264F, 0.0F),
                rotL(0.6F, 0.0F, -1.522F, 0.0F),
                rotL(0.62F, 0.0F, 3.386F, 0.0F),
                rotL(0.64F, 0.0F, 8.269F, 0.0F),
                rotL(0.66F, 0.0F, 12.933F, 0.0F),
                rotL(0.68F, 0.0F, 17.193F, 0.0F),
                rotL(0.7F, 0.0F, 20.88F, 0.0F),
                rotL(0.72F, 0.0F, 23.848F, 0.0F),
                rotL(0.74F, 0.0F, 25.983F, 0.0F),
                rotL(0.76F, 0.0F, 27.207F, 0.0F),
                rotL(0.78F, 0.0F, 27.482F, 0.0F),
                rotL(0.8F, 0.0F, 26.81F, 0.0F),
                rotL(0.82F, 0.0F, 25.235F, 0.0F),
                rotL(0.84F, 0.0F, 22.838F, 0.0F),
                rotL(0.86F, 0.0F, 19.736F, 0.0F),
                rotL(0.88F, 0.0F, 16.072F, 0.0F),
                rotL(0.9F, 0.0F, 12.011F, 0.0F),
                rotL(0.92F, 0.0F, 7.731F, 0.0F),
                rotL(0.94F, 0.0F, 3.412F, 0.0F),
                rotL(0.96F, 0.0F, -0.767F, 0.0F),
                rotL(0.98F, 0.0F, -4.645F, 0.0F)
            ));
        }
        private static void ch_14_p1(List<Keyframe> out) {
            out.addAll(Arrays.asList(
                rotL(1.0F, 0.0F, -8.076F, 0.0F),
                rotL(1.02F, 0.0F, -10.944F, 0.0F),
                rotL(1.04F, 0.0F, -13.165F, 0.0F),
                rotL(1.06F, 0.0F, -14.69F, 0.0F),
                rotL(1.08F, 0.0F, -15.503F, 0.0F),
                rotL(1.1F, 0.0F, -15.628F, 0.0F),
                rotL(1.12F, 0.0F, -15.12F, 0.0F),
                rotL(1.14F, 0.0F, -14.062F, 0.0F),
                rotL(1.16F, 0.0F, -12.562F, 0.0F),
                rotL(1.18F, 0.0F, -10.744F, 0.0F),
                rotL(1.2F, 0.0F, -8.741F, 0.0F),
                rotL(1.22F, 0.0F, -6.687F, 0.0F),
                rotL(1.24F, 0.0F, -4.711F, 0.0F),
                rotL(1.26F, 0.0F, -2.925F, 0.0F),
                rotL(1.28F, 0.0F, -1.425F, 0.0F),
                rotL(1.3F, 0.0F, -0.278F, 0.0F),
                rotL(1.32F, 0.0F, 0.476F, 0.0F),
                rotL(1.34F, 0.0F, 0.83F, 0.0F),
                rotL(1.36F, 0.0F, 0.811F, 0.0F),
                rotL(1.38F, 0.0F, 0.485F, 0.0F),
                rotL(1.4F, 0.0F, 0.0F, 0.0F)
            ));
        }
        private static void ch_14(AnimationDefinition.Builder b) {
            List<Keyframe> kfs = new ArrayList<>(71);
            ch_14_p0(kfs);
            ch_14_p1(kfs);
            b.addAnimation("tail_5_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION, kfs.toArray(new Keyframe[0])));
        }
        static AnimationDefinition create() {
            AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(1.4F);
            ch_0(b);
            ch_1(b);
            ch_2(b);
            ch_3(b);
            ch_4(b);
            ch_5(b);
            ch_6(b);
            ch_7(b);
            ch_8(b);
            ch_9(b);
            ch_10(b);
            ch_11(b);
            ch_12(b);
            ch_13(b);
            ch_14(b);
            return b.build();
        }
    }

}
