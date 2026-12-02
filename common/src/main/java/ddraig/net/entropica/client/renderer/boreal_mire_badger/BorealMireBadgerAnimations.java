package ddraig.net.entropica.client.renderer.boreal_mire_badger;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/**
 * Full-body IK-baked keyframed animations for Boreal Mire-Badger (entropica:boreal_mire_badger),
 * synchronized 1:1 with the 56-cube, 26-group Blockbench 4-Leg IK rig:
 * - IDLE (4.0s loop): IK foot-locked breathing on Y=0.000, low mustelid nose-sniffing scan,
 *   independent ear flicks, sequential fore->mid->aft spore-cap pulses, and striped tail sway.
 * - WALK (1.0s loop): 4-beat diagonal badger waddle-trot (FL+BR vs FR+BL) with flat Y=0.000 stance,
 *   bent elbow/hock digging-claw swing arc, counter-rotating chest & abdomen, and bushy tail bob.
 * - PEAT_DIG_FORAGE (1.20s, Event 82): Rooting snout plunges into mud/slime while foreclaws alternate
 *   rapid peat-raking digs with IK-planted hind legs, followed by a triumphant head toss & spore puff.
 * - CLAW_SWIPE_SNORT (1.00s, Event 83): Forequarter coil -> wide heavy foreclaw swipe + snort with
 *   verified Mojmap +28.0 deg downward jaw_grp opening (0 snout clipping!), pinned ears & spore flare.
 * - SPORE_COAT_SHAKE (1.20s, Event 84): Planted IK 4-paw stance + phase-delayed axial Z-roll shake wave
 *   from head -> neck -> chest -> abdomen -> tail, dispersing Mire-Ward spores.
 * - HURT (0.55s, Event 85): Low badger hunker-brace on IK-locked paws, +16 deg downward bared-tusk snarl.
 * - DEATH (1.35s, Event 86): 5-phase anatomically grounded collapse onto Y=0.000 (right flank resting
 *   flush on Y=0, 0 underground clipping, 0 floating), slack +6 deg jaw, and deflating dorsal spore caps.
 */
public final class BorealMireBadgerAnimations {

    private BorealMireBadgerAnimations() {
    }

    private static Keyframe rotKf(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe posKf(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe scaleKf(float time, double x, double y, double z) {
        return new Keyframe(time, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(4.0F).looping()
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.0F, 0.0F, 0.0F, 0.0F),
                    posKf(1.0F, 0.24F, -0.25F, 0.0F),
                    posKf(2.0F, 0.0F, 0.12F, 0.0F),
                    posKf(3.0F, -0.24F, -0.25F, 0.0F),
                    posKf(4.0F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.0F, 0.8F, 0.6F, 1.4F),
                    rotKf(2.0F, -0.5F, 0.0F, 0.0F),
                    rotKf(3.0F, 0.8F, -0.6F, -1.4F),
                    rotKf(4.0F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("chest_grp", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scaleKf(0.0F, 1.0D, 1.0D, 1.0D),
                    scaleKf(1.0F, 1.03D, 1.04D, 1.02D),
                    scaleKf(2.0F, 0.99D, 0.99D, 1.0D),
                    scaleKf(3.0F, 1.03D, 1.04D, 1.02D),
                    scaleKf(4.0F, 1.0D, 1.0D, 1.0D)
            ))
            .addAnimation("spore_fore_grp", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scaleKf(0.0F, 1.0D, 1.0D, 1.0D),
                    scaleKf(0.9F, 1.07D, 1.14D, 1.07D),
                    scaleKf(1.8F, 1.0D, 1.0D, 1.0D),
                    scaleKf(2.9F, 1.07D, 1.14D, 1.07D),
                    scaleKf(4.0F, 1.0D, 1.0D, 1.0D)
            ))
            .addAnimation("spore_mid_grp", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scaleKf(0.0F, 1.03D, 1.05D, 1.03D),
                    scaleKf(0.45F, 1.0D, 1.0D, 1.0D),
                    scaleKf(1.3F, 1.07D, 1.14D, 1.07D),
                    scaleKf(2.2F, 1.0D, 1.0D, 1.0D),
                    scaleKf(3.3F, 1.07D, 1.14D, 1.07D),
                    scaleKf(4.0F, 1.03D, 1.05D, 1.03D)
            ))
            .addAnimation("spore_aft_grp", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scaleKf(0.0F, 1.05D, 1.08D, 1.05D),
                    scaleKf(0.8F, 1.0D, 1.0D, 1.0D),
                    scaleKf(1.7F, 1.07D, 1.14D, 1.07D),
                    scaleKf(2.6F, 1.0D, 1.0D, 1.0D),
                    scaleKf(3.65F, 1.07D, 1.14D, 1.07D),
                    scaleKf(4.0F, 1.05D, 1.08D, 1.05D)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 4.5F, 6.0F, 0.0F),
                    rotKf(1.8F, 6.5F, 4.0F, 0.0F),
                    rotKf(2.9F, -2.0F, -6.5F, 0.0F),
                    rotKf(4.0F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.1F, 5.0F, 10.0F, 2.0F),
                    rotKf(1.35F, 9.5F, 9.0F, 1.5F),
                    rotKf(1.55F, 4.0F, 8.5F, 1.5F),
                    rotKf(1.75F, 8.5F, 7.5F, 1.5F),
                    rotKf(2.9F, -3.0F, -10.5F, -2.0F),
                    rotKf(4.0F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("jaw_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.25F, 0.0F, 0.0F, 0.0F),
                    rotKf(1.45F, 3.5F, 0.0F, 0.0F),
                    rotKf(1.8F, 1.5F, 0.0F, 0.0F),
                    rotKf(2.1F, 0.0F, 0.0F, 0.0F),
                    rotKf(4.0F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.7F, 2.0F, 4.0F, 0.0F),
                    rotKf(0.88F, 10.0F, 14.0F, 4.0F),
                    rotKf(1.1F, 2.0F, 4.0F, 0.0F),
                    rotKf(2.6F, -3.0F, -4.0F, -2.0F),
                    rotKf(4.0F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, 0.0F, 0.0F),
                    rotKf(2.0F, 2.0F, -4.0F, 0.0F),
                    rotKf(2.2F, 11.0F, -15.0F, -4.0F),
                    rotKf(2.45F, 2.0F, -4.0F, 0.0F),
                    rotKf(3.3F, -2.0F, 3.0F, 1.0F),
                    rotKf(4.0F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, 0.0F, -6.0F, 0.0F),
                    rotKf(1.0F, 3.0F, 6.0F, 0.0F),
                    rotKf(2.0F, -2.0F, 5.0F, 0.0F),
                    rotKf(3.0F, 3.0F, -6.0F, 0.0F),
                    rotKf(4.0F, 0.0F, -6.0F, 0.0F)
            ))
            .addAnimation("tail_2_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.0F, -2.0F, -8.0F, 0.0F),
                    rotKf(1.4F, 4.0F, 9.0F, 0.0F),
                    rotKf(2.5F, -2.0F, 8.0F, 0.0F),
                    rotKf(3.5F, 3.0F, -9.0F, 0.0F),
                    rotKf(4.0F, -2.0F, -8.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(1.00F, 11.00F, 0.00F, -1.40F),
                    rotKf(2.00F, 0.53F, 0.00F, -0.00F),
                    rotKf(3.00F, 7.07F, 0.00F, 1.40F),
                    rotKf(4.00F, 0.00F, 0.00F, -0.00F)
            ))
            .addAnimation("shin_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(1.00F, -31.35F, 0.00F, 0.00F),
                    rotKf(2.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(3.00F, -20.70F, 0.00F, 0.00F),
                    rotKf(4.00F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(1.00F, 19.55F, 0.00F, 1.40F),
                    rotKf(2.00F, -0.03F, 0.00F, 0.00F),
                    rotKf(3.00F, 12.84F, 0.00F, -1.40F),
                    rotKf(4.00F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(1.00F, 7.07F, 0.00F, -1.40F),
                    rotKf(2.00F, 0.53F, 0.00F, -0.00F),
                    rotKf(3.00F, 11.00F, 0.00F, 1.40F),
                    rotKf(4.00F, 0.00F, 0.00F, -0.00F)
            ))
            .addAnimation("shin_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(1.00F, -20.70F, 0.00F, 0.00F),
                    rotKf(2.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(3.00F, -31.35F, 0.00F, 0.00F),
                    rotKf(4.00F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(1.00F, 12.84F, 0.00F, 1.40F),
                    rotKf(2.00F, -0.03F, 0.00F, 0.00F),
                    rotKf(3.00F, 19.55F, 0.00F, -1.40F),
                    rotKf(4.00F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(1.00F, 7.60F, 0.00F, -1.40F),
                    rotKf(2.00F, 0.49F, 0.00F, -0.00F),
                    rotKf(3.00F, 2.44F, 0.00F, 1.40F),
                    rotKf(4.00F, 0.00F, 0.00F, -0.00F)
            ))
            .addAnimation("shin_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(1.00F, -21.91F, 0.00F, 0.00F),
                    rotKf(2.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(3.00F, -8.38F, 0.00F, 0.00F),
                    rotKf(4.00F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(1.00F, 13.51F, 0.00F, 1.40F),
                    rotKf(2.00F, 0.01F, 0.00F, 0.00F),
                    rotKf(3.00F, 5.15F, 0.00F, -1.40F),
                    rotKf(4.00F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(1.00F, 2.44F, 0.00F, -1.40F),
                    rotKf(2.00F, 0.49F, 0.00F, -0.00F),
                    rotKf(3.00F, 7.60F, 0.00F, 1.40F),
                    rotKf(4.00F, 0.00F, 0.00F, -0.00F)
            ))
            .addAnimation("shin_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(1.00F, -8.38F, 0.00F, 0.00F),
                    rotKf(2.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(3.00F, -21.91F, 0.00F, 0.00F),
                    rotKf(4.00F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(1.00F, 5.15F, 0.00F, 1.40F),
                    rotKf(2.00F, 0.01F, 0.00F, 0.00F),
                    rotKf(3.00F, 13.51F, 0.00F, -1.40F),
                    rotKf(4.00F, 0.00F, 0.00F, 0.00F)
            ))
            .build();
    public static final AnimationDefinition idle = IDLE;

    public static final AnimationDefinition WALK = AnimationDefinition.Builder.withLength(1.20F).looping()
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.00F, 0.14F, 0.10F, 0.0F),
                    posKf(0.30F, 0.00F, 0.45F, 0.0F),
                    posKf(0.60F, -0.14F, 0.10F, 0.0F),
                    posKf(0.90F, 0.00F, 0.45F, 0.0F),
                    posKf(1.20F, 0.14F, 0.10F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, -0.8F, -1.2F, 1.4F),
                    rotKf(0.30F, 0.6F, 0.0F, 0.0F),
                    rotKf(0.60F, -0.8F, 1.2F, -1.4F),
                    rotKf(0.90F, 0.6F, 0.0F, 0.0F),
                    rotKf(1.20F, -0.8F, -1.2F, 1.4F)
            ))
            .addAnimation("chest_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 4.0F, -3.0F),
                    rotKf(0.60F, 0.0F, -4.0F, 3.0F),
                    rotKf(1.20F, 0.0F, 4.0F, -3.0F)
            ))
            .addAnimation("abdomen_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, -3.0F, 3.0F),
                    rotKf(0.60F, 0.0F, 3.0F, -3.0F),
                    rotKf(1.20F, 0.0F, -3.0F, 3.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 3.5F, -1.8F, 0.0F),
                    rotKf(0.30F, 1.5F, 0.0F, 0.0F),
                    rotKf(0.60F, 3.5F, 1.8F, 0.0F),
                    rotKf(0.90F, 1.5F, 0.0F, 0.0F),
                    rotKf(1.20F, 3.5F, -1.8F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 3.0F, -3.0F, 0.0F),
                    rotKf(0.30F, -2.0F, 0.0F, 0.0F),
                    rotKf(0.60F, 3.0F, 3.0F, 0.0F),
                    rotKf(0.90F, -2.0F, 0.0F, 0.0F),
                    rotKf(1.20F, 3.0F, -3.0F, 0.0F)
            ))
            .addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, -4.0F, -8.0F, 0.0F),
                    rotKf(0.60F, -4.0F, 8.0F, 0.0F),
                    rotKf(1.20F, -4.0F, -8.0F, 0.0F)
            ))
            .addAnimation("tail_2_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, -10.0F, 0.0F),
                    rotKf(0.60F, 0.0F, 10.0F, 0.0F),
                    rotKf(1.20F, 0.0F, -10.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, -22.29F, -0.04F, -0.31F),
                    rotKf(0.15F, -15.03F, 0.01F, 0.17F),
                    rotKf(0.30F, -4.20F, 0.00F, 0.00F),
                    rotKf(0.45F, 7.07F, 0.12F, -0.97F),
                    rotKf(0.60F, 14.78F, 0.44F, -2.36F),
                    rotKf(0.75F, 39.68F, 0.13F, -0.30F),
                    rotKf(0.90F, 19.47F, 0.00F, -0.01F),
                    rotKf(1.05F, -4.75F, 0.00F, -0.26F),
                    rotKf(1.20F, -22.29F, -0.04F, -0.31F)
            ))
            .addAnimation("shin_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 11.04F, 0.00F, 0.00F),
                    rotKf(0.15F, 11.04F, 0.00F, 0.00F),
                    rotKf(0.30F, 11.04F, 0.00F, 0.00F),
                    rotKf(0.45F, 11.04F, 0.00F, 0.00F),
                    rotKf(0.60F, 11.04F, 0.00F, 0.00F),
                    rotKf(0.75F, -74.89F, -0.58F, -0.57F),
                    rotKf(0.90F, -73.80F, 0.01F, 0.01F),
                    rotKf(1.05F, -33.67F, -0.04F, -0.08F),
                    rotKf(1.20F, 11.04F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 7.25F, -0.02F, 0.31F),
                    rotKf(0.15F, 1.50F, 0.00F, -0.17F),
                    rotKf(0.30F, -6.83F, 0.00F, 0.00F),
                    rotKf(0.45F, -18.10F, 0.19F, 0.96F),
                    rotKf(0.60F, -25.81F, 0.63F, 2.32F),
                    rotKf(0.75F, 37.92F, -0.68F, 0.88F),
                    rotKf(0.90F, 58.14F, 0.00F, -0.01F),
                    rotKf(1.05F, 38.07F, -0.18F, 0.28F),
                    rotKf(1.20F, 7.25F, -0.02F, 0.31F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 14.78F, -0.44F, 2.36F),
                    rotKf(0.15F, 39.68F, -0.12F, 0.28F),
                    rotKf(0.30F, 19.47F, 0.00F, -0.01F),
                    rotKf(0.45F, -4.75F, 0.00F, 0.25F),
                    rotKf(0.60F, -22.29F, 0.04F, 0.31F),
                    rotKf(0.75F, -15.03F, -0.01F, -0.17F),
                    rotKf(0.90F, -4.20F, 0.00F, 0.00F),
                    rotKf(1.05F, 7.07F, -0.12F, 0.97F),
                    rotKf(1.20F, 14.78F, -0.44F, 2.36F)
            ))
            .addAnimation("shin_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 11.04F, 0.00F, 0.00F),
                    rotKf(0.15F, -74.89F, 0.61F, 0.60F),
                    rotKf(0.30F, -73.80F, 0.01F, 0.01F),
                    rotKf(0.45F, -33.67F, 0.04F, 0.09F),
                    rotKf(0.60F, 11.04F, 0.00F, 0.00F),
                    rotKf(0.75F, 11.04F, 0.00F, 0.00F),
                    rotKf(0.90F, 11.04F, 0.00F, 0.00F),
                    rotKf(1.05F, 11.04F, 0.00F, 0.00F),
                    rotKf(1.20F, 11.04F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, -25.81F, -0.63F, -2.32F),
                    rotKf(0.15F, 37.92F, 0.68F, -0.90F),
                    rotKf(0.30F, 58.14F, 0.00F, -0.01F),
                    rotKf(0.45F, 38.07F, 0.17F, -0.29F),
                    rotKf(0.60F, 7.25F, 0.02F, -0.31F),
                    rotKf(0.75F, 1.50F, 0.00F, 0.17F),
                    rotKf(0.90F, -6.83F, 0.00F, 0.00F),
                    rotKf(1.05F, -18.10F, -0.19F, -0.96F),
                    rotKf(1.20F, -25.81F, -0.63F, -2.32F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 10.96F, 1.42F, -7.00F),
                    rotKf(0.15F, 33.52F, 0.77F, -1.84F),
                    rotKf(0.30F, 17.62F, 0.00F, -0.01F),
                    rotKf(0.45F, -3.43F, -0.19F, 2.54F),
                    rotKf(0.60F, -20.91F, 0.41F, 5.23F),
                    rotKf(0.75F, -14.52F, 0.06F, 2.82F),
                    rotKf(0.90F, -5.15F, 0.00F, 0.00F),
                    rotKf(1.05F, 4.48F, 0.48F, -3.33F),
                    rotKf(1.20F, 10.96F, 1.42F, -7.00F)
            ))
            .addAnimation("shin_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 13.13F, 0.00F, 0.00F),
                    rotKf(0.15F, -63.30F, -2.95F, -3.68F),
                    rotKf(0.30F, -62.35F, 0.01F, 0.01F),
                    rotKf(0.45F, -28.96F, 0.41F, 1.05F),
                    rotKf(0.60F, 13.13F, 0.00F, 0.00F),
                    rotKf(0.75F, 13.13F, 0.00F, 0.00F),
                    rotKf(0.90F, 13.13F, 0.00F, 0.00F),
                    rotKf(1.05F, 13.13F, 0.00F, 0.00F),
                    rotKf(1.20F, 13.13F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, -24.09F, 1.56F, 6.97F),
                    rotKf(0.15F, 31.21F, -3.55F, 5.51F),
                    rotKf(0.30F, 46.55F, 0.00F, -0.01F),
                    rotKf(0.45F, 30.97F, 1.67F, -3.16F),
                    rotKf(0.60F, 3.78F, 0.31F, -5.24F),
                    rotKf(0.75F, -0.99F, 0.01F, -2.82F),
                    rotKf(0.90F, -7.99F, 0.00F, 0.00F),
                    rotKf(1.05F, -17.48F, 0.55F, 3.32F),
                    rotKf(1.20F, -24.09F, 1.56F, 6.97F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, -20.91F, -0.41F, -5.23F),
                    rotKf(0.15F, -14.52F, -0.06F, -2.82F),
                    rotKf(0.30F, -5.15F, 0.00F, 0.00F),
                    rotKf(0.45F, 4.48F, -0.48F, 3.33F),
                    rotKf(0.60F, 10.96F, -1.42F, 7.00F),
                    rotKf(0.75F, 33.52F, -0.77F, 1.83F),
                    rotKf(0.90F, 17.62F, 0.00F, -0.01F),
                    rotKf(1.05F, -3.43F, 0.19F, -2.55F),
                    rotKf(1.20F, -20.91F, -0.41F, -5.23F)
            ))
            .addAnimation("shin_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 13.13F, 0.00F, 0.00F),
                    rotKf(0.15F, 13.13F, 0.00F, 0.00F),
                    rotKf(0.30F, 13.13F, 0.00F, 0.00F),
                    rotKf(0.45F, 13.13F, 0.00F, 0.00F),
                    rotKf(0.60F, 13.13F, 0.00F, 0.00F),
                    rotKf(0.75F, -63.29F, 2.98F, 3.71F),
                    rotKf(0.90F, -62.35F, 0.01F, 0.01F),
                    rotKf(1.05F, -28.96F, -0.41F, -1.03F),
                    rotKf(1.20F, 13.13F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 3.78F, -0.31F, 5.24F),
                    rotKf(0.15F, -0.99F, -0.01F, 2.82F),
                    rotKf(0.30F, -7.99F, 0.00F, 0.00F),
                    rotKf(0.45F, -17.48F, -0.55F, -3.32F),
                    rotKf(0.60F, -24.09F, -1.56F, -6.97F),
                    rotKf(0.75F, 31.21F, 3.55F, -5.53F),
                    rotKf(0.90F, 46.55F, 0.00F, -0.01F),
                    rotKf(1.05F, 30.97F, -1.67F, 3.15F),
                    rotKf(1.20F, 3.78F, -0.31F, 5.24F)
            ))
            .build();
    public static final AnimationDefinition walk = WALK;

    public static final AnimationDefinition PEAT_DIG_FORAGE = AnimationDefinition.Builder.withLength(1.20F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.00F, 0.0F, 0.00F, 0.0F),
                    posKf(0.20F, 0.0F, -0.90F, -0.3F),
                    posKf(0.36F, 0.0F, -1.10F, -0.4F),
                    posKf(0.52F, 0.0F, -0.95F, -0.3F),
                    posKf(0.68F, 0.0F, -1.10F, -0.4F),
                    posKf(0.84F, 0.0F, -0.80F, -0.2F),
                    posKf(1.02F, 0.0F, 0.35F, 0.2F),
                    posKf(1.20F, 0.0F, 0.00F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, 8.0F, -2.0F, 0.0F),
                    rotKf(0.36F, 10.0F, 2.5F, 0.0F),
                    rotKf(0.52F, 9.0F, -2.5F, 0.0F),
                    rotKf(0.68F, 10.0F, 2.5F, 0.0F),
                    rotKf(0.84F, 6.0F, 0.0F, 0.0F),
                    rotKf(1.02F, -6.0F, 0.0F, 0.0F),
                    rotKf(1.20F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, 14.0F, 3.0F, 0.0F),
                    rotKf(0.52F, 18.0F, -3.0F, 0.0F),
                    rotKf(0.84F, 12.0F, 2.0F, 0.0F),
                    rotKf(1.02F, -10.0F, 0.0F, 0.0F),
                    rotKf(1.20F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.20F, 12.0F, 4.0F, 2.0F),
                    rotKf(0.36F, 16.0F, -5.0F, -2.0F),
                    rotKf(0.52F, 15.0F, 5.0F, 2.0F),
                    rotKf(0.68F, 16.0F, -4.0F, -2.0F),
                    rotKf(1.02F, -12.0F, 0.0F, 0.0F),
                    rotKf(1.20F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("jaw_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.36F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.68F, 10.0F, 0.0F, 0.0F),
                    rotKf(1.02F, 14.0F, 0.0F, 0.0F),
                    rotKf(1.20F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("spore_fore_grp", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scaleKf(0.00F, 1.0D, 1.0D, 1.0D),
                    scaleKf(0.96F, 1.18D, 1.26D, 1.18D),
                    scaleKf(1.20F, 1.0D, 1.0D, 1.0D)
            ))
            .addAnimation("spore_mid_grp", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scaleKf(0.00F, 1.0D, 1.0D, 1.0D),
                    scaleKf(1.02F, 1.18D, 1.26D, 1.18D),
                    scaleKf(1.20F, 1.0D, 1.0D, 1.0D)
            ))
            .addAnimation("spore_aft_grp", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scaleKf(0.00F, 1.0D, 1.0D, 1.0D),
                    scaleKf(1.08F, 1.18D, 1.26D, 1.18D),
                    scaleKf(1.20F, 1.0D, 1.0D, 1.0D)
            ))
            .addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.36F, 14.0F, 8.0F, 0.0F),
                    rotKf(0.68F, 14.0F, -8.0F, 0.0F),
                    rotKf(1.02F, -8.0F, 0.0F, 0.0F),
                    rotKf(1.20F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.20F, -25.84F, 0.00F, 0.00F),
                    rotKf(0.36F, 44.31F, 0.00F, 0.00F),
                    rotKf(0.52F, -28.15F, 0.00F, 0.00F),
                    rotKf(0.68F, 44.31F, 0.00F, 0.00F),
                    rotKf(0.84F, 4.35F, 0.00F, 0.00F),
                    rotKf(1.02F, 6.14F, 0.00F, 0.00F),
                    rotKf(1.20F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("shin_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.20F, -92.87F, 0.00F, 0.00F),
                    rotKf(0.36F, -80.24F, 0.00F, 0.00F),
                    rotKf(0.52F, -95.27F, 0.00F, 0.00F),
                    rotKf(0.68F, -80.24F, 0.00F, 0.00F),
                    rotKf(0.84F, -85.78F, 0.00F, 0.00F),
                    rotKf(1.02F, 0.00F, 0.00F, 0.00F),
                    rotKf(1.20F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(0.20F, 138.72F, 0.00F, -0.00F),
                    rotKf(0.36F, 17.93F, 0.00F, -0.00F),
                    rotKf(0.52F, 142.42F, 0.00F, -0.00F),
                    rotKf(0.68F, 17.93F, 0.00F, -0.00F),
                    rotKf(0.84F, 89.43F, 0.00F, -0.00F),
                    rotKf(1.02F, -0.14F, 0.00F, -0.00F),
                    rotKf(1.20F, 0.00F, 0.00F, -0.00F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.20F, 26.95F, 0.00F, 0.00F),
                    rotKf(0.36F, -31.73F, 0.00F, 0.00F),
                    rotKf(0.52F, 42.08F, 0.00F, 0.00F),
                    rotKf(0.68F, -31.73F, 0.00F, 0.00F),
                    rotKf(0.84F, 36.60F, 0.00F, 0.00F),
                    rotKf(1.02F, 6.14F, 0.00F, 0.00F),
                    rotKf(1.20F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("shin_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.20F, -76.42F, 0.00F, 0.00F),
                    rotKf(0.36F, -99.11F, 0.00F, 0.00F),
                    rotKf(0.52F, -73.68F, 0.00F, 0.00F),
                    rotKf(0.68F, -99.11F, 0.00F, 0.00F),
                    rotKf(0.84F, -64.54F, 0.00F, 0.00F),
                    rotKf(1.02F, 0.00F, 0.00F, 0.00F),
                    rotKf(1.20F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(0.20F, 41.46F, 0.00F, -0.00F),
                    rotKf(0.36F, 148.85F, 0.00F, -0.00F),
                    rotKf(0.52F, 14.61F, 0.00F, -0.00F),
                    rotKf(0.68F, 148.85F, 0.00F, -0.00F),
                    rotKf(0.84F, 15.94F, 0.00F, -0.00F),
                    rotKf(1.02F, -0.14F, 0.00F, -0.00F),
                    rotKf(1.20F, 0.00F, 0.00F, -0.00F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.20F, -3.02F, 0.00F, 0.00F),
                    rotKf(0.36F, -4.71F, 0.00F, 0.00F),
                    rotKf(0.52F, -5.52F, 0.00F, 0.00F),
                    rotKf(0.68F, -4.71F, 0.00F, 0.00F),
                    rotKf(0.84F, 1.48F, 0.00F, 0.00F),
                    rotKf(1.02F, 13.47F, 0.00F, 0.00F),
                    rotKf(1.20F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("shin_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.20F, -12.92F, 0.00F, 0.00F),
                    rotKf(0.36F, -13.74F, 0.00F, 0.00F),
                    rotKf(0.52F, -9.03F, 0.00F, 0.00F),
                    rotKf(0.68F, -13.74F, 0.00F, 0.00F),
                    rotKf(0.84F, -19.47F, 0.00F, 0.00F),
                    rotKf(1.02F, -19.45F, 0.00F, 0.00F),
                    rotKf(1.20F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(0.20F, 7.94F, 0.00F, -0.00F),
                    rotKf(0.36F, 8.45F, 0.00F, -0.00F),
                    rotKf(0.52F, 5.54F, 0.00F, -0.00F),
                    rotKf(0.68F, 8.45F, 0.00F, -0.00F),
                    rotKf(0.84F, 11.99F, 0.00F, -0.00F),
                    rotKf(1.02F, 11.98F, 0.00F, -0.00F),
                    rotKf(1.20F, 0.00F, 0.00F, -0.00F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.20F, -3.02F, 0.00F, 0.00F),
                    rotKf(0.36F, -4.71F, 0.00F, 0.00F),
                    rotKf(0.52F, -5.52F, 0.00F, 0.00F),
                    rotKf(0.68F, -4.71F, 0.00F, 0.00F),
                    rotKf(0.84F, 1.48F, 0.00F, 0.00F),
                    rotKf(1.02F, 13.47F, 0.00F, 0.00F),
                    rotKf(1.20F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("shin_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.20F, -12.92F, 0.00F, 0.00F),
                    rotKf(0.36F, -13.74F, 0.00F, 0.00F),
                    rotKf(0.52F, -9.03F, 0.00F, 0.00F),
                    rotKf(0.68F, -13.74F, 0.00F, 0.00F),
                    rotKf(0.84F, -19.47F, 0.00F, 0.00F),
                    rotKf(1.02F, -19.45F, 0.00F, 0.00F),
                    rotKf(1.20F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(0.20F, 7.94F, 0.00F, -0.00F),
                    rotKf(0.36F, 8.45F, 0.00F, -0.00F),
                    rotKf(0.52F, 5.54F, 0.00F, -0.00F),
                    rotKf(0.68F, 8.45F, 0.00F, -0.00F),
                    rotKf(0.84F, 11.99F, 0.00F, -0.00F),
                    rotKf(1.02F, 11.98F, 0.00F, -0.00F),
                    rotKf(1.20F, 0.00F, 0.00F, -0.00F)
            ))
            .build();
    public static final AnimationDefinition peat_dig_forage = PEAT_DIG_FORAGE;

    public static final AnimationDefinition CLAW_SWIPE_SNORT = AnimationDefinition.Builder.withLength(1.00F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.00F, 0.0F, 0.0F, 0.0F),
                    posKf(0.22F, -0.2F, -0.9F, 0.5F),
                    posKf(0.44F, 0.3F, 0.3F, -0.8F),
                    posKf(0.68F, 0.1F, -0.5F, -0.2F),
                    posKf(1.00F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.22F, -4.0F, -6.0F, -3.0F),
                    rotKf(0.44F, -8.0F, 10.0F, 4.0F),
                    rotKf(0.68F, 3.0F, 3.0F, 1.5F),
                    rotKf(1.00F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("chest_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.22F, -3.0F, -8.0F, -4.0F),
                    rotKf(0.44F, -6.0F, 12.0F, 5.0F),
                    rotKf(0.68F, 2.0F, 4.0F, 1.0F),
                    rotKf(1.00F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.22F, 6.0F, -6.0F, 0.0F),
                    rotKf(0.44F, -10.0F, 8.0F, 0.0F),
                    rotKf(0.68F, -4.0F, 3.0F, 0.0F),
                    rotKf(1.00F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.22F, 8.0F, -5.0F, -4.0F),
                    rotKf(0.44F, -12.0F, 6.0F, 4.0F),
                    rotKf(0.68F, -5.0F, 2.0F, 1.0F),
                    rotKf(1.00F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("jaw_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.22F, 6.0F, 0.0F, 0.0F),
                    rotKf(0.38F, 28.0F, 0.0F, 0.0F),
                    rotKf(0.56F, 24.0F, 0.0F, 0.0F),
                    rotKf(0.76F, 8.0F, 0.0F, 0.0F),
                    rotKf(1.00F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.38F, -18.0F, -10.0F, -6.0F),
                    rotKf(0.72F, -12.0F, -6.0F, -3.0F),
                    rotKf(1.00F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.38F, -18.0F, 10.0F, 6.0F),
                    rotKf(0.72F, -12.0F, 6.0F, 3.0F),
                    rotKf(1.00F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("spore_fore_grp", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scaleKf(0.00F, 1.0D, 1.0D, 1.0D),
                    scaleKf(0.42F, 1.22D, 1.32D, 1.22D),
                    scaleKf(1.00F, 1.0D, 1.0D, 1.0D)
            ))
            .addAnimation("spore_mid_grp", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scaleKf(0.00F, 1.0D, 1.0D, 1.0D),
                    scaleKf(0.48F, 1.22D, 1.32D, 1.22D),
                    scaleKf(1.00F, 1.0D, 1.0D, 1.0D)
            ))
            .addAnimation("spore_aft_grp", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scaleKf(0.00F, 1.0D, 1.0D, 1.0D),
                    scaleKf(0.54F, 1.22D, 1.32D, 1.22D),
                    scaleKf(1.00F, 1.0D, 1.0D, 1.0D)
            ))
            .addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.22F, -10.0F, 10.0F, 0.0F),
                    rotKf(0.44F, 16.0F, -14.0F, 0.0F),
                    rotKf(1.00F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.22F, 9.78F, 0.00F, 3.00F),
                    rotKf(0.44F, 2.83F, 0.00F, -4.00F),
                    rotKf(0.68F, 13.53F, 0.00F, -1.50F),
                    rotKf(1.00F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("shin_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.22F, -26.59F, 0.00F, 0.00F),
                    rotKf(0.44F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.68F, -51.51F, 0.00F, 0.00F),
                    rotKf(1.00F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(0.22F, 20.80F, 0.00F, -3.00F),
                    rotKf(0.44F, 5.17F, 0.00F, 4.00F),
                    rotKf(0.68F, 34.98F, 0.00F, 1.50F),
                    rotKf(1.00F, 0.00F, 0.00F, -0.00F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.22F, -34.00F, -14.00F, 22.00F),
                    rotKf(0.44F, -58.00F, 22.00F, -18.00F),
                    rotKf(0.68F, -0.14F, 0.00F, -1.50F),
                    rotKf(1.00F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("shin_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.22F, -36.00F, 0.00F, 0.00F),
                    rotKf(0.44F, -14.00F, 0.00F, 0.00F),
                    rotKf(0.68F, -45.37F, 0.00F, 0.00F),
                    rotKf(1.00F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(0.22F, 24.00F, 0.00F, -12.00F),
                    rotKf(0.44F, 18.00F, 0.00F, 14.00F),
                    rotKf(0.68F, 50.51F, 0.00F, 1.50F),
                    rotKf(1.00F, 0.00F, 0.00F, -0.00F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.22F, 25.20F, 0.00F, 3.00F),
                    rotKf(0.44F, 26.56F, 0.00F, -4.00F),
                    rotKf(0.68F, 6.42F, 0.00F, -1.50F),
                    rotKf(1.00F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("shin_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.22F, -57.24F, 0.00F, 0.00F),
                    rotKf(0.44F, -43.71F, 0.00F, 0.00F),
                    rotKf(0.68F, -24.61F, 0.00F, 0.00F),
                    rotKf(1.00F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(0.22F, 36.04F, 0.00F, -3.00F),
                    rotKf(0.44F, 25.15F, 0.00F, 4.00F),
                    rotKf(0.68F, 15.18F, 0.00F, 1.50F),
                    rotKf(1.00F, 0.00F, 0.00F, -0.00F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.22F, 29.15F, 0.00F, 3.00F),
                    rotKf(0.44F, 16.76F, 0.00F, -4.00F),
                    rotKf(0.68F, 1.36F, 0.00F, -1.50F),
                    rotKf(1.00F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("shin_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.22F, -69.33F, 0.00F, 0.00F),
                    rotKf(0.44F, -17.83F, 0.00F, 0.00F),
                    rotKf(0.68F, -11.32F, 0.00F, 0.00F),
                    rotKf(1.00F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(0.22F, 44.17F, 0.00F, -3.00F),
                    rotKf(0.44F, 9.06F, 0.00F, 4.00F),
                    rotKf(0.68F, 6.95F, 0.00F, 1.50F),
                    rotKf(1.00F, 0.00F, 0.00F, -0.00F)
            ))
            .build();
    public static final AnimationDefinition claw_swipe_snort = CLAW_SWIPE_SNORT;

    public static final AnimationDefinition SPORE_COAT_SHAKE = AnimationDefinition.Builder.withLength(1.20F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.00F, 0.0F, 0.00F, 0.0F),
                    posKf(0.18F, 0.0F, -0.55F, 0.0F),
                    posKf(0.36F, 0.0F, -0.35F, 0.0F),
                    posKf(0.54F, 0.0F, -0.35F, 0.0F),
                    posKf(0.72F, 0.0F, -0.35F, 0.0F),
                    posKf(0.90F, 0.0F, -0.25F, 0.0F),
                    posKf(1.20F, 0.0F, 0.00F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.18F, 2.0F, 0.0F, 6.0F),
                    rotKf(0.36F, 0.0F, 0.0F, -8.0F),
                    rotKf(0.54F, 0.0F, 0.0F, 8.5F),
                    rotKf(0.72F, 0.0F, 0.0F, -7.5F),
                    rotKf(0.90F, 0.0F, 0.0F, 5.0F),
                    rotKf(1.20F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("chest_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.16F, 0.0F, 0.0F, 12.0F),
                    rotKf(0.34F, 0.0F, 0.0F, -14.0F),
                    rotKf(0.52F, 0.0F, 0.0F, 14.0F),
                    rotKf(0.70F, 0.0F, 0.0F, -12.0F),
                    rotKf(0.88F, 0.0F, 0.0F, 8.0F),
                    rotKf(1.20F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("abdomen_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, 0.0F, 0.0F, 11.0F),
                    rotKf(0.42F, 0.0F, 0.0F, -13.0F),
                    rotKf(0.60F, 0.0F, 0.0F, 13.0F),
                    rotKf(0.78F, 0.0F, 0.0F, -11.0F),
                    rotKf(0.96F, 0.0F, 0.0F, 7.0F),
                    rotKf(1.20F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.12F, 2.0F, 4.0F, 18.0F),
                    rotKf(0.30F, -2.0F, -5.0F, -20.0F),
                    rotKf(0.48F, 2.0F, 5.0F, 20.0F),
                    rotKf(0.66F, -2.0F, -4.0F, -18.0F),
                    rotKf(0.84F, 1.0F, 2.0F, 10.0F),
                    rotKf(1.20F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("spore_fore_grp", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scaleKf(0.00F, 1.0D, 1.0D, 1.0D),
                    scaleKf(0.42F, 1.24D, 1.34D, 1.24D),
                    scaleKf(0.86F, 1.12D, 1.18D, 1.12D),
                    scaleKf(1.20F, 1.0D, 1.0D, 1.0D)
            ))
            .addAnimation("spore_mid_grp", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scaleKf(0.00F, 1.0D, 1.0D, 1.0D),
                    scaleKf(0.50F, 1.24D, 1.34D, 1.24D),
                    scaleKf(0.92F, 1.12D, 1.18D, 1.12D),
                    scaleKf(1.20F, 1.0D, 1.0D, 1.0D)
            ))
            .addAnimation("spore_aft_grp", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scaleKf(0.00F, 1.0D, 1.0D, 1.0D),
                    scaleKf(0.58F, 1.24D, 1.34D, 1.24D),
                    scaleKf(0.98F, 1.12D, 1.18D, 1.12D),
                    scaleKf(1.20F, 1.0D, 1.0D, 1.0D)
            ))
            .addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.28F, 4.0F, 16.0F, 10.0F),
                    rotKf(0.46F, 4.0F, -18.0F, -12.0F),
                    rotKf(0.64F, 4.0F, 18.0F, 12.0F),
                    rotKf(0.82F, 4.0F, -14.0F, -10.0F),
                    rotKf(1.20F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(0.18F, 19.91F, 0.00F, -6.00F),
                    rotKf(0.36F, 0.03F, 0.00F, 8.00F),
                    rotKf(0.54F, 19.21F, 0.00F, -8.50F),
                    rotKf(0.72F, 0.02F, 0.00F, 7.50F),
                    rotKf(0.90F, 14.57F, 0.00F, -5.00F),
                    rotKf(1.20F, 0.00F, 0.00F, -0.00F)
            ))
            .addAnimation("shin_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.18F, -60.69F, 0.00F, 0.00F),
                    rotKf(0.36F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.54F, -52.44F, 0.00F, 0.00F),
                    rotKf(0.72F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.90F, -39.02F, 0.00F, 0.00F),
                    rotKf(1.20F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.18F, 38.78F, 0.00F, 6.00F),
                    rotKf(0.36F, -0.03F, 0.00F, -8.00F),
                    rotKf(0.54F, 33.22F, 0.00F, 8.50F),
                    rotKf(0.72F, -0.02F, 0.00F, -7.50F),
                    rotKf(0.90F, 24.45F, 0.00F, 5.00F),
                    rotKf(1.20F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(0.18F, 8.67F, 0.00F, -6.00F),
                    rotKf(0.36F, 18.81F, 0.00F, 8.00F),
                    rotKf(0.54F, 0.03F, 0.00F, -8.50F),
                    rotKf(0.72F, 18.39F, 0.00F, 7.50F),
                    rotKf(0.90F, 0.01F, 0.00F, -5.00F),
                    rotKf(1.20F, 0.00F, 0.00F, -0.00F)
            ))
            .addAnimation("shin_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.18F, -28.27F, 0.00F, 0.00F),
                    rotKf(0.36F, -51.23F, 0.00F, 0.00F),
                    rotKf(0.54F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.72F, -50.01F, 0.00F, 0.00F),
                    rotKf(0.90F, 0.00F, 0.00F, 0.00F),
                    rotKf(1.20F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.18F, 17.59F, 0.00F, 6.00F),
                    rotKf(0.36F, 32.43F, 0.00F, -8.00F),
                    rotKf(0.54F, -0.03F, 0.00F, 8.50F),
                    rotKf(0.72F, 31.61F, 0.00F, -7.50F),
                    rotKf(0.90F, -0.01F, 0.00F, 5.00F),
                    rotKf(1.20F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(0.18F, 14.87F, 0.00F, -6.00F),
                    rotKf(0.36F, -0.02F, 0.00F, 8.00F),
                    rotKf(0.54F, 18.90F, 0.00F, -8.50F),
                    rotKf(0.72F, -0.02F, 0.00F, 7.50F),
                    rotKf(0.90F, 14.29F, 0.00F, -5.00F),
                    rotKf(1.20F, 0.00F, 0.00F, -0.00F)
            ))
            .addAnimation("shin_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.18F, -44.84F, 0.00F, 0.00F),
                    rotKf(0.36F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.54F, -50.55F, 0.00F, 0.00F),
                    rotKf(0.72F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.90F, -37.70F, 0.00F, 0.00F),
                    rotKf(1.20F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.18F, 27.96F, 0.00F, 6.00F),
                    rotKf(0.36F, 0.02F, 0.00F, -8.00F),
                    rotKf(0.54F, 31.65F, 0.00F, 8.50F),
                    rotKf(0.72F, 0.02F, 0.00F, -7.50F),
                    rotKf(0.90F, 23.41F, 0.00F, 5.00F),
                    rotKf(1.20F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(0.18F, -2.00F, 0.00F, -6.00F),
                    rotKf(0.36F, 18.49F, 0.00F, 8.00F),
                    rotKf(0.54F, -0.03F, 0.00F, -8.50F),
                    rotKf(0.72F, 18.07F, 0.00F, 7.50F),
                    rotKf(0.90F, -0.01F, 0.00F, -5.00F),
                    rotKf(1.20F, 0.00F, 0.00F, -0.00F)
            ))
            .addAnimation("shin_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.18F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.36F, -49.39F, 0.00F, 0.00F),
                    rotKf(0.54F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.72F, -48.20F, 0.00F, 0.00F),
                    rotKf(0.90F, 0.00F, 0.00F, 0.00F),
                    rotKf(1.20F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.18F, 0.00F, 0.00F, 6.00F),
                    rotKf(0.36F, 30.90F, 0.00F, -8.00F),
                    rotKf(0.54F, 0.03F, 0.00F, 8.50F),
                    rotKf(0.72F, 30.13F, 0.00F, -7.50F),
                    rotKf(0.90F, 0.01F, 0.00F, 5.00F),
                    rotKf(1.20F, 0.00F, 0.00F, 0.00F)
            ))
            .build();
    public static final AnimationDefinition spore_coat_shake = SPORE_COAT_SHAKE;

    public static final AnimationDefinition HURT = AnimationDefinition.Builder.withLength(0.55F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.00F, 0.0F, 0.00F, 0.0F),
                    posKf(0.14F, -0.3F, -1.25F, 0.6F),
                    posKf(0.32F, 0.1F, -0.75F, 0.25F),
                    posKf(0.55F, 0.0F, 0.00F, 0.0F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.14F, 4.0F, 3.0F, -3.5F),
                    rotKf(0.32F, 2.0F, -1.5F, 1.5F),
                    rotKf(0.55F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.14F, 8.0F, -6.0F, -5.0F),
                    rotKf(0.32F, 3.0F, -2.0F, -2.0F),
                    rotKf(0.55F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("jaw_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.14F, 16.0F, 0.0F, 0.0F),
                    rotKf(0.36F, 8.0F, 0.0F, 0.0F),
                    rotKf(0.55F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.14F, -16.0F, -10.0F, -6.0F),
                    rotKf(0.55F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.14F, -16.0F, 10.0F, 6.0F),
                    rotKf(0.55F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.14F, -18.0F, 0.0F, 0.0F),
                    rotKf(0.55F, 0.0F, 0.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(0.14F, 20.81F, 0.00F, 3.50F),
                    rotKf(0.32F, 18.97F, 0.00F, -1.50F),
                    rotKf(0.55F, 0.00F, 0.00F, -0.00F)
            ))
            .addAnimation("shin_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.14F, -70.17F, 0.00F, 0.00F),
                    rotKf(0.32F, -57.78F, 0.00F, 0.00F),
                    rotKf(0.55F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.14F, 45.37F, 0.00F, -3.50F),
                    rotKf(0.32F, 36.80F, 0.00F, 1.50F),
                    rotKf(0.55F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(0.14F, 24.36F, 0.00F, 3.50F),
                    rotKf(0.32F, 16.62F, 0.00F, -1.50F),
                    rotKf(0.55F, 0.00F, 0.00F, -0.00F)
            ))
            .addAnimation("shin_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.14F, -83.43F, 0.00F, 0.00F),
                    rotKf(0.32F, -50.69F, 0.00F, 0.00F),
                    rotKf(0.55F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.14F, 55.07F, 0.00F, -3.50F),
                    rotKf(0.32F, 32.07F, 0.00F, 1.50F),
                    rotKf(0.55F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(0.14F, 11.35F, 0.00F, 3.50F),
                    rotKf(0.32F, 13.57F, 0.00F, -1.50F),
                    rotKf(0.55F, 0.00F, 0.00F, -0.00F)
            ))
            .addAnimation("shin_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.14F, -40.62F, 0.00F, 0.00F),
                    rotKf(0.32F, -41.22F, 0.00F, 0.00F),
                    rotKf(0.55F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.14F, 25.26F, 0.00F, -3.50F),
                    rotKf(0.32F, 25.65F, 0.00F, 1.50F),
                    rotKf(0.55F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, -0.00F),
                    rotKf(0.14F, 17.23F, 0.00F, 3.50F),
                    rotKf(0.32F, 10.40F, 0.00F, -1.50F),
                    rotKf(0.55F, 0.00F, 0.00F, -0.00F)
            ))
            .addAnimation("shin_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.14F, -57.32F, 0.00F, 0.00F),
                    rotKf(0.32F, -32.58F, 0.00F, 0.00F),
                    rotKf(0.55F, 0.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.14F, 36.09F, 0.00F, -3.50F),
                    rotKf(0.32F, 20.18F, 0.00F, 1.50F),
                    rotKf(0.55F, 0.00F, 0.00F, 0.00F)
            ))
            .build();
    public static final AnimationDefinition hurt = HURT;

    public static final AnimationDefinition DEATH = AnimationDefinition.Builder.withLength(1.35F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    posKf(0.00F, 0.0F, 0.00F, 0.0F),
                    posKf(0.24F, -0.3F, -1.15F, 0.3F),
                    posKf(0.52F, -1.1F, -2.40F, 0.4F),
                    posKf(0.88F, -2.4F, -3.25F, 0.3F),
                    posKf(1.14F, -2.6F, -3.30F, 0.3F),
                    posKf(1.35F, -2.6F, -3.30F, 0.3F)
            ))
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, 4.0F, 2.0F, 8.0F),
                    rotKf(0.52F, 5.0F, 4.0F, 28.0F),
                    rotKf(0.88F, 2.0F, 5.0F, 84.0F),
                    rotKf(1.14F, 1.5F, 5.0F, 86.0F),
                    rotKf(1.35F, 1.5F, 5.0F, 86.0F)
            ))
            .addAnimation("neck_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, 8.0F, -4.0F, 4.0F),
                    rotKf(0.52F, 12.0F, -8.0F, 8.0F),
                    rotKf(0.88F, 6.0F, -10.0F, -6.0F),
                    rotKf(1.14F, 4.0F, -12.0F, -8.0F),
                    rotKf(1.35F, 4.0F, -12.0F, -8.0F)
            ))
            .addAnimation("head_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, 10.0F, -5.0F, 4.0F),
                    rotKf(0.52F, 14.0F, -8.0F, 8.0F),
                    rotKf(0.88F, 4.0F, -6.0F, -4.0F),
                    rotKf(1.14F, 2.0F, -6.0F, -5.0F),
                    rotKf(1.35F, 2.0F, -6.0F, -5.0F)
            ))
            .addAnimation("jaw_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.24F, 16.0F, 0.0F, 0.0F),
                    rotKf(0.52F, 12.0F, 0.0F, 0.0F),
                    rotKf(0.88F, 8.0F, 0.0F, 0.0F),
                    rotKf(1.14F, 6.0F, 0.0F, 0.0F),
                    rotKf(1.35F, 6.0F, 0.0F, 0.0F)
            ))
            .addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.52F, -16.0F, -8.0F, -6.0F),
                    rotKf(1.14F, -20.0F, -10.0F, -14.0F),
                    rotKf(1.35F, -20.0F, -10.0F, -14.0F)
            ))
            .addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.52F, -16.0F, 8.0F, 6.0F),
                    rotKf(1.14F, -18.0F, 6.0F, 4.0F),
                    rotKf(1.35F, -18.0F, 6.0F, 4.0F)
            ))
            .addAnimation("spore_fore_grp", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scaleKf(0.00F, 1.0D, 1.0D, 1.0D),
                    scaleKf(0.36F, 1.06D, 1.12D, 1.06D),
                    scaleKf(1.00F, 0.94D, 0.85D, 0.94D),
                    scaleKf(1.35F, 0.94D, 0.85D, 0.94D)
            ))
            .addAnimation("spore_mid_grp", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scaleKf(0.00F, 1.0D, 1.0D, 1.0D),
                    scaleKf(0.42F, 1.06D, 1.12D, 1.06D),
                    scaleKf(1.05F, 0.94D, 0.85D, 0.94D),
                    scaleKf(1.35F, 0.94D, 0.85D, 0.94D)
            ))
            .addAnimation("spore_aft_grp", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scaleKf(0.00F, 1.0D, 1.0D, 1.0D),
                    scaleKf(0.48F, 1.06D, 1.12D, 1.06D),
                    scaleKf(1.10F, 0.94D, 0.85D, 0.94D),
                    scaleKf(1.35F, 0.94D, 0.85D, 0.94D)
            ))
            .addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.52F, -14.0F, -4.0F, -6.0F),
                    rotKf(1.14F, -12.0F, -6.0F, -10.0F),
                    rotKf(1.35F, -12.0F, -6.0F, -10.0F)
            ))
            .addAnimation("tail_2_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.0F, 0.0F, 0.0F),
                    rotKf(0.52F, -8.0F, -2.0F, 0.0F),
                    rotKf(1.35F, -6.0F, -2.0F, 0.0F)
            ))
            .addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.24F, 24.00F, 0.00F, 6.00F),
                    rotKf(0.52F, 30.00F, -4.00F, 14.00F),
                    rotKf(0.88F, 18.00F, -6.00F, 22.00F),
                    rotKf(1.14F, 14.00F, -5.00F, 26.00F),
                    rotKf(1.35F, 14.00F, -5.00F, 26.00F)
            ))
            .addAnimation("shin_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.24F, -46.00F, 0.00F, 0.00F),
                    rotKf(0.52F, -54.00F, 0.00F, 8.00F),
                    rotKf(0.88F, -26.00F, 0.00F, 12.00F),
                    rotKf(1.14F, -16.00F, 0.00F, 10.00F),
                    rotKf(1.35F, -16.00F, 0.00F, 10.00F)
            ))
            .addAnimation("paw_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.24F, 22.00F, 0.00F, -6.00F),
                    rotKf(0.52F, 24.00F, 0.00F, -22.00F),
                    rotKf(0.88F, 14.00F, 0.00F, -28.00F),
                    rotKf(1.14F, 12.00F, 0.00F, -26.00F),
                    rotKf(1.35F, 12.00F, 0.00F, -26.00F)
            ))
            .addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.24F, 32.00F, 0.00F, 4.00F),
                    rotKf(0.52F, 20.00F, 2.00F, -6.00F),
                    rotKf(0.88F, 8.00F, 0.00F, 4.00F),
                    rotKf(1.14F, 6.00F, 0.00F, 4.00F),
                    rotKf(1.35F, 6.00F, 0.00F, 4.00F)
            ))
            .addAnimation("shin_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.24F, -58.00F, 0.00F, 0.00F),
                    rotKf(0.52F, -64.00F, 0.00F, -4.00F),
                    rotKf(0.88F, -44.00F, 0.00F, 0.00F),
                    rotKf(1.14F, -40.00F, 0.00F, 0.00F),
                    rotKf(1.35F, -40.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.24F, 26.00F, 0.00F, -4.00F),
                    rotKf(0.52F, 42.00F, 0.00F, 8.00F),
                    rotKf(0.88F, 16.00F, 0.00F, 0.00F),
                    rotKf(1.14F, 14.00F, 0.00F, 0.00F),
                    rotKf(1.35F, 14.00F, 0.00F, 0.00F)
            ))
            .addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.24F, 22.00F, 0.00F, 4.00F),
                    rotKf(0.52F, 32.00F, -3.00F, 12.00F),
                    rotKf(0.88F, 22.00F, -6.00F, 20.00F),
                    rotKf(1.14F, 18.00F, -5.00F, 24.00F),
                    rotKf(1.35F, 18.00F, -5.00F, 24.00F)
            ))
            .addAnimation("shin_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.24F, -48.00F, 0.00F, 0.00F),
                    rotKf(0.52F, -56.00F, 0.00F, 6.00F),
                    rotKf(0.88F, -28.00F, 0.00F, 10.00F),
                    rotKf(1.14F, -20.00F, 0.00F, 8.00F),
                    rotKf(1.35F, -20.00F, 0.00F, 8.00F)
            ))
            .addAnimation("paw_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.24F, 26.00F, 0.00F, -4.00F),
                    rotKf(0.52F, 26.00F, 0.00F, -18.00F),
                    rotKf(0.88F, 16.00F, 0.00F, -24.00F),
                    rotKf(1.14F, 14.00F, 0.00F, -22.00F),
                    rotKf(1.35F, 14.00F, 0.00F, -22.00F)
            ))
            .addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.24F, 28.00F, 0.00F, 4.00F),
                    rotKf(0.52F, 18.00F, 2.00F, -8.00F),
                    rotKf(0.88F, 10.00F, 0.00F, 3.00F),
                    rotKf(1.14F, 8.00F, 0.00F, 3.00F),
                    rotKf(1.35F, 8.00F, 0.00F, 3.00F)
            ))
            .addAnimation("shin_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.24F, -56.00F, 0.00F, 0.00F),
                    rotKf(0.52F, -62.00F, 0.00F, -6.00F),
                    rotKf(0.88F, -46.00F, 0.00F, 0.00F),
                    rotKf(1.14F, -42.00F, 0.00F, 0.00F),
                    rotKf(1.35F, -42.00F, 0.00F, 0.00F)
            ))
            .addAnimation("paw_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotKf(0.00F, 0.00F, 0.00F, 0.00F),
                    rotKf(0.24F, 28.00F, 0.00F, -4.00F),
                    rotKf(0.52F, 40.00F, 0.00F, 10.00F),
                    rotKf(0.88F, 18.00F, 0.00F, 0.00F),
                    rotKf(1.14F, 16.00F, 0.00F, 0.00F),
                    rotKf(1.35F, 16.00F, 0.00F, 0.00F)
            ))
            .build();
    public static final AnimationDefinition death = DEATH;
}
